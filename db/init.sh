#!/usr/bin/env bash
# 小店账本：一键建库、建表并导入初始化数据（macOS / Linux / WSL）
# 用法：在仓库根目录执行 bash db/init.sh，或加执行权限后执行 db/init.sh
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DB_NAME="shop_ledger"
DB_USER="shop_ledger_app"
MYSQL_BIN="${MYSQL_BIN:-mysql}"
MYSQL_ROOT_USER="${MYSQL_ROOT_USER:-root}"
MYSQL_HOST="${MYSQL_HOST:-}"
MYSQL_PORT="${MYSQL_PORT:-}"

if [[ -z "${SHOP_DB_PASSWORD:-}" ]]; then
  read -rsp "请输入应用数据库密码（shop_ledger_app，可自行设定）: " SHOP_DB_PASSWORD
  echo
fi

if [[ ! "${SHOP_DB_PASSWORD}" =~ ^[A-Za-z0-9_.@-]+$ ]]; then
  echo "错误：SHOP_DB_PASSWORD 只能包含字母、数字和 _ . @ -，请换一个密码。" >&2
  exit 1
fi

if [[ -n "${MYSQL_ROOT_PASSWORD:-}" ]]; then
  export MYSQL_PWD="${MYSQL_ROOT_PASSWORD}"
elif [[ -z "${MYSQL_PWD:-}" ]]; then
  read -rsp "请输入 MySQL ${MYSQL_ROOT_USER} 密码: " MYSQL_PWD
  echo
  export MYSQL_PWD
fi

MYSQL_CMD=("${MYSQL_BIN}" "-u${MYSQL_ROOT_USER}")
if [[ -n "${MYSQL_HOST}" ]]; then MYSQL_CMD+=("-h${MYSQL_HOST}"); fi
if [[ -n "${MYSQL_PORT}" ]]; then MYSQL_CMD+=("-P${MYSQL_PORT}"); fi

TMP_SQL="$(mktemp)"
cleanup() { rm -f "${TMP_SQL}"; }
trap cleanup EXIT

sed "s/CHANGE_ME/${SHOP_DB_PASSWORD}/g" "${SCRIPT_DIR}/01_create_database.sql" > "${TMP_SQL}"

echo "[1/3] 创建数据库、应用账号并授权 ..."
"${MYSQL_CMD[@]}" < "${TMP_SQL}"

echo "[2/3] 导入表结构 ..."
"${MYSQL_CMD[@]}" "${DB_NAME}" < "${SCRIPT_DIR}/02_schema.sql"

USER_COUNT="$("${MYSQL_CMD[@]}" -N -B "${DB_NAME}" -e "SELECT COUNT(*) FROM users")"
if [[ "${USER_COUNT}" == "0" ]]; then
  echo "[3/3] 导入初始化数据（90 天演示数据） ..."
  "${MYSQL_CMD[@]}" "${DB_NAME}" < "${SCRIPT_DIR}/03_init_data.sql"
else
  echo "[3/3] 检测到 ${DB_NAME}.users 已有 ${USER_COUNT} 条记录，跳过初始化数据导入。"
fi

echo "完成：数据库 ${DB_NAME} 已就绪，应用账号 ${DB_USER}@localhost / ${DB_USER}@127.0.0.1。"
echo "下一步：把同一个应用密码（以及数据库连接信息）写入 src/main/resources/db.properties，再启动应用。"
