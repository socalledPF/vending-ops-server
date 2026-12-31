#!/bin/bash
# 由 MySQL 镜像在数据目录为空时执行一次。显式指定字符集，否则中文会存成乱码。
set -euo pipefail
for file in ry_20260320.sql quartz.sql vending.sql; do
  echo "init-db: $file"
  mysql --default-character-set=utf8mb4 --protocol=socket -uroot -p"$MYSQL_ROOT_PASSWORD" "$MYSQL_DATABASE" < "/sql/$file"
done
