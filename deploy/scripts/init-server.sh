#!/usr/bin/env bash
# ============================================================
# 服务器初始化 —— 一次性脚本
#
# 用途：在新买的云服务器上安装运行环境、创建业务账号与目录、初始化数据库。
# 幂等：可重复执行，已完成的步骤会跳过。
#
# 用法（以 root 执行）：
#   sudo bash init-server.sh
#
# 兼容：Alibaba Cloud Linux 3 / RHEL 系（yum + MariaDB）
#       Ubuntu / Debian 系（apt + MySQL）
#
# 【前置条件】
#   1. 已开放安全组：22(SSH) 80(HTTP) 443(HTTPS) 8443(备用)
#   2. 已把域名 A 记录指向本机公网 IP（备案完成的大陆节点必需）
# ============================================================
set -euo pipefail

# ---------------- 可调参数 ----------------
DB_NAME="mental_health"
DB_USER="mentalhealth"          # 业务专用账号（不用 root）
WEB_ROOT="/www/wwwroot/mental-health-web"
APP_HOME="/opt/mental-health"
SECRET_DIR="/etc/mental-health"
RUN_USER="mentalhealth"         # 运行后端的系统用户
BACKUP_DIR="/var/backups/mental-health"

log()  { echo -e "\n\033[1;36m==> $*\033[0m"; }
warn() { echo -e "\033[1;33m[警告] $*\033[0m"; }
die()  { echo -e "\033[1;31m[错误] $*\033[0m" >&2; exit 1; }

[[ $EUID -eq 0 ]] || die "请用 root 执行：sudo bash init-server.sh"

# ---------------- 1. 系统识别 ----------------
log "1/8 识别操作系统与包管理器"
if [[ -f /etc/os-release ]]; then
    . /etc/os-release
    OS_NAME="${PRETTY_NAME:-unknown}"
else
    OS_NAME="unknown"
fi
if command -v yum &>/dev/null; then
    PKG=yum; PKG_INSTALL="yum install -y"; PKG_UPDATE="yum makecache -q"
elif command -v apt-get &>/dev/null; then
    PKG=apt-get; PKG_INSTALL="apt-get install -y"; PKG_UPDATE="apt-get update -q"
else
    die "未识别的包管理器（仅支持 yum / apt）"
fi
echo "    系统: $OS_NAME"
echo "    包管理器: $PKG"

# ---------------- 2. 基础依赖 ----------------
log "2/8 安装基础依赖"
$PKG_UPDATE >/dev/null 2>&1 || true
if [[ "$PKG" == "yum" ]]; then
    $PKG_INSTALL curl wget unzip vim cronie openssl chrony >/dev/null 2>&1 || $PKG_INSTALL curl wget unzip vim cronie openssl
else
    $PKG_INSTALL curl wget unzip vim cron openssl >/dev/null 2>&1 || $PKG_INSTALL curl wget unzip vim cron openssl
fi

# certbot：申请与自动续期 HTTPS 证书（长期部署的硬需求）
if ! command -v certbot &>/dev/null; then
    if [[ "$PKG" == "yum" ]]; then
        $PKG_INSTALL certbot python3-certbot-nginx &>/dev/null 2>&1 || $PKG_INSTALL certbot &>/dev/null 2>&1 || true
    else
        $PKG_INSTALL certbot python3-certbot-nginx &>/dev/null 2>&1 || $PKG_INSTALL certbot &>/dev/null 2>&1 || true
    fi
fi
if command -v certbot &>/dev/null; then
    echo "    certbot: $(certbot --version 2>&1 | head -1)"
    systemctl list-timers 2>/dev/null | grep -c certbot >/dev/null \
        || echo "    ℹ️ 续期定时器未检出，首次 certbot 运行后会自动创建"
else
    warn "certbot 安装失败，HTTPS 证书需手动配置（可改用宝塔面板申请证书）"
fi

# 时区同步（数据库与应用的时间一致性直接影响推荐算法与日志排查）
timedatectl set-timezone Asia/Shanghai 2>/dev/null || ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime
echo "    时区: $(date '+%Z %F %T')"

# ---------------- 3. Java 17 ----------------
log "3/8 安装 Java 17"
if java -version 2>&1 | grep -c '"17\.' >/dev/null; then
    echo "    已安装：$(java -version 2>&1 | head -1)"
else
    if [[ "$PKG" == "yum" ]]; then
        $PKG_INSTALL java-17-openjdk-headless >/dev/null 2>&1 || $PKG_INSTALL java-17-openjdk
    else
        $PKG_INSTALL openjdk-17-jdk-headless >/dev/null 2>&1 || $PKG_INSTALL openjdk-17-jdk
    fi
    echo "    安装完成：$(java -version 2>&1 | head -1)"
fi
JAVA_BIN="$(command -v java)"
echo "    JAVA_HOME 候选: $(dirname "$(dirname "$JAVA_BIN")")"

# ---------------- 4. 数据库 ----------------
log "4/8 安装数据库（MariaDB / MySQL）"
DB_INSTALLED=0
if command -v mysqld &>/dev/null || command -v mariadbd &>/dev/null; then
    DB_INSTALLED=1
    echo "    已安装：$(mysqld --version 2>/dev/null | head -1)"
else
    if [[ "$PKG" == "yum" ]]; then
        $PKG_INSTALL mariadb-server >/dev/null 2>&1 && DB_INSTALLED=1
    else
        $PKG_INSTALL mysql-server >/dev/null 2>&1 && DB_INSTALLED=1
    fi
fi
[[ $DB_INSTALLED -eq 1 ]] || warn "数据库安装失败，请手动安装 mariadb-server 或 mysql-server"

# 启动并设为开机自启（服务名因发行版而异）
for svc in mariadb mysqld mysql; do
    if systemctl list-unit-files 2>/dev/null | grep -c "^${svc}.service" >/dev/null; then
        systemctl enable "$svc" >/dev/null 2>&1 || true
        systemctl start  "$svc" >/dev/null 2>&1 || true
        echo "    数据库服务: $svc（已设为开机自启）"
        break
    fi
done

# ---------------- 5. Nginx ----------------
log "5/8 安装 Nginx"
if ! command -v nginx &>/dev/null; then
    if [[ "$PKG" == "yum" ]]; then
        $PKG_INSTALL nginx >/dev/null 2>&1 || warn "nginx 安装失败"
    else
        $PKG_INSTALL nginx >/dev/null 2>&1 || warn "nginx 安装失败"
    fi
fi
if command -v nginx &>/dev/null; then
    echo "    nginx: $(nginx -v 2>&1)"
    # 【关键】必须 enable，否则服务器重启后 nginx 不会自启
    systemctl enable nginx >/dev/null 2>&1 && echo "    ✓ 已设为开机自启" || warn "nginx enable 失败，请手动 systemctl enable nginx"
    # 确认 include conf.d（Aliyun Linux 默认就有；Ubuntu 需确认）
    if ! grep -q "include.*conf.d" /etc/nginx/nginx.conf 2>/dev/null; then
        warn "/etc/nginx/nginx.conf 未包含 conf.d，请确认配置放置位置"
    fi
fi

# ---------------- 6. 业务用户与目录 ----------------
log "6/8 创建业务用户与目录"
if ! id "$RUN_USER" &>/dev/null; then
    useradd -r -m -s /sbin/nologin "$RUN_USER" && echo "    ✓ 创建系统用户 $RUN_USER"
else
    echo "    用户 $RUN_USER 已存在"
fi
mkdir -p "$APP_HOME" "$WEB_ROOT" "$SECRET_DIR" "$BACKUP_DIR" /www/wwwroot
chown -R "$RUN_USER:$RUN_USER" "$APP_HOME"
chown -R nginx:nginx "$WEB_ROOT" 2>/dev/null || chown -R www-data:www-data "$WEB_ROOT" 2>/dev/null || true
# 密钥目录只有 root 能进
chmod 700 "$SECRET_DIR"
chmod 755 "$APP_HOME" "$WEB_ROOT" "$BACKUP_DIR"
echo "    应用目录: $APP_HOME"
echo "    静态目录: $WEB_ROOT"
echo "    密钥目录: $SECRET_DIR (700)"
echo "    备份目录: $BACKUP_DIR"

# ---------------- 7. 数据库与账号 ----------------
log "7/8 初始化数据库与业务账号"
read -rsp "请输入数据库 root 密码（回车后留空则尝试免密）: " MYSQL_ROOT_PW; echo
MYSQL_ARGS=""
[[ -n "$MYSQL_ROOT_PW" ]] && MYSQL_ARGS="-p${MYSQL_ROOT_PW}"

read -rsp "请输入业务账号 ${DB_USER} 的数据库密码: " DB_PASS; echo
DB_PASS="${DB_PASS:-$(head -c 18 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 16)}"
echo "    业务账号密码: ${DB_PASS}  ← 请立刻抄下，配置到 secrets.env"

mysql -uroot $MYSQL_ARGS <<SQL 2>/dev/null || warn "数据库初始化失败，请手动执行"
CREATE DATABASE IF NOT EXISTS ${DB_NAME} DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE USER IF NOT EXISTS '${DB_USER}'@'localhost' IDENTIFIED BY '${DB_PASS}';
CREATE USER IF NOT EXISTS '${DB_USER}'@'127.0.0.1' IDENTIFIED BY '${DB_PASS}';
ALTER USER '${DB_USER}'@'localhost' IDENTIFIED BY '${DB_PASS}';
ALTER USER '${DB_USER}'@'127.0.0.1' IDENTIFIED BY '${DB_PASS}';
GRANT ALL PRIVILEGES ON ${DB_NAME}.* TO '${DB_USER}'@'localhost';
GRANT ALL PRIVILEGES ON ${DB_NAME}.* TO '${DB_USER}'@'127.0.0.1';
FLUSH PRIVILEGES;
SQL
echo "    ✓ 数据库 ${DB_NAME} 与账号 ${DB_USER} 就绪"

# ---------------- 8. 防火墙 ----------------
log "8/8 配置主机防火墙"
if command -v firewall-cmd &>/dev/null; then
    systemctl enable --now firewalld >/dev/null 2>&1 || true
    for p in 22 80 443 8443; do
        firewall-cmd --permanent --add-port=$p/tcp >/dev/null 2>&1 || true
    done
    firewall-cmd --reload >/dev/null 2>&1 || true
    echo "    firewalld 已放行 22/80/443/8443"
elif command -v ufw &>/dev/null; then
    ufw allow 22/tcp  >/dev/null 2>&1 || true
    ufw allow 80/tcp  >/dev/null 2>&1 || true
    ufw allow 443/tcp >/dev/null 2>&1 || true
    ufw allow 8443/tcp >/dev/null 2>&1 || true
    ufw --force enable >/dev/null 2>&1 || true
    echo "    ufw 已放行 22/80/443/8443"
else
    warn "无 firewalld/ufw，请依赖云厂商安全组（务必手动放行 22/80/443/8443）"
fi

# ---------------- 完成 ----------------
cat <<EOF

════════════════════════════════════════════════════════════
  ✅ 服务器初始化完成
════════════════════════════════════════════════════════════
  应用目录   $APP_HOME
  静态目录   $WEB_ROOT
  密钥目录   $SECRET_DIR/secrets.env  (权限 600)
  备份目录   $BACKUP_DIR
  数据库     ${DB_NAME} / 账号 ${DB_USER}
  业务密码   ${DB_PASS}

  下一步：
    1) 导入表结构：mysql -u${DB_USER} -p ${DB_NAME} < init.sql
    2) 配置密钥：  vi ${SECRET_DIR}/secrets.env
    3) 部署后端：  bash deploy-backend.sh
    4) 部署前端：  bash deploy-web.sh
    5) 申请证书：  certbot certonly --nginx -d 你的域名
    6) 安装备份：  bash install-backup-cron.sh
════════════════════════════════════════════════════════════
EOF
