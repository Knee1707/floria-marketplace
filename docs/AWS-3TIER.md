# StarShop trên hạ tầng AWS 3 tầng chịu tải cao

Tài liệu này ánh xạ dự án **StarShop** (Spring Boot + JSP + PostgreSQL) vào kiến trúc
3 tầng chịu tải cao mô tả trong file README nhóm hạ tầng:
**VPC → ALB → Auto Scaling EC2 → RDS**, kiểm thử tải bằng **k6**, hạ tầng bằng **CloudFormation**.

> Điểm khác biệt quan trọng với README gốc: README viết cho app Python/Node (phải chạy
> *nhiều worker* mỗi máy). StarShop chạy trên **JVM (Spring Boot + Tomcat nhúng) đa luồng
> trong 1 tiến trình**, nên **không cần nhiều worker** — một `java -jar starshop.war`
> mỗi EC2 là đủ. Phần "scale out" nằm ở **Auto Scaling thêm/bớt máy EC2**, không phải thêm worker.

---

## 1. Ánh xạ yêu cầu README → StarShop

| README | StarShop đã làm |
|---|---|
| R1 — VPC 3 tầng, 2 AZ, SG chuỗi | `infra/network.yaml` (VPC, 6 subnet, 1 NAT, S3 endpoint, SG ALB→App→DB→Redis) |
| R2 — ALB + Auto Scaling, IMDSv2, health check | `infra/app.yaml` (ALB, Launch Template IMDSv2, ASG min2/max6) + endpoint `/health` |
| R3 — RDS, subnet private | `infra/database.yaml` (RDS PostgreSQL, không public, Multi-AZ tùy chọn) |
| R4 — Scale theo CPU + endpoint tốn CPU | ASG TargetTracking CPU 60% + `/cpu?n=` + `/report` |
| M2 — Session dùng chung (stateless) | Spring Session Redis (`SESSION_STORE_TYPE=redis`) |
| M4 — Cache truy vấn nặng | `/report` có `@Cacheable` trên Redis (`CACHE_ENABLED=true`) |
| k6 — kịch bản tải | trỏ k6 vào `http://<ALB-DNS>/` , `/cpu`, `/report` |

### Endpoint vận hành mới (gói `com.starshop.ops`)
| Đường dẫn | Công dụng |
|---|---|
| `GET /health` | ALB health check — trả `OK`, **không chạm DB** |
| `GET /instance` | trả `instanceId` + `az` của máy đang phục vụ (chứng minh load balancing) |
| `GET /cpu?n=` | vòng lặp tốn CPU → dùng cho k6 kích hoạt auto scaling |
| `GET /report` | truy vấn tổng doanh thu theo cửa hàng (nặng) — có cache M4 |

Mỗi response đều có header `X-Instance-Id` và `X-AZ`; footer trang web hiện
"served by … · AZ …" để thấy request được chia sang máy nào.

---

## 2. Chạy thử ở máy cá nhân (trước khi lên AWS)

**Cách A — như hiện tại (chưa cần Redis):**
```powershell
# M2/M4 mặc định TẮT, app chạy bình thường với PostgreSQL local
mvn -DskipTests spring-boot:run
```

**Cách B — Docker, bật luôn M2/M4 (app + PostgreSQL + Redis):**
```powershell
docker compose -f deploy/docker-compose.yml up --build
# mở http://localhost:8080  — SESSION_STORE_TYPE=redis, CACHE_ENABLED=true đã bật sẵn
```

Kiểm tra nhanh:
```powershell
curl http://localhost:8080/health      # OK
curl http://localhost:8080/instance    # {"instanceId":"...","az":"local"}
curl "http://localhost:8080/report"    # tookMs lần 2 nhỏ hơn nhiều nếu cache bật
```

---

## 3. Triển khai lên AWS (CloudFormation)

Cần: tài khoản AWS, AWS CLI đã `aws configure`, 1 S3 bucket.

```powershell
# 0) Build war và đẩy lên S3
mvn -DskipTests package
aws s3 cp target/starshop.war s3://<BUCKET>/starshop-1.0.0.war

# 1) Mạng (R1)
aws cloudformation deploy --stack-name starshop-net `
  --template-file infra/network.yaml --capabilities CAPABILITY_IAM

# 2) Database (R3) — nhập mật khẩu RDS của bạn, KHÔNG commit vào repo
aws cloudformation deploy --stack-name starshop-db `
  --template-file infra/database.yaml `
  --parameter-overrides NetworkStackName=starshop-net DbPassword=<MAT_KHAU> `
  --capabilities CAPABILITY_IAM
# Muốn bật Redis cho M2/M4: thêm EnableRedis=true

# 3) App (R2+R4)
aws cloudformation deploy --stack-name starshop-app `
  --template-file infra/app.yaml `
  --parameter-overrides NetworkStackName=starshop-net DatabaseStackName=starshop-db `
    AppBucket=<BUCKET> AppVersion=starshop-1.0.0.war DbPassword=<MAT_KHAU> `
  --capabilities CAPABILITY_IAM CAPABILITY_NAMED_IAM

# Lấy địa chỉ public
aws cloudformation describe-stacks --stack-name starshop-app `
  --query "Stacks[0].Outputs[?OutputKey=='AlbDnsName'].OutputValue" --output text
```

Bật M2/M4 trên AWS: deploy `starshop-db` với `EnableRedis=true`, lấy `RedisEndpoint`,
rồi deploy `starshop-app` thêm `SessionStoreType=redis CacheEnabled=true RedisHost=<endpoint>`.

Thứ tự xóa (tránh lỗi phụ thuộc): `starshop-app` → `starshop-db` → `starshop-net`.

---

## 4. Kiểm thử tải bằng k6 (chứng minh auto scaling)

```javascript
// loadtest.js
import http from 'k6/http';
export const options = { stages: [
  { duration: '2m', target: 50 },   // tăng dần
  { duration: '5m', target: 50 },   // giữ tải → CPU vượt 60% → ASG thêm máy
  { duration: '2m', target: 0 },
]};
const BASE = __ENV.BASE;            // k6 run -e BASE=http://<ALB-DNS> loadtest.js
export default function () {
  http.get(`${BASE}/cpu?n=5000000`);
  http.get(`${BASE}/report`);
}
```

Trong lúc chạy, xem Auto Scaling Group trên Console: số instance tăng từ 2 → … khi CPU
trung bình vượt 60%, và tự giảm khi hết tải. Mở footer trang để thấy đổi `instanceId`.

---

## 5. Bảo mật / lưu ý

- **Mật khẩu RDS, secret** truyền lúc deploy (`DbPassword`), **không ghi vào repo**.
  Ở máy cá nhân dùng `secrets.yml` (đã gitignore) như trước.
- EC2 bắt buộc **IMDSv2** (`HttpTokens: required`).
- RDS **không public**, chỉ nhận 5432 từ SG tầng App; Redis chỉ nhận 6379 từ tầng App.
- Lấy war từ S3 qua **S3 Gateway Endpoint** (không tốn NAT, không ra Internet).

Toàn bộ thay đổi app nằm ở nhánh `feat/aws-3tier-ready` — các chức năng cũ
(đăng ký, OTP email, VNPAY, giỏ hàng…) **không bị ảnh hưởng**, vì M2/M4 mặc định tắt.
