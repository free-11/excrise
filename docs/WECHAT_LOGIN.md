# 微信小程序登录配置

> **已废弃（2026-08-05）**：客户端已改为 Android 原生应用，微信登录链路（`WechatClient`、`/api/v1/auth/login`、AppID/AppSecret 配置）已从服务端移除。当前仅保留个人登录 `/api/v1/auth/personal-login`。本文档仅作历史归档，不再适用于当前系统。

## 登录链路

1. 小程序用户点击登录按钮。
2. 小程序调用 `wx.login()` 获取一次性 `code`。
3. 小程序把 `code` POST 到 `/api/v1/auth/login`。
4. 后端使用微信 AppID 和 AppSecret 调用 `jscode2session`，只保存微信返回的 `openid`。
5. 后端签发自己的 JWT，小程序保存 JWT，后续请求使用 `Authorization: Bearer <token>`。

AppSecret 只放在后端环境变量中，绝不能写入小程序代码或提交到仓库。

## 微信平台配置

1. 在微信公众平台注册或打开小程序，获取 AppID 和 AppSecret。
2. 微信开发者工具项目中的 AppID 必须与该小程序一致。
3. 上线前在小程序后台的“开发管理”中配置 request 合法域名，例如 `https://api.example.com`。
4. 合法域名必须使用 HTTPS；本地开发才使用“ 不校验合法域名 ”。

当前项目的开发者工具配置使用 `wx6833e9ca6e23c9af`。如果这不是实际小程序 AppID，需要同步修改两个 `project.config.json` 文件。

## 后端生产环境

生产环境必须显式使用 `prod` profile，并设置以下变量：

```powershell
$env:SPRING_PROFILES_ACTIVE = "prod"
$env:WX_APPID = "wx..."
$env:WX_SECRET = "微信后台生成的 AppSecret"
$env:JWT_SECRET = "至少 32 字节的随机字符串"
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://127.0.0.1:3306/fitness?useSSL=true&serverTimezone=Asia/Shanghai"
$env:SPRING_DATASOURCE_USERNAME = "fitness"
$env:SPRING_DATASOURCE_PASSWORD = "数据库密码"
```

启动后端前，把 `miniprogram/utils/config.ts` 中的 `BASE_URL` 改成后端 HTTPS 地址：

```ts
export const BASE_URL = 'https://api.example.com'
export const FIXED_LOGIN_CODE = ''
```

生产环境缺少 `WX_APPID`、`WX_SECRET` 或 `JWT_SECRET` 时，服务应当启动失败，不应使用模拟登录。

## 本地联调

本地使用：

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
mvn spring-boot:run
```

`dev` profile 会开启 H2 和模拟微信登录，后端不会访问微信服务器。真机不能访问 `localhost`，需要把 `BASE_URL` 改为局域网 HTTPS/可访问地址，并在开发者工具中临时关闭合法域名校验。
