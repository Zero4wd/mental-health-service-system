#!/usr/bin/env bash
# ============================================================
# 数据库备份脚本
#
# 作用：导出 mental_health 库为 SQL 文件，按日期归档，自动清理过期备份。
#
# 用法：
#   bash backup-db.sh              # 手动执行一次
#   bash backup-db.sh --keep 14    # 保留最近 14 份（默认 7）
#
# 定时任务安装见 install-backup-cron.sh
# ============================================================
set -euo pipefail

DB_NAME="${DB_NAME:-mental_health}"
DB_USER="${DB_USER:-mentalhealth}"
BACKUP_DIR="${BACKUP_DIR:-/var/backups/mental-health}"
KEEP="${1:-7}"
# 从密钥文件读密码（避免命令行暴露）；读不到则退回免密
SECRET_FILE="${SECRET_FILE:-/etc/mental-health/secrets.env}"
DB_PASS=""
if [[ -r "$SECRET_FILE" ]]; then
    DB_PASS="$(grep -oP '(?<=^SPRING_DATASOURCE_PASSWORD=).*' "$SECRET_FILE" 2>/dev/null | head -1 || true)"
fi

mkdir -p "$BACKUP_DIR"
STAMP="$(date +%Y%m%d-%H%M%S)"
OUT="$BACKUP_DIR/${DB_NAME}-${STAMP}.sql.gz"

log() { echo -e "\033[1;36m==> $*\033[0m"; }

log "开始备份 $DB_NAME"
MYSQL_ARGS=(-u"$DB_USER")
[[ -n "$DB_PASS" ]] && MYSQL_ARGS+=("-p${DB_PASS}")

# --single-transaction 保证 InnoDB 一致性快照且不锁表
# --routines --triggers --events 保证存储过程/触发器/定时事件一并备份
# 注意：不要加 --master-data/--source-data —— MariaDB 未开启 binlog 时会直接报
#       "You are not using binary logging (1381)" 导致备份失败
mysqldump "${MYSQL_ARGS[@]}" \
    --single-transaction \
    --quick \
    --routines --triggers --events \
    --default-character-set=utf8mb4 \
    "$DB_NAME" 2>"$BACKUP_DIR/.mysqldump.err" | gzip -9 > "$OUT"

SIZE="$(du -h "$OUT" | cut -f1)"
TABLES="$(gzip -dc "$OUT" | grep -c '^CREATE TABLE' || true)"
log "备份完成：$OUT ($SIZE, $TABLES 张表)"

# mysqldump 的错误信息走 stderr，需单独检查（管道会掩盖退出码）
if [[ -s "$BACKUP_DIR/.mysqldump.err" ]]; then
    warn "mysqldump 报告了错误："
    sed 's/^/    /' "$BACKUP_DIR/.mysqldump.err"
fi

# 校验：能解压且包含建表语句
if gzip -t "$OUT" 2>/dev/null && [[ "$TABLES" -gt 0 ]]; then
    log "校验通过 ✓"
else
    echo -e "\033[1;31m[错误] 备份文件校验失败！\033[0m" >&2
    exit 1
fi

# 清理过期备份
DELETED=$(ls -1t "$BACKUP_DIR"/${DB_NAME}-*.sql.gz 2>/dev/null | tail -n +$((KEEP+1)) | wc -l)
ls -1t "$BACKUP_DIR"/${DB_NAME}-*.sql.gz 2>/dev/null | tail -n +$((KEEP+1)) | xargs -r rm -f
[[ "$DELETED" -gt 0 ]] && log "已清理 $DELETED 份过期备份（保留最近 $KEEP 份）"

echo
echo "  恢复方法："
echo "    gunzip < $BACKUP_DIR/${DB_NAME}-<时间戳>.sql.gz | mysql -u$DB_USER -p $DB_NAME"
