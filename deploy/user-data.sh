#!/bin/bash
# =====================================================================
# EC2 user-data: cài JDK 17, tải war StarShop từ S3, chạy bằng systemd.
# Amazon Linux 2023. Chạy 1 lần khi instance khởi tạo (role B + role A).
# Các biến {{...}} do CloudFormation thay bằng Fn::Sub khi dựng stack.
# =====================================================================
set -euxo pipefail

APP_DIR=/opt/starshop
APP_WAR=$APP_DIR/starshop.war
S3_BUCKET="{{APP_BUCKET}}"
APP_VERSION="{{APP_VERSION}}"          # tên gói, ví dụ starshop-1.0.0.war

# 1) JDK 17 (Amazon Corretto)
dnf install -y java-17-amazon-corretto-headless awscli

# 2) Tải war từ S3 (đi qua S3 gateway endpoint, không tốn NAT)
mkdir -p "$APP_DIR"
aws s3 cp "s3://${S3_BUCKET}/${APP_VERSION}" "$APP_WAR"

# 3) Biến môi trường cho app (DB, Redis, session, cache)
cat >/etc/starshop.env <<EOF
SERVER_PORT=8080
DB_HOST={{DB_HOST}}
DB_PORT=5432
DB_NAME={{DB_NAME}}
DB_USER={{DB_USER}}
DB_PASSWORD={{DB_PASSWORD}}
# Bật M2/M4 khi có ElastiCache:
SESSION_STORE_TYPE={{SESSION_STORE_TYPE}}
CACHE_ENABLED={{CACHE_ENABLED}}
REDIS_HOST={{REDIS_HOST}}
REDIS_PORT=6379
EOF
chmod 600 /etc/starshop.env

# 4) systemd service: tự chạy lại khi lỗi, chạy java -jar war (Tomcat nhúng, JSP OK)
cat >/etc/systemd/system/starshop.service <<'EOF'
[Unit]
Description=StarShop Spring Boot
After=network.target

[Service]
EnvironmentFile=/etc/starshop.env
ExecStart=/usr/bin/java -jar /opt/starshop/starshop.war
SuccessExitStatus=143
Restart=always
RestartSec=5
User=ec2-user

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
systemctl enable --now starshop.service
