#!/usr/bin/env bash
# ============================================================
# 后端部署脚本（服务器端执行）
#
# 作用：
#   1. 安装新的 fat jar（自动备份旧版本，可回滚）
#   2. 安装 systemd 单元，把后端从 nohup 迁移到 systemd 托管
#   3. 迁移现有密钥到 /etc/mental-health/secrets.env（600），从命令行移除明文密码
#   4. 启动并设为开机自启
#
# 用法（root）：
#   sudo bash deploy-backend.sh /path/to/mental-health-backend-1.0.0.jar
#   不传参数则用当前目录下的 jar
#
# 【幂等】可重复执行：重复部署会替换 jar、重启服务，不影响数据。
# ============================================================
set -euo pipefail

APP_HOME="/opt/mental-health"
SECRET_DIR="/etc/mental-health"
SECRET_FILE="$SECRET_DIR/secrets.env"
SERVICE_FILE="/etc/systemd/system/mental-health.service"
UNIT_NAME="mental-health"
JAR_NAME="mental-health-backend-1.0.0.jar"
RUN_USER="${RUN_USER:-mentalhealth}"

log()  { echo -e "\n\033[1;36m==> $*\033[0m"; }
warn() { echo -e "\033[1;33m[警告] $*\033[0m"; }
die()  { echo -e "\033[1;31m[错误] $*\033[0m" >&2; exit 1; }

[[ $EUID -eq 0 ]] || die "请用 root 执行：sudo bash deploy-backend.sh"

# ---------------- 参数 ----------------
SRC_JAR="${1:-}"
if [[ -z "$SRC_JAR" ]]; then
    SRC_JAR="$(pwd)/$JAR_NAME"
fi
[[ -f "$SRC_JAR" ]] || die "找不到 jar：$SRC_JAR（用法：bash deploy-backend.sh /path/to/xxx.jar）"

# 校验 jar 是完整的 Spring Boot fat jar
unzip -l "$SRC_JAR" 2>/dev/null | grep -c "BOOT-INF/classes/" >/dev/null \
    || die "不是有效的 fat jar（缺 BOOT-INF/classes）：$SRC_JAR"
echo "    jar 校验通过：$(du -h "$SRC_JAR" | cut -f1)"

# ---------------- 1. 抢救旧进程命令行里的密钥（必须在杀进程之前！）----------------
# nohup 时代密码明文写在命令行里，进程一死就再也读不到了。
# 顺序颠倒会导致：先 kill 再抢救 → /proc/<pid>/cmdline 已不存在 →
# 生成空数据库密码 + 随机 JWT_SECRET → 后端启动后连不上数据库。
log "1/6 抢救旧进程中的密钥（若为 nohup 方式启动）"
LEGACY_CMD=""
OLD_PID="$(pgrep -f "$JAR_NAME" | head -1 || true)"
if [[ -n "$OLD_PID" && -r "/proc/$OLD_PID/cmdline" ]]; then
    LEGACY_CMD="$(tr '\0' ' ' < "/proc/$OLD_PID/cmdline" 2>/dev/null || true)"
    echo "    已读取旧进程 $OLD_PID 的启动参数"
else
    echo "    无旧进程（首次部署属正常）"
fi

# ---------------- 2. 停掉旧的 nohup 进程 ----------------
log "2/6 停止旧进程"
OLD_PIDS="$(pgrep -f "$JAR_NAME" || true)"
if [[ -n "$OLD_PIDS" ]]; then
    for p in $OLD_PIDS; do
        kill -9 "$p" 2>/dev/null || true
        echo "    已停止旧进程 $p"
    done
    sleep 2
else
    echo "    无旧进程"
fi

# ---------------- 2. 安装 jar ----------------
log "3/6 安装 jar 到 $APP_HOME"
mkdir -p "$APP_HOME"
TS="$(date +%Y%m%d-%H%M%S)"
if [[ -f "$APP_HOME/$JAR_NAME" ]]; then
    cp -a "$APP_HOME/$JAR_NAME" "$APP_HOME/$JAR_NAME.bak-$TS"
    echo "    旧版本已备份：$JAR_NAME.bak-$TS"
fi
cp "$SRC_JAR" "$APP_HOME/$JAR_NAME"
chown "$RUN_USER:$RUN_USER" "$APP_HOME/$JAR_NAME" 2>/dev/null || true
chmod 644 "$APP_HOME/$JAR_NAME"
echo "    已安装 $(du -h "$APP_HOME/$JAR_NAME" | cut -f1)"

# ---------------- 3. 迁移密钥 ----------------
log "4/6 迁移密钥到 $SECRET_FILE"
mkdir -p "$SECRET_DIR"
chmod 700 "$SECRET_DIR"
if [[ ! -f "$SECRET_FILE" ]]; then
    # LEGACY_CMD 已在第 1 步（杀进程之前）抢救到
    LEGACY_DB_PASS="$(grep -oP '(?<=spring\.datasource\.password=)\S+' <<< "$LEGACY_CMD" || true)"
    LEGACY_JWT="$(grep -oP '(?<=JWT_SECRET=)\S+' <<< "$LEGACY_CMD" || true)"
    LEGACY_AI="$(grep -oP '(?<=AI_API_KEY=)\S+' <<< "$LEGACY_CMD" || true)"

    {
        echo "# 由 deploy-backend.sh 自动生成于 $TS"
        echo "# 权限必须 600（仅 root 可读）"
        echo ""
        echo "JWT_SECRET=${LEGACY_JWT:-$(openssl rand -base64 48)}"
        echo "AI_API_KEY=${LEGACY_AI:-}"
        echo "SPRING_DATASOURCE_PASSWORD=${LEGACY_DB_PASS:-}"
    } > "$SECRET_FILE"
    chmod 600 "$SECRET_FILE"
    echo "    ✓ 已创建 secrets.env（600）"
    [[ -z "$LEGACY_AI" ]] && echo "    ⚠️ 未从旧进程找到 AI_API_KEY，请手动补填（不填则 AI 走预设话术）"
    if [[ -z "$LEGACY_DB_PASS" ]]; then
        echo "    ⚠️ 未从旧进程找到数据库密码，请手动填入 SPRING_DATASOURCE_PASSWORD"
        echo "       （留空会导致后端启动后连不上数据库；首次部署时本就没有旧进程，属正常）"
    fi
else
    echo "    已存在，保持不变"
    chmod 600 "$SECRET_FILE"
fi

# ---------------- 4. 安装 systemd 单元 ----------------
log "5/6 安装 systemd 单元"
UNIT_SRC="$(dirname "$(dirname "$(readlink -f "$0")")")/config/mental-health.service"
if [[ -f "$UNIT_SRC" ]]; then
    cp "$UNIT_SRC" "$SERVICE_FILE"
else
    warn "未找到 config/mental-health.service，请手动拷贝到 $SERVICE_FILE"
fi
# 单元里的运行用户与本机实际保持一致
if ! id "$RUN_USER" &>/dev/null; then
    sed -i "s/^User=.*/User=root/; s/^Group=.*/Group=root/" "$SERVICE_FILE"
    warn "用户 $RUN_USER 不存在，单元已改为 root 运行（建议先执行 init-server.sh）"
fi
systemctl daemon-reload
systemctl enable "$UNIT_NAME" >/dev/null 2>&1 && echo "    ✓ 已设为开机自启"

# ---------------- 5. 启动 ----------------
log "6/6 启动服务"
systemctl restart "$UNIT_NAME"
echo "    等待后端就绪..."
READY=0
for i in $(seq 1 60); do
    CODE="$(curl -s -o /dev/null -w '%{http_code}' --max-time 3 http://127.0.0.1:8080/api/ 2>/dev/null || true)"
    if [[ "$CODE" != "000" && -n "$CODE" ]]; then
        echo "    ✓ 后端就绪（HTTP $CODE，约 $((i*2)) 秒）"
        READY=1
        break
    fi
    sleep 2
done
[[ $READY -eq 1 ]] || {
    warn "后端未在 120 秒内就绪，查看日志：journalctl -u $UNIT_NAME -n 50 --no-pager"
    systemctl status "$UNIT_NAME" --no-pager | head -20 || true
}

# ---------------- 6. 自检 ----------------
log "7/6 部署自检"
echo "    服务状态: $(systemctl is-active $UNIT_NAME)"
echo "    开机自启: $(systemctl is-enabled $UNIT_NAME 2>/dev/null)"
echo "    监听端口: $(ss -lntp 2>/dev/null | grep ':8080' | head -1 | awk '{print $4}')"
echo "    数据库连接: $(ss -lntp 2>/dev/null | grep -c ':3306') 处"
echo
echo "    常用命令："
echo "      查看日志:   journalctl -u $UNIT_NAME -f"
echo "      重启服务:   systemctl restart $UNIT_NAME"
echo "      查看状态:   systemctl status $UNIT_NAME"
echo "      回滚旧版:   cp $APP_HOME/$JAR_NAME.bak-<时间戳> $APP_HOME/$JAR_NAME && systemctl restart $UNIT_NAME"
