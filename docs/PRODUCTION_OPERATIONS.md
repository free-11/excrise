# 生产运维清单

## 发布前

- 使用独立的 MySQL 账号，只授予业务库所需权限，不使用 `root`。
- 开启 MySQL TLS，并让运行 Java 的 JVM 信任数据库 CA。生产连接固定使用 `sslMode=VERIFY_IDENTITY`，不会接受降级为明文连接。
- 在生产数据库执行经过审核的 `schema.sql` 或独立迁移脚本。生产配置不会自动执行 schema。
- 设置 `JWT_SECRET`、`PERSONAL_AUTH_KEY`、`PERSONAL_AUTH_USER_ID`、数据库连接变量，不把它们写进代码或日志。
- 将 Android 应用的 `API_BASE_URL` 设置为 HTTPS API 域名。
- 将实际运营主体、联系方式、生效日期和隐私负责人信息填写到用户协议及隐私政策。
- 离线备份 `android-app/keystore/fitness-release.jks` 与 `keystore.properties`（签名密钥丢失后无法对已安装应用补发升级）。

## 备份与恢复

发布前和每天至少执行一次逻辑备份，并把备份保存到与数据库不同的存储位置：

\`\`\`powershell
mysqldump --single-transaction --routines --triggers -h $env:DB_HOST -u $env:DB_USERNAME -p $env:DB_DATABASE > fitness-backup.sql
\`\`\`

恢复必须先在隔离数据库演练，再切换业务流量。备份至少保留最近 7 天，并定期验证备份可以恢复。

## 健康检查

生产只暴露 `/actuator/health` 和 `/api/v1/health`，不暴露 Swagger。负载均衡器应探测 `/actuator/health`，并对 5xx、个人登录失败率、数据库连接失败告警。

## 限流说明

当前应用对登录和公开分享接口提供单实例内存限流。部署多个后端实例时，必须把限流迁移到网关或 Redis，否则每个实例都有独立额度。
