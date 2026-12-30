#!/usr/bin/env bash
# ============================================================
# Web 前端部署脚本（服务器端执行）
#
# 作用：把本地打包好的 dist 同步到站点目录，并修正属主/权限。
#
# 用法（root）：
#   sudo bash deploy-web.sh /path/to/web-dist
#   不传参数则用当前目录下的 dist
#
# 【前端零代码改动】web/src/api/request.js 的 baseURL 是相对路径 '/api'，
#   与后端同域部署后自动生效，不会有跨域问题。
# ============================================================
set -euo pipefail

WEB_ROOT="/www/wwwroot/mental-health-web"
NGINX_USER="nginx"   # Ubuntu/Debian 为 www-data

log()  { echo -e "\n\033[1;36m==> $*\033[0m"; }
die()  { echo -e "\033[1;31m[错误] $*\033[0m" >&2; exit 1; }

SRC_DIR="${1:-}"
if [[ -z "$SRC_DIR" ]]; then
    SRC_DIR="$(pwd)/dist"
fi
[[ -d "$SRC_DIR" ]] || die "找不到前端产物目录：$SRC_DIR"
[[ -f "$SRC_DIR/index.html" ]] || die "目录中没有 index.html：$SRC_DIR"

[[ $EUID -eq 0 ]] || die "请用 root 执行：sudo bash deploy-web.sh"

log "1/4 检查产物"
FILE_COUNT="$(find "$SRC_DIR" -type f | wc -l)"
SIZE="$(du -sh "$SRC_DIR" | cut -f1)"
echo "    文件数: $FILE_COUNT    体积: $SIZE"

# 校验 baseURL 是相对路径（若是绝对 IP，部署后跨域/换域名会失效）
if grep -rqE 'baseURL:\s*["'"'"']https?://' "$SRC_DIR/assets/" 2>/dev/null; then
    echo -e "\033[1;33m[警告] 产物中检测到硬编码的绝对地址，请确认 request.js 的 baseURL 为 '/api'\033[0m"
fi

log "2/4 同步文件（先备份旧版本）"
mkdir -p "$WEB_ROOT"
TS="$(date +%Y%m%d-%H%M%S)"
if [[ -f "$WEB_ROOT/index.html" ]]; then
    cp -a "$WEB_ROOT" "$WEB_ROOT.bak-$TS"
    echo "    旧版本已备份：$WEB_ROOT.bak-$TS"
    # 只保留最近 3 份备份
    ls -dt "$WEB_ROOT".bak-* 2>/dev/null | tail -n +4 | xargs -r rm -rf
fi

# 用 rsync 保留属主并删除旧文件；无 rsync 则退化为 cp
if command -v rsync &>/dev/null; then
    rsync -a --delete "$SRC_DIR"/ "$WEB_ROOT"/
else
    find "$WEB_ROOT" -mindepth 1 -maxdepth 1 -exec rm -rf {} +
    cp -r "$SRC_DIR"/. "$WEB_ROOT"/
fi
echo "    已同步 $(find "$WEB_ROOT" -type f | wc -l) 个文件"

log "3/4 设置权限"
id "$NGINX_USER" &>/dev/null || NGINX_USER="www-data"
chown -R "$NGINX_USER:$NGINX_USER" "$WEB_ROOT" 2>/dev/null || true
find "$WEB_ROOT" -type d -exec chmod 755 {} \;
find "$WEB_ROOT" -type f -exec chmod 644 {} \;
echo "    属主: $NGINX_USER"

log "4/4 校验 nginx 配置并重载"
# 注意：不能写成 `nginx -t 2>&1 | tail -2 || die` ——
# 管道的退出码取自最后一个命令(tail)，nginx -t 失败也会返回 0，die 根本不会触发。
NGINX_T_OUT="$(nginx -t 2>&1)" && NGINX_T_RC=0 || NGINX_T_RC=$?
echo "$NGINX_T_OUT" | tail -2
[[ $NGINX_T_RC -eq 0 ]] || die "nginx 配置校验失败，未重载（上面的报错即为原因）"

# 重载优先用信号方式：某些机器的 systemd nginx 单元是 disabled 状态，
# `systemctl reload nginx` 会尝试重新拉起进程去抢 80/443 端口，
# 报 "bind() failed (98: Address already in use)" 并留下副作用。
if nginx -s reload 2>/dev/null; then
    echo "    ✓ 已通过 nginx -s reload 重载"
elif [[ -s /run/nginx.pid ]] && kill -HUP "$(cat /run/nginx.pid)" 2>/dev/null; then
    echo "    ✓ 已通过 HUP 信号重载"
else
    MASTER_PID="$(pgrep -f 'nginx: master' | head -1 || true)"
    if [[ -n "$MASTER_PID" ]]; then
        kill -HUP "$MASTER_PID" && echo "    ✓ 已向 master ($MASTER_PID) 发送 HUP 重载"
    else
        warn "nginx 重载失败，请手动执行：nginx -s reload"
    fi
fi
sleep 2
echo "    ✓ 完成"

echo
echo "  访问地址："
echo "    https://<你的域名>/"
echo "    https://<你的域名>:8443/  （备用入口）"
echo "    https://<你的域名>/health.html  （前端自检页，需 web/public/health.html）"
echo "    https://<你的域名>/healthz      （nginx 反代到后端 /api/，返回 401 属正常）"
