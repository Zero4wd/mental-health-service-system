#!/usr/bin/env bash
# ============================================================
# 安装数据库定时备份（cron）
#
# 作用：每天凌晨 3:17 自动备份数据库，保留最近 7 份。
#
# 用法（root）：
#   sudo bash install-backup-cron.sh
#   sudo bash install-backup-cron.sh --keep 14    # 自定义保留份数
#
# 【为什么选 3:17】
#   避开整点（整点是各类定时任务高峰，磁盘 IO 竞争最激烈），
#   也避开 3:00 这种"人人都会选"的时刻。
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKUP_SCRIPT="$SCRIPT_DIR/backup-db.sh"
KEEP="${1:-7}"

log()  { echo -e "\n\033[1;36m==> $*\033[0m"; }
warn() { echo -e "\033[1;33m[警告] $*\033[0m"; }
die()  { echo -e "\033[1;31m[错误] $*\033[0m" >&2; exit 1; }

[[ $EUID -eq 0 ]] || die "请用 root 执行"
[[ -f "$BACKUP_SCRIPT" ]] || die "找不到 backup-db.sh"

log "1/3 安装备份脚本"
install -m 755 "$BACKUP_SCRIPT" /usr/local/bin/backup-mental-health-db.sh
echo "    ✓ /usr/local/bin/backup-mental-health-db.sh"

log "2/3 配置 cron 定时任务"
CRON_FILE="/etc/cron.d/backup-mental-health"
cat > "$CRON_FILE" <<EOF
# 大学生心理健康辅助服务系统 - 数据库每日备份
# 保留最近 ${KEEP} 份（${KEEP} 天）
SHELL=/bin/bash
PATH=/usr/local/sbin:/usr/local/bin:/sbin:/bin:/usr/sbin:/usr/bin
17 3 * * * root /usr/local/bin/backup-mental-health-db.sh ${KEEP} >> /var/log/backup-mental-health.log 2>&1
EOF
chmod 644 "$CRON_FILE"
chown root:root "$CRON_FILE"
echo "    ✓ $CRON_FILE（每天 03:17）"

log "3/3 立即试跑一次，验证可用"
if bash /usr/local/bin/backup-mental-health-db.sh "$KEEP"; then
    echo "    ✓ 试跑成功"
else
    warn "试跑失败，请检查 /var/log/backup-mental-health.log"
fi

echo
echo "  常用命令："
echo "    查看定时任务: crontab -l; cat $CRON_FILE"
echo "    手动备份:     backup-mental-health-db.sh"
echo "    查看日志:     tail -50 /var/log/backup-mental-health.log"
echo "    备份目录:     ls -lh /var/backups/mental-health/"
