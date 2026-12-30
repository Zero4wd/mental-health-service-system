#!/usr/bin/env bash
# ============================================================
# 部署健康巡检
#
# 作用：一键检查整条链路是否正常，输出可直接贴给老师/运维的体检报告。
#
# 用法：
#   bash health-check.sh                    # 本机检查（服务器上执行）
#   bash health-check.sh https://example.com  # 远程检查（任意机器）
#
# 检查项：
#   1. 进程与端口        2. systemd 自启状态   3. HTTP 各端点
#   4. 数据库连通性      5. TLS 证书与有效期   6. 磁盘/内存
#   7. 备份新鲜度        8. 密钥文件权限
# ============================================================
set -uo pipefail

REMOTE="${1:-}"
UNIT="mental-health"
PASS=0; FAIL=0; WARN=0
RESULTS=()

ok()   { PASS=$((PASS+1)); RESULTS+=("  $(printf '\033[0;32m✓\033[0m') $1"); }
bad()  { FAIL=$((FAIL+1)); RESULTS+=("  $(printf '\033[0;31m✗\033[0m') $1"); }
warn() { WARN=$((WARN+1)); RESULTS+=("  $(printf '\033[0;33m!\033[0m') $1"); }

echo -e "\n\033[1;36m╔══════════════════════════════════════════════════════════╗\033[0m"
echo -e "\033[1;36m║   大学生心理健康辅助服务系统 · 部署健康巡检                ║\033[0m"
echo -e "\033[1;36m╚══════════════════════════════════════════════════════════╝\033[0m"
echo -e "  时间: $(date '+%F %T')   主机: $(hostname)"
echo -e "  目标: ${REMOTE:-本机 (127.0.0.1)}"
echo

# ---------- 1. 进程与端口（仅本机检查）----------
if [[ -z "$REMOTE" ]]; then
    echo -e "\033[1m[1] 进程与端口\033[0m"
    if pgrep -f "mental-health-backend" >/dev/null 2>&1; then
        PID=$(pgrep -f "mental-health-backend" | head -1)
        ok "后端进程运行中 (PID $PID, 内存 $(ps -o rss= -p $PID 2>/dev/null | tr -d ' ') KB)"
    else
        bad "后端进程未运行"
    fi
    if ss -lntp 2>/dev/null | grep -c ':8080' >/dev/null; then
        ok "8080 端口在监听"
    else
        bad "8080 端口未监听"
    fi
    if ss -lntp 2>/dev/null | grep -c ':3306' >/dev/null; then
        ok "3306 端口在监听（数据库）"
    else
        bad "3306 端口未监听（数据库未运行）"
    fi
    # 8000/8080 是否误暴露到公网
    if ss -lntp 2>/dev/null | grep -E '0\.0\.0\.0:(8080|3306)' | grep -c . >/dev/null; then
        bad "⚠️ 8080/3306 监听在 0.0.0.0（公网可直连），应改为 127.0.0.1"
    else
        ok "8080/3306 未暴露到公网"
    fi

    # ---------- 2. systemd ----------
    echo -e "\n\033[1m[2] 服务托管状态\033[0m"
    if systemctl list-unit-files 2>/dev/null | grep -c "^${UNIT}.service" >/dev/null; then
        ACTIVE=$(systemctl is-active $UNIT 2>/dev/null)
        ENABLED=$(systemctl is-enabled $UNIT 2>/dev/null)
        [[ "$ACTIVE" == "active" ]] && ok "systemd 单元运行中" || bad "systemd 单元状态: $ACTIVE"
        [[ "$ENABLED" == "enabled" ]] && ok "已设开机自启" || bad "未设开机自启（服务器重启后服务不会启动）"
    else
        bad "无 systemd 单元（$UNIT.service）—— 当前可能是 nohup 启动，重启不自启"
    fi
    if command -v nginx &>/dev/null; then
        NEN=$(systemctl is-enabled nginx 2>/dev/null)
        [[ "$NEN" == "enabled" ]] && ok "nginx 已设开机自启" || bad "nginx 未设开机自启（$NEN）"
    fi
fi

# ---------- 3. HTTP 端点 ----------
echo -e "\n\033[1m[3] HTTP 端点\033[0m"
if [[ -n "$REMOTE" ]]; then
    BASE="$REMOTE"
else
    BASE="http://127.0.0.1:8080"
fi
for path in "/api/"; do
    CODE=$(curl -sk -o /dev/null -w '%{http_code}' --max-time 8 "$BASE$path" 2>/dev/null || echo "000")
    if [[ "$CODE" == "200" || "$CODE" == "401" || "$CODE" == "403" ]]; then
        ok "后端 $BASE$path → $CODE"
    else
        bad "后端 $BASE$path → $CODE"
    fi
done
if [[ -n "$REMOTE" ]]; then
    CODE=$(curl -sk -o /dev/null -w '%{http_code}' --max-time 10 "$BASE/" 2>/dev/null || echo "000")
    [[ "$CODE" == "200" ]] && ok "前端首页 → 200" || bad "前端首页 → $CODE"
    CODE=$(curl -sk -o /dev/null -w '%{http_code}' --max-time 10 "$BASE/healthz" 2>/dev/null || echo "000")
    [[ "$CODE" == "200" || "$CODE" == "401" ]] && ok "健康检查端点 → $CODE" || bad "健康检查端点 → $CODE"
    # 登录接口端到端
    CODE=$(curl -sk -o /dev/null -w '%{http_code}' --max-time 10 -X POST "$BASE/api/auth/login" \
        -H 'Content-Type: application/json' \
        -d '{"username":"student","password":"123456"}' 2>/dev/null || echo "000")
    [[ "$CODE" == "200" ]] && ok "登录接口端到端 → 200" || bad "登录接口端到端 → $CODE"
fi

# ---------- 4. 数据库 ----------
if [[ -z "$REMOTE" ]]; then
    echo -e "\n\033[1m[4] 数据库\033[0m"
    DBPASS=""
    [[ -r /etc/mental-health/secrets.env ]] && \
        DBPASS="$(grep -oP '(?<=^SPRING_DATASOURCE_PASSWORD=).*' /etc/mental-health/secrets.env | head -1)"
    DBU="mentalhealth"
    [[ -r /etc/mental-health/secrets.env ]] && \
        DBU="$(systemctl cat $UNIT 2>/dev/null | grep -oP '(?<=--spring\.datasource\.username=)\S+' | head -1 || echo mentalhealth)"
    if command -v mysql &>/dev/null; then
        CNT=$(mysql -u"$DBU" ${DBPASS:+-p"$DBPASS"} -N -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='mental_health';" 2>/dev/null || echo "")
        if [[ -n "$CNT" && "$CNT" -gt 0 ]]; then
            ok "数据库可连，$CNT 张表"
        else
            bad "数据库连接失败或表为空"
        fi
    fi
fi

# ---------- 5. TLS 证书 ----------
echo -e "\n\033[1m[5] TLS 证书\033[0m"
CERT_DIR="/etc/letsencrypt/live"
if [[ -d "$CERT_DIR" ]] && [[ -n "$(ls -A $CERT_DIR 2>/dev/null)" ]]; then
    for d in "$CERT_DIR"/*/; do
        [[ -f "$d/fullchain.pem" ]] || continue
        DOMAIN=$(basename "$d")
        END=$(openssl x509 -in "$d/fullchain.pem" -noout -enddate 2>/dev/null | cut -d= -f2)
        DAYS=$(( ( $(date -d "$END" +%s 2>/dev/null || echo 0) - $(date +%s) ) / 86400 ))
        if [[ "$DAYS" -lt 0 ]]; then
            bad "$DOMAIN 证书已过期（$END）"
        elif [[ "$DAYS" -lt 15 ]]; then
            warn "$DOMAIN 证书 $DAYS 天后过期（$END），请确认 certbot 续期正常"
        else
            ok "$DOMAIN 证书有效，剩余 $DAYS 天"
        fi
    done
    # certbot 续期定时器
    if systemctl list-timers 2>/dev/null | grep -c certbot >/dev/null || ls /etc/cron.d/ 2>/dev/null | grep -c certbot >/dev/null; then
        ok "certbot 续期定时器已配置"
    else
        bad "未找到 certbot 续期定时器 —— 证书到期后不会自动续"
    fi
    # 证书链完整性（Android 对根证书有要求）
    if [[ -f "$d/fullchain.pem" ]]; then
        CHAIN=$(openssl x509 -in "$d/fullchain.pem" -noout -text 2>/dev/null | grep -c "Certificate:")
        echo "    证书链证书数: $CHAIN （Android 需链到系统信任的根）"
    fi
else
    warn "未找到 Let's Encrypt 证书"
fi

# ---------- 6. 资源 ----------
if [[ -z "$REMOTE" ]]; then
    echo -e "\n\033[1m[6] 资源\033[0m"
    DISK=$(df -h / | awk 'NR==2{print $5}')
    MEM=$(free -m | awk '/^Mem:/{printf "%.0f", $7/$2*100}')
    [[ "${DISK%\%}" -lt 80 ]] && ok "磁盘使用 $DISK" || warn "磁盘使用 $DISK（建议清理）"
    [[ "$MEM" -lt 85 ]] && ok "内存可用 ${MEM}%" || warn "内存可用仅 ${MEM}%"
    # 日志体积
    if [[ -f /opt/mental-health/app.log ]]; then
        LOGSZ=$(du -h /opt/mental-health/app.log | cut -f1)
        ok "应用日志 $LOGSZ（已迁移到 journald 后此文件可删除）"
    fi
    JOURNAL=$(journalctl --disk-usage 2>/dev/null | grep -oP 'used:\s*\K[0-9.]+[KMG]' | head -1 || echo "")
    [[ -n "$JOURNAL" ]] && echo "    journal 占用: $JOURNAL"
fi

# ---------- 7. 备份 ----------
echo -e "\n\033[1m[7] 数据库备份\033[0m"
if [[ -z "$REMOTE" ]]; then
    BAKS=$(ls -1t /var/backups/mental-health/*.sql.gz 2>/dev/null | wc -l)
    if [[ "$BAKS" -gt 0 ]]; then
        NEWEST=$(ls -1t /var/backups/mental-health/*.sql.gz 2>/dev/null | head -1)
        AGE=$(( ( $(date +%s) - $(stat -c %Y "$NEWEST" 2>/dev/null || echo 0) ) / 3600 ))
        ok "现有 $BAKS 份备份，最新距今 ${AGE} 小时"
        [[ "$AGE" -gt 48 ]] && warn "最新备份已超过 48 小时，请检查定时任务"
    else
        bad "无任何备份（请执行 install-backup-cron.sh）"
    fi
    if ls /etc/cron.d/backup-mental-health >/dev/null 2>&1; then
        ok "备份定时任务已安装"
    else
        warn "未安装备份定时任务"
    fi
fi

# ---------- 8. 密钥权限 ----------
if [[ -z "$REMOTE" ]]; then
    echo -e "\n\033[1m[8] 密钥文件权限\033[0m"
    if [[ -f /etc/mental-health/secrets.env ]]; then
        PERM=$(stat -c '%a' /etc/mental-health/secrets.env)
        [[ "$PERM" == "600" ]] && ok "secrets.env 权限 600 ✓" || bad "secrets.env 权限 $PERM，应为 600"
        # 命令行是否泄露密码
        if pgrep -f "mental-health-backend" >/dev/null 2>&1; then
            PID=$(pgrep -f "mental-health-backend" | head -1)
            if tr '\0' ' ' < "/proc/$PID/cmdline" 2>/dev/null | grep -c "password=" >/dev/null; then
                bad "数据库密码出现在进程命令行中（ps 可见），应迁移到 EnvironmentFile"
            else
                ok "进程命令行无明文密码"
            fi
        fi
    else
        warn "未找到 /etc/mental-health/secrets.env"
    fi
fi

# ---------- 汇总 ----------
echo -e "\n\033[1m巡检结果\033[0m"
for r in "${RESULTS[@]}"; do echo -e "$r"; done
echo
echo -e "  通过 $PASS   异常 $FAIL   提醒 $WARN"
echo
if [[ $FAIL -gt 0 ]]; then
    echo -e "\033[1;31m  ⚠ 存在 $FAIL 项异常，请先修复\033[0m"
    exit 1
elif [[ $WARN -gt 0 ]]; then
    echo -e "\033[1;33m  ● 有 $WARN 项提醒，建议处理\033[0m"
    exit 0
else
    echo -e "\033[1;32m  ✓ 全部通过，系统健康\033[0m"
fi
