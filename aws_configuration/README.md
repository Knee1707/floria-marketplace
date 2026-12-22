# Code dùng để cấu hình các dịch vụ AWS

Phần lớn hạ tầng được tạo bằng AWS Console. Thư mục này chỉ gồm những đoạn code nhóm viết rồi đưa vào khi cấu hình.

Các file được lưu dưới dạng `.txt` để mở được bằng Notepad; phần trước `.txt` cho biết loại code gốc (`.sh` bash, `.py` Python, `.yml`/`.yaml` YAML, `.json` JSON). Nội dung giữ nguyên.

| Thư mục | File | Dùng ở đâu | Mục |
|---|---|---|---|
| `1-launch-template-user-data` | `userdata-v1-v2.sh.txt`, `userdata-v3.sh.txt` … `userdata-v8.sh.txt` | Ô *User data* của Launch Template `web3tier-app-lt` (mỗi file là một phiên bản) | R2, R3, R4, R6, M5, M7, M10 |
| `2-iam-policy` | `ec2-role-web3tier-app-s3-secret.json.txt` | Role `web3tier-ec2-role` của EC2: tải file war từ S3, đọc mật khẩu RDS từ Secrets Manager | R6 |
| | `ec2-role-web3tier-ssm-param-read.json.txt` | Role `web3tier-ec2-role`: đọc tham số `/web3tier/*` trong Parameter Store | M7 |
| | `lambda-web3tier-deploy-rolePolicy.json.txt` | Role `web3tier-deploy-role` của Lambda: ghi S3, gọi instance refresh | M10 |
| `3-lambda` | `lambda_function.py.txt` | Hàm Lambda `web3tier-deploy` (Python 3.13) | M10 |
| `4-github-actions` | `release.yml.txt` | Workflow GitHub Actions trong kho `Knee1707/floria-marketplace` | M10 |
| `5-cloudformation` | `web3tier2.yaml.txt` | Template của stack `web3tier2` | M1, M2, M4 |

## Các phiên bản user data

| Bản | Thay đổi |
|---|---|
| v1, v2 | App demo Python ở cổng 3000 trả về Instance ID và AZ, có `/health`, dùng để kiểm thử ALB, Auto Scaling và tự phục hồi trước khi có app thật. v2 chỉ thêm IAM role, user data giống v1 |
| v3 | Chạy app StarShop ở cổng 3000, kết nối RDS có SSL, lấy mật khẩu từ Secrets Manager |
| v4 | Thêm swap 2 GB, giới hạn heap 384 MB (sửa lỗi thiếu bộ nhớ trên t3.micro) |
| v5 | Tắt Spring Session Redis |
| v6 | Dùng Golden AMI (Java 17 và StarShop cài sẵn), user data chỉ còn ghi log |
| v7 | Đọc mật khẩu DB từ SSM Parameter Store |
| v8 | Tải file war từ S3 lúc khởi động, đọc JWT secret từ SSM (bản đang dùng) |

Không có mật khẩu, khóa hay token nào trong các file. Máy EC2 đọc chúng lúc khởi động từ Secrets Manager hoặc Parameter Store.

Số tài khoản AWS trong các ARN được thay bằng `<ACCOUNT_ID>`.
