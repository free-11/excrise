# MyLife 健身训练记录

MyLife 是一套面向个人训练场景的健身记录应用，由原生 Android 客户端和 Spring Boot 服务端组成。它把训练计划、动作选择、组次记录、热量与时长统计、体重趋势和每日步数集中在一个简洁的移动端界面中。

项目当前提供完整的账号、训练和数据回顾流程，适合个人部署、课程设计或 Android + Java 全栈项目实践。

需要用于课程展示、项目申报或成果介绍时，可参阅 [项目简介](PROJECT_INTRODUCTION.md)。

## 应用预览

### 登录与注册

<p align="center">
  <img src="images/登录.jpg" alt="登录页面" width="32%" />
  <img src="images/注册.jpg" alt="注册页面" width="32%" />
</p>

支持用户名密码登录与注册。注册时可设置昵称，登录状态通过 JWT 保存。

### 首页与训练计划

<p align="center">
  <img src="images/首页.jpg" alt="首页概览" width="32%" />
  <img src="images/训练页.jpg" alt="训练计划" width="32%" />
</p>

首页汇总当天消耗、当前体重、累计训练次数、训练容量、训练时长和步数，并展示当前计划及最近训练。训练页可以从当天计划直接开始，也可以自行选择动作。

### 动作选择与训练记录

<p align="center">
  <img src="images/选择健身动作页.jpg" alt="选择健身动作" width="32%" />
  <img src="images/训练中记录页.jpg" alt="训练中记录" width="32%" />
  <img src="images/训练结束页.jpg" alt="训练完成总结" width="32%" />
</p>

动作库支持关键词、训练类别和肌群筛选。训练过程中可以记录重量、次数、时长或距离；结束后生成训练摘要、热量与时长统计、锻炼肌群图，并可保存或分享训练海报。

### 统计与个人数据

<p align="center">
  <img src="images/统计页.jpg" alt="训练统计" width="32%" />
  <img src="images/个人资料页.jpg" alt="个人资料" width="32%" />
</p>

统计页按月展示训练天数、时长、热量和每日训练部位。个人页管理身高、目标和体重记录，同时汇总今日步数、锻炼时长、热量消耗与体重趋势。

## 主要功能

- 用户注册、登录和 JWT 身份认证
- 个人资料、训练目标与体重趋势管理
- 自定义动作库，支持类别、肌群和关键词筛选
- 多日训练计划的创建、编辑和启用
- 实时训练计时与组次记录
- 按动作类型记录重量、次数、时长和距离
- 训练容量、热量、时长等统计；服务端提供 1RM 统计接口
- 月度训练日历与单日训练详情
- 正反面人体肌群训练结果展示
- 训练总结海报的保存与分享
- Android 传感器、Health Connect 与 vivo 健康步数读取
- 服务端提供训练记录只读分享接口（客户端尚未接入）

## 技术栈

| 模块 | 技术 |
| --- | --- |
| Android | Kotlin、Jetpack Compose、Material 3、Navigation Compose |
| 网络与异步 | Retrofit、OkHttp、Gson、Kotlin Coroutines |
| 健康数据 | Android Sensor、Health Connect、vivo 健康 |
| 服务端 | Java 21、Spring Boot 3.3.5、Spring Security |
| 数据访问 | MyBatis-Plus、H2（开发）、MySQL 8（生产） |
| 接口与认证 | REST API、JWT、OpenAPI / Swagger UI |
| 部署 | Maven、systemd、Nginx、MySQL |

## 项目结构

```text
.
├── android-app/                 # 原生 Android 客户端
│   └── app/src/
│       ├── main/                # Compose 页面、网络层和业务代码
│       └── test/                # Android 单元测试
├── server/                      # Spring Boot REST 服务
│   └── src/
│       ├── main/                # 认证、动作、计划、训练、统计等模块
│       └── test/                # 服务端单元测试
├── deploy/                      # Nginx、systemd、MySQL 与备份配置
├── docs/                        # 设计方案、开发计划和发布文档
├── images/                      # README 使用的应用截图
└── scripts/                     # 人体肌群数据生成脚本
```

## 本地运行

### 环境要求

- JDK 21（服务端）
- Maven 3.9+
- Android Studio（支持 Android Gradle Plugin 9.1.1）
- Gradle 9.3.1（使用命令行构建时需安装并加入 `PATH`）
- Android SDK 36
- Android 8.0 / API 26 或更高版本的设备或模拟器

### 1. 启动服务端

本地开发使用 H2 文件数据库。仓库默认 profile 为生产环境，因此开发时必须显式启用 `dev`：

```powershell
cd server
$env:SPRING_PROFILES_ACTIVE="dev"
mvn spring-boot:run
```

服务启动后可访问：

- 健康检查：`http://localhost:8080/api/v1/health`
- Swagger UI：`http://localhost:8080/swagger-ui.html`

开发数据库默认写入 `D:/excise/data/fitness`。如果项目位于其他目录，请修改 `server/src/main/resources/application-dev.yml` 中的 H2 地址。

### 2. 配置并运行 Android 客户端

使用 Android Studio 打开 `android-app` 目录，等待 Gradle 同步完成后运行 `app`。

构建时可以通过 `apiBaseUrl` 指定服务端地址：

```powershell
cd android-app
gradle assembleDebug -PapiBaseUrl=http://10.0.2.2:8080/
```

- Android 模拟器访问本机服务端：`http://10.0.2.2:8080/`
- 真机调试：改为运行服务端电脑的局域网 IP，例如 `http://192.168.1.100:8080/`
- 真机和电脑需连接同一网络，并确保防火墙允许访问 `8080` 端口

Debug APK 输出目录：

```text
android-app/app/build/outputs/apk/debug/app-debug.apk
```

## 测试

运行服务端测试：

```powershell
cd server
mvn test
```

运行 Android 单元测试：

```powershell
cd android-app
gradle testDebugUnitTest
```

## 生产部署

生产环境使用 MySQL，并通过环境变量注入数据库密码和 JWT 密钥。仓库的 `deploy` 目录提供：

- systemd 服务单元
- Nginx HTTPS 反向代理配置
- MySQL 低内存配置
- 数据库定时备份脚本与 timer
- 生产环境变量模板

具体步骤见 [生产运维文档](docs/PRODUCTION_OPERATIONS.md) 和 [部署说明](deploy/README.md)。生产环境必须使用足够强度的 `JWT_SECRET`，并妥善保管数据库凭据与 Android 签名文件。

## API 模块

服务端接口统一使用 `/api/v1` 前缀，主要模块包括：

| 路径 | 说明 |
| --- | --- |
| `/auth` | 注册与登录 |
| `/users` | 当前用户资料 |
| `/exercises` | 动作库管理 |
| `/plans` | 训练计划管理 |
| `/sessions` | 训练过程、组次和历史记录 |
| `/stats` | 概览、日历、容量和 1RM 统计 |
| `/weights` | 体重记录 |
| `/shares` | 训练记录分享 |

## 安全说明

- 不要提交 `keystore.properties`、`.jks`、数据库文件或生产环境变量。
- 开发 profile 内置的 JWT 密钥仅用于本地调试，不能用于生产环境。
- APK 中的配置可能被提取，不应在客户端内保存生产密钥。
- 对公网部署时应使用 HTTPS，并限制数据库仅允许可信网络访问。

## License

本项目使用 [Apache License 2.0](LICENSE)。
