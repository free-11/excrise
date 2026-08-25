# MyLife Android 应用

这是面向个人自用的原生 Kotlin + Jetpack Compose 客户端，不使用 WebView，也不依赖微信登录。

## 构建 Debug APK

在 `D:\excise\android-app` 执行：

```powershell
D:\STUIDO\projects\tools\gradle-9.3.1\bin\gradle.bat assembleDebug `
  -PapiBaseUrl=http://192.168.1.100:8080/ `
  -PpersonalAuthKey=替换为你的个人密钥
```

APK 输出在：

`app/build/outputs/apk/debug/app-debug.apk`

模拟器可省略 `apiBaseUrl`，默认使用 `http://10.0.2.2:8080/`。真机需要把地址改成运行后端电脑的局域网 IP，手机和电脑连接同一个 Wi-Fi，并允许 Windows 防火墙放行 8080 端口。

## 后端配置

启动服务端时配置：

```powershell
$env:PERSONAL_AUTH_ENABLED="true"
$env:PERSONAL_AUTH_KEY="替换为你的个人密钥"
$env:PERSONAL_AUTH_USER_ID="你的 users.id"
```

个人密钥只用于自用场景。APK 中的密钥理论上可以被提取，因此不要把这个方案用于公开发布。
