# 基于多端协同的大学生心理健康辅助服务系统

毕业设计项目（独立设计开发），面向**学生、心理咨询师、系统管理员**三类角色，构建“情绪打卡 → 量表测评 → 内容推荐 → 预约咨询 → 咨询回访 → 数据授权”的业务闭环，配套 **Web 端（Vue 3）** 与 **Android 学生端（Kotlin）**。

## 技术栈

| 端 / 层 | 技术选型 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.2、MyBatis、MySQL 8、JWT（自研拦截器 + 自定义注解鉴权）、BCrypt（spring-security-crypto）、springdoc-openapi |
| Web 前端 | Vue 3、Element Plus、ECharts、Axios、Pinia、Vue Router、Vite |
| Android 端 | Kotlin、Retrofit / OkHttp、Room、MVVM（ViewModel + LiveData）、协程 |
| 部署运维 | Nginx（反向代理 / HTTPS）、systemd、Shell 运维脚本（备份、健康巡检） |

## 核心设计

- **分层后端与建模**：按 Controller–Service–Mapper 分层实现，共 31 张数据表、15 个 Controller、135 个接口方法、22 个业务 Service 实现类，统一 `{code, message, data}` 响应结构。
- **认证与三角色权限控制**：自研 `JwtInterceptor` 结合 `@RoleRequired`（支持类级与方法级声明、双层校验）完成 RBAC 鉴权；密码采用 BCrypt 哈希存储；配合“学生自助数据授权”机制约束咨询师对学生心理档案的访问边界。
- **配置驱动的加权内容推荐**：综合情绪标签、量表测评结果、文章标签及用户浏览行为信号计算内容推荐分；权重持久化在数据库配置表中，管理端修改后下一次推荐即生效，无需重启服务。
- **测评风险分层与干预闭环**：量表提交后按得分映射 Level 1–4 风险等级，与咨询师人工标记合并去重，为咨询师工作台提供重点关注学生列表、预约咨询、咨询记录与随访干预入口。
- **AI 对话与成长计划集成**：后端统一网关调用 OpenAI 兼容的大模型接口（密钥仅通过后端环境变量 `AI_API_KEY` 注入，不向前端暴露）；支持管理端动态调整模型参数；当密钥缺失或外部模型调用异常时，自动降级为本地关键词匹配话术模板，保证核心流程可用。

## 功能结构

![系统总体功能结构](docs/images/functional-overview.png)

三角色端功能结构详见 `docs/images/`（学生端、咨询师端、管理员端）。

## 目录结构

```text
├── backend/                 # Spring Boot 后端（含数据库初始化脚本 src/main/resources/sql/init.sql）
├── web/                     # Vue 3 Web 前端
├── android/                 # Android Kotlin 客户端
├── deploy/                  # 云服务器部署资产（systemd / Nginx 配置、部署与运维脚本、部署手册）
└── docs/images/             # 功能结构图
```

## 本地启动

### 1. 数据库与后端

1. 安装 MySQL 8，执行 `backend/src/main/resources/sql/init.sql` 创建数据库 `mental_health`、表结构与演示数据。
2. 按需修改 `backend/src/main/resources/application.yml` 中的数据源账号密码，或通过环境变量覆盖。
3. （可选）配置 AI 对话密钥环境变量 `AI_API_KEY`；不配置时系统自动使用关键词模板降级回复。
4. 启动后端（默认端口 `8080`，接口文档入口 `/swagger-ui.html`）：

```bash
cd backend
mvn spring-boot:run
```

> 生产部署时请通过环境变量覆盖 `JWT_SECRET` 与 `SPRING_DATASOURCE_PASSWORD`，不要使用配置文件中的本地默认值。

### 2. Web 前端

```bash
cd web
npm install
npm run dev
```

### 3. Android 端

使用 Android Studio 打开 `android/` 目录，或通过命令行构建（本地模拟器联调后端请指向 `10.0.2.2`）：

```bash
cd android
./gradlew assembleDebug -PdebugBaseUrl=http://10.0.2.2:8080/api/
```

## 服务器部署

完整流程见 [部署手册](deploy/docs/部署手册.md) 与 [deploy/README.md](deploy/README.md)，支持一键构建产物、初始化环境、systemd 托管、Nginx 配置、数据库定时备份与健康巡检。

## 本地演示账号

`init.sql` 预置了仅用于本地开发与演示的种子账号（部署到公网后请立即修改默认密码）：

- 管理员：`admin / admin123`
- 心理服务人员：`counselor / 123456`
- 学生：`student / 123456`
