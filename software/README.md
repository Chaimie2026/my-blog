# 柴米 Chaimie · 桌面版

Java 17 + Swing 写的桌面客户端，界面沿用网站的深色主题。

## 功能

- 首页：介绍、统计、最新笔记
- 最新笔记：查看最近更新的两篇笔记，并可打开网站阅读全文
- 代码下载：下载桌面软件安装包、网页源代码、软件源代码
- 首次启动：必须先阅读并同意《隐私政策》
- 自动更新：启动时读取 GitHub 上的 `downloads/version.properties`，发现新版本后可下载新的 jar

## 本地构建

需要 JDK 17 或更新版本。

Windows：

```powershell
.\build.ps1
```

macOS / Linux：

```bash
chmod +x build.sh
./build.sh
```

构建产物：`build/ChaimieDesktop.jar`

直接运行：

```bash
java -jar build/ChaimieDesktop.jar
```

## 目录

```
software/
├── src/com/chaimie/desktop/
│   ├── ChaimieDesktopApp.java   主窗口与页面
│   ├── Ui.java                  Swing 主题与组件
│   ├── Privacy.java             隐私政策与同意状态
│   ├── Updater.java             GitHub 更新检查与下载
│   └── DownloadService.java     源码/安装包下载
├── build.ps1
├── build.sh
└── README.md
```

## 自动更新

版本清单地址：

```
https://raw.githubusercontent.com/Chaimie2026/my-blog/main/downloads/version.properties
```

格式：

```properties
version=1.0.0
url=https://raw.githubusercontent.com/Chaimie2026/my-blog/main/downloads/ChaimieDesktop.jar
sha256=...
notes=更新说明
```

发布新版本时：更新 `ChaimieDesktopApp.VERSION`，重新构建 jar，上传 jar，更新清单里的 `version`、`url`、`sha256` 和 `notes`。

## 隐私

软件不收集、不上传、不出售个人数据；没有账号、遥测和广告。
本地只保存隐私同意状态、界面偏好和更新缓存，位于 `~/.chaimie-desktop`，删除该文件夹即可清除。
