#!/bin/sh
# 生成 .env：所有密码与密钥都是随机值，只有当前用户可读。
set -eu
cd "$(dirname "$0")/.."
if [ -e .env ]; then
  echo ".env 已存在，没有改动。" >&2
  exit 1
fi
umask 077
cat > .env <<EOF
MYSQL_ROOT_PASSWORD=$(openssl rand -hex 24)
MYSQL_PASSWORD=$(openssl rand -hex 24)
REDIS_PASSWORD=$(openssl rand -hex 24)
TOKEN_SECRET=$(openssl rand -hex 64)

# 登录密码：10 到 20 个字符。只在首次启动时替换公开的默认密码，之后请在系统里修改
VENDING_ADMIN_PASSWORD=$(openssl rand -hex 9)
VENDING_USER_PASSWORD=$(openssl rand -hex 9)

# 对外访问（docker compose --profile https up -d），含义见 deploy/Caddyfile
SITE_ADDRESS=
SITE_TLS=internal
ALLOWED_IPS=
EOF
echo "已生成 .env。登录密码见其中的 VENDING_ADMIN_PASSWORD（admin）与 VENDING_USER_PASSWORD（ry）。"
