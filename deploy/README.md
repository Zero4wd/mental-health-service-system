# 部署包说明

大学生心理健康辅助服务系统 —— 云服务器部署资产，适用于阿里云 ECS 等 Linux 云服务器。

## 目录结构

```
deploy/
├── README.md                      ← 本文件，索引
├── config/
│   ├── mental-health.service      后端 systemd 单元（开机自启 + 崩溃自愈）
│   ├── nginx-mental-health.conf   nginx 统一配置（Web + API + 8443 备用入口）
│   └── secrets.env.example        密钥模板（数据库密码 / JWT / AI Key）
├── scripts/
│   ├── build-artifacts.sh         【本地】构建后端 jar 与前端 dist
│   ├── init-server.sh             【服务器】初始化环境、建账号目录、装数据库/nginx
│   ├── deploy-backend.sh          【服务器】部署后端并迁移到 systemd
│   ├── deploy-web.sh              【服务器】部署前端静态资源
│   ├── backup-db.sh               【服务器】数据库备份
│   ├── install-backup-cron.sh     【服务器】安装每日定时备份
│   └── health-check.sh            【服务器/任意】一键健康巡检
└── docs/
    └── 部署手册.md                 完整手册：选型 → 部署 → App 打包 → 迁移 → 运维 → 故障排查
```

## 完整部署流程（速查）

### 第 1 步 · 本地构建产物

```bash
bash deploy/scripts/build-artifacts.sh
# 产出：output/backend.jar、output/web-dist.zip、output/release-manifest.txt
```

### 第 2 步 · 初始化服务器（一次性）

```bash
# 以 root 登录新服务器后
bash deploy/scripts/init-server.sh
# 自动完成：装 Java17 / MariaDB / Nginx、建 mentalhealth 用户与目录、
#           建库建账号、配置主机防火墙、设置 nginx 开机自启
```

### 第 3 步 · 上传产物

```bash
scp output/backend.jar output/web-dist.zip root@<服务器IP>:/tmp/
scp backend/src/main/resources/sql/init.sql root@<服务器IP>:/tmp/
scp -r deploy root@<服务器IP>:/opt/deploy-pkg      # 部署脚本也送上去
```

### 第 4 步 · 导入数据库表结构

```bash
mysql -umentalhealth -p mental_health < /tmp/init.sql
# 核对：应输出 31 张表
mysql -umentalhealth -p -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='mental_health';"
```

### 第 5 步 · 配置密钥

```bash
install -m 600 /dev/null /etc/mental-health/secrets.env
vi /etc/mental-health/secrets.env     # 填 JWT_SECRET / AI_API_KEY / 数据库密码
```

### 第 6 步 · 部署后端与前端

```bash
bash deploy/scripts/deploy-backend.sh /tmp/backend.jar
unzip -q /tmp/web-dist.zip -d /tmp/web-dist      # ← 别忘了解压
bash deploy/scripts/deploy-web.sh /tmp/web-dist
```

### 第 7 步 · 申请 HTTPS 证书

```bash
# 前提：域名 A 记录已指向服务器公网 IP；大陆节点必须已完成备案
certbot certonly --nginx -d your.domain.com

# 把 config/nginx-mental-health.conf 里的 example.com 全部替换成实际域名
#   （3 处 server_name + 2 处证书路径）
cp deploy/config/nginx-mental-health.conf /etc/nginx/conf.d/mental-health.conf
nginx -t && nginx -s reload

# ⚠️ 必查：TLS 1.2 是否可用（Android 9 的硬性要求）
openssl s_client -tls1_2 -connect your.domain.com:443 -servername your.domain.com </dev/null | grep New,
# 期望：New, TLSv1.2, Cipher is ECDHE-RSA-AES256-GCM-SHA384
```

### 第 8 步 · 安装定时备份并巡检

```bash
bash deploy/scripts/install-backup-cron.sh
bash deploy/scripts/health-check.sh
```

## 关键设计决策

| 决策 | 原因 |
|---|---|
| **后端用 systemd 而非 nohup** | nohup 启动的进程：服务器重启不自动拉起、崩溃无人接管、日志无轮转、密钥只能明文写命令行 |
| **密钥放 `EnvironmentFile`（600）** | 写在 `ExecStart` 命令行里的密码，任何本地用户 `ps aux` 就能看到 |
| **业务数据库账号非 root** | 最小权限；root 账号被入侵即全库沦陷 |
| **TLS 必须同时开 1.2 与 1.3** | Android 9 只支持 TLS 1.2，只开 1.3 会连不上；Android 10+ 需要 1.3 |
| **域名必须备案（大陆节点）** | 云厂商按 SNI 丢包、且只拦 TLS 1.2 → Android 9 连不上。**换端口没用，8443 同样被拦** |
| **AI 密钥必须能被后端读到** | 后端已支持环境变量回退（`resolveApiKey()`）；旧 jar 会因 Spring 宽松绑定把 `AI_API_KEY` 映射成 `ai.api.key` 而读不到，**静默降级为预设话术** |
| **nginx 托管前端 + 反代 `/api/`** | 前端 `baseURL='/api'` 是相对路径，同域部署零跨域、不改一行代码 |
| **数据库每日备份** | 演示数据丢失不可逆；备份脚本带自校验与过期清理 |

## 轻量验证环境与生产推荐配置对照

快速验证时可采用轻量部署方式，正式长期运行推荐切换为标准生产配置（由 `deploy/scripts/` 与 `secrets.env` 模板支持）：

| 项 | 轻量验证环境 | 生产推荐配置 |
|---|---|---|
| 系统 | Alibaba Cloud Linux 3 / Ubuntu | 同（`init-server.sh` 自动识别 yum/apt） |
| 数据库 | MariaDB / MySQL | MariaDB / MySQL，`mentalhealth` 专用账号 |
| 应用目录 | 自定义目录 | `/opt/mental-health` |
| 运行用户 | 普通用户 | `mentalhealth`（系统用户，无登录 shell） |
| 进程管理 | nohup / 脚本托管 | systemd |
| 密钥管理 | 环境变量注入 | `/etc/mental-health/secrets.env`（权限 600） |
| 证书续期 | 手动更新证书 | certbot 定时续期 |
| 数据备份 | 手动导出 | 每日 mysqldump 定时备份与过期清理 |

**从验证环境迁移到标准生产配置的步骤见 `docs/部署手册.md`。**

## 注意事项

- 密钥文件（`secrets.env`）**不要提交到仓库**；`secrets.env.example` 是模板，可提交
- `deploy/_archive/` 里的旧配置基于 Ubuntu/apt 且路径已过时，仅作参考
- 每次部署后建议跑一次 `health-check.sh`，确认无异常项
- **Android App 的后端地址不在部署包里**（在 `android/app/build.gradle.kts`），
  换服务器后需重新打包，见 `docs/部署手册.md` 第 3 节
- 本机若无 Maven，`build-artifacts.sh` 会自动改用 `javac --release 17 -parameters` 增量编译；
  **`-parameters` 不能少**，否则 44 处路径参数接口全部 500

## 已验证状态

| 项目 | 状态 |
|---|---|
| 7 个 shell 脚本 `bash -n` 语法检查 | ✅ 全通过 |
| `build-artifacts.sh` 本地完整跑通 | ✅ 后端 32M + 前端 917KB + SHA256 清单 |
| `init-server.sh` / `deploy-backend.sh` / `deploy-web.sh` 在真实服务器执行 | ✅ 已完成一次完整迁移 |
| systemd 托管（开机自启 + 崩溃自愈 + journal 日志） | ✅ `active (running)` / `enabled` |
| 密钥经 `EnvironmentFile` 注入进程 | ✅ 三项密钥均已在 `/proc/<pid>/environ` 中确认 |
| AI 模型仅靠环境变量密钥即可调用 | ✅ 实测真实 LLM 回复 466 字符 |
| `init.sql` 与 MariaDB 10.5 / MySQL 8.x 兼容 | ✅ 31 张表，无 CTE/窗口函数/utf8mb3 |
