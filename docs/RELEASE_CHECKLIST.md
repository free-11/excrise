# 发布清单（Release Checklist）

本文件汇总「健身记录个人版」从代码到可落地的完整发布步骤。构建环境：Windows + Gradle 9.3.1 + JDK 21 + Android SDK（D:\STUIDO）。

## 1. 构建产物

| 产物 | 路径 | 大小 | SHA-256 |
| --- | --- | --- | --- |
| 服务端可执行 jar | `server/target/fitness-server-1.0.0.jar` | ~50 MB | `4BFCD3E2CAF4F2E51C6C29904BEF5791F6DEF436D53C39CB69E01C5D341FA3B1` |
| Android 签名 APK | `android-app/app/build/outputs/apk/release/app-release.apk` | 12.24 MB | `729B2DDF8BD06EDD8DC52D16A6CEE14E8BED8C80DDDF6BFE33A1C4778CA79911` |

签名信息（V2）：`CN=Fitness Personal, OU=Personal, O=Fitness`，SHA-256 `5b7d8a1160ad4c09fe2e57ab45255c0f0f6bdb0ab97757b2e1d8252f9fbb0ec3`。

## 2. 服务端部署

### 方式 A：Docker（推荐）

```bash
docker build -t fitness-server:1.0.0 server/
docker run -d --name fitness-server -p 8080:8080 \
  -e DB_HOST='<db-host>' -e DB_PORT='3306' -e DB_DATABASE='fitness' \
  -e DB_USERNAME='<user>' -e DB_PASSWORD='<pass>' -e DB_SSL_MODE='VERIFY_IDENTITY' \
  -e JWT_SECRET='<64+ 随机字符>' \
  -e PERSONAL_AUTH_KEY='<随机密钥>' \
  -e PERSONAL_AUTH_USER_ID='1' \
  fitness-server:1.0.0
```

生产使用 `prod` profile（Dockerfile 已默认），不会自动执行 schema，需先在生产库执行 `server/src/main/resources/db/schema.sql` 或独立迁移脚本。

### 方式 B：直接运行 jar

```powershell
java -jar target/fitness-server-1.0.0.jar --spring.profiles.active=prod
```

环境变量同上。验证：`GET /api/v1/health` 返回 `{"data":{"status":"UP"}}`。

### 数据库

- 生产：MySQL 8，独立账号（不使用 root），开启 TLS，`sslMode=VERIFY_IDENTITY`。
- 开发：H2 文件库（`data/fitness.mv.db`），`dev` profile 自动执行 schema。

## 3. Android 签名 APK

签名密钥（个人签名，V2 已启用）：

- keystore：`android-app/keystore/fitness-release.jks`（**务必单独备份，丢失无法补发**）
- 配置：`android-app/keystore.properties`（已被 .gitignore 忽略）

构建命令：

```powershell
cd android-app
gradle.bat assembleRelease -PapiBaseUrl='https://api.example.com/' -PpersonalAuthKey='<与服务器 PERSONAL_AUTH_KEY 一致>'
```

- `apiBaseUrl` 默认 `http://10.0.2.2:8080/`（模拟器）；真机局域网测试改用 `http://<电脑局域网IP>:8080/`；生产使用 HTTPS 域名。
- 构建后可用 `apksigner verify --print-certs` 校验签名。

## 4. 真机安装验证（M4 剩余项）

1. 手机与电脑连同一 Wi-Fi，`ipconfig` 查看电脑局域网 IPv4。
2. 构建 `-PapiBaseUrl='http://<局域网IP>:8080/'` 的 Debug 或 Release APK，安装到 Android 8+ 手机。
3. 手机需允许「安装未知来源应用」；HTTP 明文流量已在 Manifest 开启（生产建议换 HTTPS）。
4. 按顺序验证：登录 → 开始训练（选动作、记组数/重量）→ 结束训练 → 历史可查 → 统计页有容量趋势和日历 → 个人资料可改 → 动作库可新增/删除自定义动作。

## 5. 发布前检查（引用生产运维清单）

- [ ] 独立 MySQL 账号 + TLS + `VERIFY_IDENTITY`
- [ ] 生产库已执行 schema（不会自动执行）
- [ ] `JWT_SECRET` / `PERSONAL_AUTH_KEY` / `PERSONAL_AUTH_USER_ID` / DB 变量已设置，不写进代码和日志
- [ ] Android `API_BASE_URL` 为 HTTPS 域名
- [ ] 用户协议与隐私政策已填写运营主体、联系方式
- [ ] keystore 与 keystore.properties 已单独离线备份
- [ ] 首次发布前执行 mysqldump 备份，验证可恢复
- [ ] 记录本次 APK SHA-256 与构建时间

## 6. 发布后监控

- 健康检查 `/actuator/health` 由负载均衡探测
- 告警项：5xx、个人登录失败率、数据库连接失败
- 单实例内存限流；多实例部署时需将限流迁移到网关或 Redis
