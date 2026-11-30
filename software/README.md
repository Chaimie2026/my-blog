# 柴米啟動器 · Chaimie Launcher

Java 17 + Swing 寫的 PCL 風格桌面啟動器。網站的文章、社群連結與隱私政策都打包在安裝包裡，啟動後可以離線閱讀。

## 功能

- PCL 風格的自繪視窗：自訂標題列、側邊導覽、啟動畫面與視窗按鈕
- 首頁、最新筆記、筆記詳情、社群、關於、隱私政策
- 繁體中文 / 简体中文 / English 三語切換，記住上次選擇
- 兩篇筆記與隱私政策隨包提供，離線可讀
- 原始碼 ZIP 直接從 GitHub 下載
- 首次啟動必須閱讀並同意《隱私政策》
- 安裝程式不內建 Java；由 `ChaimieLauncher.exe` 偵測 Java 17+，找不到時先顯示隱私政策，同意後自動從 GitHub 下載精簡 Java 17 執行環境（jlink 裁剪），解壓到啟動器自己的 `runtime` 目錄直接使用
- 檢查更新只讀取 GitHub 版本清單，有新版本時打開下載頁面

## 版本单一来源

版本号只写在 `VERSION` 文件里。`build.ps1` 会把它写进 jar 的 `version.txt`、生成 `LauncherVersion.cs`、并通过 `/DMyAppVersion` 传给安装脚本；`release.ps1` 再用它生成下载文件名、`version.properties` 和 `assets/js/release-info.js`。

安装包、源码包、`version.properties` 和裁剪后的 Java 运行时统一发布到下载仓库 `Chaimie2026/chaimie-downloads`；网站和启动器都从那里取文件。

发版时只需改 `VERSION`，然后运行：

```powershell
.\release.ps1
```

## Windows 建置

需要 JDK 17 或更新版本。安装程序与卸载程序是自绘的 C# WinForms 程序，直接由 `csc.exe` 编译，不再依赖 Inno Setup。

```powershell
# 只建 jar 与启动器
.\build.ps1

# 建置 + 打包下载文件（安装程式、源码 ZIP、version.properties、Java runtime）
.\release.ps1

# 只重建裁剪后的 Java 运行时（产物在 build\downloads\runtime）
.\make-runtime.ps1 -Force
```

产物：

- `build/ChaimieDesktop.jar`
- `build/package/ChaimieLauncher.exe`
- `build/package/Uninstall.exe`
- `build/installer/ChaimieDesktop-Setup-<version>.exe`

安装包内嵌 `payload.zip`，安装时解压到用户选择的目录，并写入开始菜单快捷方式与 `HKCU` 卸载注册表项。静默用法：`ChaimieDesktop-Setup-<version>.exe /S /D=<目录>`；卸载器支持 `/S`。

## macOS / Linux

```bash
chmod +x build.sh run.sh
./build.sh
./run.sh
```

## 目錄

```
software/
├── src/com/chaimie/desktop/
│   ├── ChaimieDesktopApp.java   主視窗、頁面與啟動畫面
│   ├── Ui.java                  Swing 主題與元件
│   ├── I18n.java                三語文案與語言設定
│   ├── ContentStore.java        讀取打包的網站內容
│   ├── Html.java                深色 HTML 閱讀面板
│   ├── Privacy.java             首次啟動的隱私同意
│   └── Updater.java             GitHub 版本檢查
├── src/resources/content/       打包的筆記與隱私政策
├── launcher/ChaimieLauncher.cs  偵測並自動準備 Java 的 Windows 啟動器
├── installer/
│   ├── SetupCommon.cs           自繪安裝介面共用元件
│   ├── ChaimieSetup.cs          安裝程式（選目錄、進度、完成頁）
│   ├── ChaimieUninstall.cs      卸載程式（清理快捷方式與註冊表）
│   └── JAVA-REQUIREMENT.txt     Java 說明
├── make-icon.ps1                產生 PNG / ICO 圖示
├── make-runtime.ps1             jlink 裁剪 Java 17 執行環境
├── build.ps1
└── release.ps1
```

## 版本清單

```
https://raw.githubusercontent.com/Chaimie2026/chaimie-downloads/main/version.properties
```

```properties
version=<VERSION>
url=https://raw.githubusercontent.com/Chaimie2026/chaimie-downloads/main/ChaimieDesktop-Setup-<VERSION>.exe
notes=更新說明
```

## 隱私

不收集、不上傳、不出售個人資料；沒有帳號、遙測和廣告。本地只保存隱私同意狀態、介面語言，以及避免重複啟動的空鎖定檔，位於 `~/.chaimie-desktop`，刪除該資料夾即可清除。安裝程式不內建 Java；缺少 Java 17+ 時，啟動器只會在同意隱私政策後連線 GitHub 下載精簡執行環境，並解壓到自己的 `runtime` 目錄。
