package com.chaimie.desktop;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/** Traditional Chinese, Simplified Chinese and English copy for the launcher. */
public final class I18n {
    public enum Lang {
        ZH_HANT("zh-Hant", "繁體中文", "繁"),
        ZH_HANS("zh-Hans", "简体中文", "简"),
        EN("en", "English", "EN");

        private final String code;
        private final String label;
        private final String shortLabel;

        Lang(String code, String label, String shortLabel) {
            this.code = code;
            this.label = label;
            this.shortLabel = shortLabel;
        }

        public String code() {
            return code;
        }

        public String label() {
            return label;
        }

        public String shortLabel() {
            return shortLabel;
        }
    }

    public record Note(String slug, String title, String date, String read, String tag, String excerpt) {
    }

    private static final Path SETTINGS_FILE = Path.of(System.getProperty("user.home"),
            ".chaimie-desktop", "settings.properties");
    private static final I18n INSTANCE = new I18n();

    private final Map<String, String> strings = new HashMap<>();
    private Lang lang;

    private I18n() {
        lang = loadLanguage();
        install();
    }

    public static I18n get() {
        return INSTANCE;
    }

    public Lang lang() {
        return lang;
    }

    public String t(String key) {
        return strings.getOrDefault(key, key);
    }

    public String format(String key, Object... values) {
        String text = t(key);
        for (int i = 0; i < values.length; i++) {
            text = text.replace("{" + i + "}", String.valueOf(values[i]));
        }
        return text;
    }

    public void setLang(Lang next) {
        if (next == null || next == lang) return;
        lang = next;
        install();
        saveLanguage();
    }

    public List<Note> notes() {
        List<Note> notes = new ArrayList<>();
        notes.add(new Note("content-cleanup", t("note.cleanup.title"), t("note.cleanup.date"),
                t("note.cleanup.read"), t("note.cleanup.tag"), t("note.cleanup.excerpt")));
        notes.add(new Note("code-review", t("note.review.title"), t("note.review.date"),
                t("note.review.read"), t("note.review.tag"), t("note.review.excerpt")));
        return notes;
    }

    private void install() {
        strings.clear();
        switch (lang) {
            case ZH_HANS -> addSimplified();
            case EN -> addEnglish();
            default -> addTraditional();
        }
        addShared();
    }

    private void addShared() {
        put("app.name", switch (lang) {
            case ZH_HANS -> "柴米启动器";
            case EN -> "Chaimie Launcher";
            default -> "柴米啟動器";
        });
        put("app.windowTitle", t("app.name") + " · Chaimie Launcher");
        put("app.sub", "CHAIMIE LAUNCHER");
        put("lang.hant", "繁體中文");
        put("lang.hans", "简体中文");
        put("lang.en", "English");
        put("action.github", "GitHub");
        put("status.java", switch (lang) {
            case ZH_HANS -> "Java {0} · 未内置运行环境";
            case EN -> "Java {0} · no bundled runtime";
            default -> "Java {0} · 未內建執行環境";
        });
        put("status.copiedSimple", switch (lang) {
            case ZH_HANS -> "已复制";
            case EN -> "Copied";
            default -> "已複製";
        });
        put("update.notesEmpty", switch (lang) {
            case ZH_HANS -> "（无更新说明）";
            case EN -> "(No release notes)";
            default -> "（無更新說明）";
        });
        put("update.cancel", switch (lang) {
            case ZH_HANS -> "稍后";
            case EN -> "Later";
            default -> "稍後";
        });
        put("privacy.meta", switch (lang) {
            case ZH_HANS -> "隐私政策版本 2.0 · 2026 年 11 月 30 日";
            case EN -> "Privacy Policy version 2.0 · November 30, 2026";
            default -> "隱私政策版本 2.0 · 2026 年 11 月 30 日";
        });
        put("splash.loading", switch (lang) {
            case ZH_HANS -> "正在加载本地内容…";
            case EN -> "Loading local content…";
            default -> "正在載入本地內容…";
        });
        put("note.cleanup.tag", switch (lang) {
            case EN -> "Notice";
            default -> "公告";
        });
        put("note.review.tag", switch (lang) {
            case EN -> "Notice";
            default -> "公告";
        });
    }

    private void addTraditional() {
        put("nav.home", "首頁");
        put("nav.notes", "最新筆記");
        put("nav.games", "遊戲區");
        put("nav.community", "社群");
        put("nav.about", "關於");
        put("nav.privacy", "隱私政策");
        put("nav.label", "導覽");
        put("games.eyebrow", "GAMES");
        put("games.title", "遊戲區");
        put("games.lead", "一個已經開放，另外兩個還在整理中。");
        put("games.ready", "已開放");
        put("games.locked", "尚未解鎖");
        put("lang.label", "語言");
        put("win.min", "最小化");
        put("win.max", "最大化");
        put("win.restore", "還原");
        put("win.close", "關閉");
        put("action.read", "閱讀全文");
        put("action.openNote", "閱讀筆記");
        put("action.browser", "在瀏覽器打開");
        put("action.visit", "訪問網站");
        put("action.community", "打開社群");
        put("action.checkUpdate", "檢查更新");
        put("action.back", "返回筆記列表");
        put("action.openOriginal", "在瀏覽器查看原文");
        put("action.openPolicy", "打開網頁版隱私政策");
        put("status.ready", "就緒 · 本地內容已載入");
        put("status.local", "本地內容 · {0} 篇筆記");
        put("status.version", "v{0} · 隱私政策 v{1}");
        put("status.checking", "正在檢查 GitHub 更新…");
        put("status.latest", "已是最新版本 v{0}");
        put("status.update", "發現新版本 v{0}");
        put("status.failed", "更新檢查失敗（可稍後重試）");

        put("home.eyebrow", "CHAIMIE LAUNCHER");
        put("home.title", "遊戲裡的這些事，<br>值得被記錄下來。");
        put("home.lead", "聯機日常、沙盒與劇情遊戲，還有一些折騰軟體的小記錄。這裡只放我真正玩過、用過的東西。");
        put("home.stat.notes", "篇筆記");
        put("home.stat.langs", "種語言");
        put("home.stat.offline", "離線可用");
        put("home.latest", "最新筆記");
        put("home.latest.sub", "最近更新的兩篇公告，已隨啟動器打包。");
        put("home.community.title", "一起玩");
        put("home.community.lead", "想聯機、聊遊戲，或者只是潛水看看，都可以來。");
        put("home.local", "本地內容 · 無需網路");
        put("notes.eyebrow", "NOTES");
        put("notes.title", "最新筆記");
        put("notes.sub", "兩篇公告，已隨啟動器打包，可離線閱讀。");
        put("notes.empty", "找不到這篇筆記的本地內容。");
        put("notes.browser", "在瀏覽器閱讀");
        put("detail.eyebrow", "NOTE");
        put("detail.missing", "無法載入這篇筆記的本地內容。");
        put("community.eyebrow", "COMMUNITY");
        put("community.title", "找到我");
        put("community.lead", "想一起玩、想聊遊戲，或只是想潛水看看，都可以從下面進來。Discord 適合即時聊天，Steam 群組適合看動態和加好友；寫信也完全歡迎。");
        put("community.discord", "Discord 社群");
        put("community.steam", "Steam 群組");
        put("community.github", "GitHub");
        put("community.mail.title", "信箱");
        put("community.qq", "QQ 信箱");
        put("community.outlook", "Outlook 信箱");
        put("community.qqgroup", "QQ 群");
        put("about.eyebrow", "ABOUT");
        put("about.title", "只玩，不做。<br>但玩得很認真。");
        put("about.who.title", "關於我");
        put("about.who.p1", "學生一枚，課業之外的時間大多交給了遊戲。比起鑽研技術，我更享受「發現」的過程：找到一張好玩的地圖、一個離譜的模組，或是朋友隨手丟過來的一款小品。");
        put("about.who.p2", "語音裡我話不多，通常只在好笑的時候冒一句。如果你在群組裡看到我一直安靜，那不是不想理你，只是我在專心玩——或專心笑。");
        put("about.taste.title", "喜歡的遊戲");
        put("about.taste.lead", "大概三類：沙盒創造、點擊放置，還有劇情好看的遊戲。");
        put("about.taste.p2", "Minecraft 和 GMOD 是玩得最久的兩款——一個用來蓋東西，一個用來和朋友亂搞。");
        put("about.app.title", "關於這個啟動器");
        put("about.app.body", "這是一個 PCL 風格的桌面啟動器：網站的內容已經打包進安裝包，啟動後不需要網路也能閱讀筆記。介面使用 Java 17 + Swing，安裝包不內建 Java 執行環境。");
        put("about.app.java", "需要 Java 17 或更新版本。啟動器會自動偵測；找不到時會先顯示隱私政策，同意後自動從 GitHub 下載精簡執行環境並解壓使用。");
        put("about.app.offline", "兩篇筆記與隱私政策隨安裝包提供，離線可讀。");
        put("about.changelog.title", "更新說明");
        put("about.changelog.body", "• 全新 PCL 風格視窗：自繪標題列、側邊導覽與啟動畫面\n• 首頁、筆記、社群、關於與隱私政策，支援繁體中文／简体中文／English 並記住選擇\n• 筆記與隱私政策隨包提供，離線可讀\n• 安裝包不內建 Java；缺少時同意隱私政策後自動下載精簡執行環境\n• 啟動器自行查詢版本清單並下載更新，你只需決定更新或不更新\n• 取消下載 Java 時，自動清除已安裝的啟動器檔案\n• 新增自繪安裝與卸載介面，卸載會清理快捷方式與註冊表\n• 修正重複啟動與反覆彈窗");
        put("about.tech", "技術");
        put("about.version", "版本");
        put("about.source.title", "原始碼");
        put("about.source.web", "網頁原始碼（ZIP）");
        put("about.source.app", "軟體原始碼（ZIP）");
        put("about.source.hint", "兩個壓縮包都直接從 GitHub 下載，瀏覽器會開啟新分頁。");
        put("about.site", "網站");
        put("about.repo", "GitHub 倉庫");
        put("about.check", "檢查更新");
        put("about.local", "本地內容");
        put("privacy.eyebrow", "PRIVACY");
        put("privacy.title", "隱私政策");
        put("privacy.sub", "這份政策同時適用於網站與桌面啟動器。");
        put("privacy.missing", "無法載入隱私政策，請打開網頁版閱讀。");
        put("consent.title", "隱私政策");
        put("consent.sub", "柴米啟動器 v{0} · 隱私政策版本 {1}");
        put("consent.check", "我已閱讀並同意《隱私政策》");
        put("consent.agree", "同意並繼續");
        put("consent.exit", "退出");
        put("consent.open", "打開網頁版隱私政策");
        put("update.title", "發現更新");
        put("update.latestTitle", "檢查更新");
        put("update.errorTitle", "檢查更新失敗");
        put("update.latestBody", "目前是最新版本 v{0}。");
        put("update.body", "發現新版本 v{0}。\n\n{1}\n\n是否現在下載並安裝？");
        put("update.downloadTitle", "正在下載更新");
        put("update.downloadBody", "正在下載 v{0}，完成後會自動開啟安裝程式。");
        put("update.errorBody", "無法檢查更新：\n{0}");
        put("update.open", "打開下載頁面");

        put("note.cleanup.title", "內容清理完成：首頁只留一篇公告");
        put("note.cleanup.date", "2026 年 11 月 30 日");
        put("note.cleanup.read", "5 分鐘閱讀");
        put("note.cleanup.excerpt", "下架四篇舊文章，只保留代碼審查公告並改歸「公告」，同步首頁、i18n、sitemap 與 README，附完整變更報告 PDF。");
        put("note.review.title", "代碼審查：把 12 條問題逐條修掉");
        put("note.review.date", "2026 年 11 月 29 日");
        put("note.review.read", "6 分鐘閱讀");
        put("note.review.excerpt", "從無障礙、SEO 到多語言目錄，把一次程式碼審查提出的 12 條問題全部關掉，附上實際修改的程式碼片段。");
    }

    private void addSimplified() {
        put("nav.home", "首页");
        put("nav.notes", "最新笔记");
        put("nav.games", "游戏区");
        put("nav.community", "社区");
        put("nav.about", "关于");
        put("nav.privacy", "隐私政策");
        put("nav.label", "导航");
        put("games.eyebrow", "GAMES");
        put("games.title", "游戏区");
        put("games.lead", "一个已经开放，另外两个还在整理中。");
        put("games.ready", "已开放");
        put("games.locked", "尚未解锁");
        put("lang.label", "语言");
        put("win.min", "最小化");
        put("win.max", "最大化");
        put("win.restore", "还原");
        put("win.close", "关闭");
        put("action.read", "阅读全文");
        put("action.openNote", "阅读笔记");
        put("action.browser", "在浏览器打开");
        put("action.visit", "访问网站");
        put("action.community", "打开社区");
        put("action.checkUpdate", "检查更新");
        put("action.back", "返回笔记列表");
        put("action.openOriginal", "在浏览器查看原文");
        put("action.openPolicy", "打开网页版隐私政策");
        put("status.ready", "就绪 · 本地内容已加载");
        put("status.local", "本地内容 · {0} 篇笔记");
        put("status.version", "v{0} · 隐私政策 v{1}");
        put("status.checking", "正在检查 GitHub 更新…");
        put("status.latest", "已是最新版本 v{0}");
        put("status.update", "发现新版本 v{0}");
        put("status.failed", "更新检查失败（可稍后重试）");

        put("home.eyebrow", "CHAIMIE LAUNCHER");
        put("home.title", "游戏里的这些事，<br>值得被记录下来。");
        put("home.lead", "联机日常、沙盒与剧情游戏，还有一些折腾软件的小记录。这里只放我真正玩过、用过的东西。");
        put("home.stat.notes", "篇笔记");
        put("home.stat.langs", "种语言");
        put("home.stat.offline", "离线可用");
        put("home.latest", "最新笔记");
        put("home.latest.sub", "最近更新的两篇公告，已随启动器打包。");
        put("home.community.title", "一起玩");
        put("home.community.lead", "想联机、聊游戏，或者只是潜水看看，都可以来。");
        put("home.local", "本地内容 · 无需网络");
        put("notes.eyebrow", "NOTES");
        put("notes.title", "最新笔记");
        put("notes.sub", "两篇公告，已随启动器打包，可离线阅读。");
        put("notes.empty", "找不到这篇笔记的本地内容。");
        put("notes.browser", "在浏览器阅读");
        put("detail.eyebrow", "NOTE");
        put("detail.missing", "无法载入这篇笔记的本地内容。");
        put("community.eyebrow", "COMMUNITY");
        put("community.title", "找到我");
        put("community.lead", "想一起玩、想聊游戏，或只是想潜水看看，都可以从下面进来。Discord 适合即时聊天，Steam 群组适合看动态和加好友；写信也完全欢迎。");
        put("community.discord", "Discord 社区");
        put("community.steam", "Steam 群组");
        put("community.github", "GitHub");
        put("community.mail.title", "邮箱");
        put("community.qq", "QQ 邮箱");
        put("community.outlook", "Outlook 邮箱");
        put("community.qqgroup", "QQ 群");
        put("about.eyebrow", "ABOUT");
        put("about.title", "只玩，不做。<br>但玩得很认真。");
        put("about.who.title", "关于我");
        put("about.who.p1", "学生一枚，课业之外的时间大多交给了游戏。比起钻研技术，我更享受「发现」的过程：找到一张好玩的地图、一个离谱的模组，或是朋友随手丢过来的一款小品。");
        put("about.who.p2", "语音里我话不多，通常只在好笑的时候冒一句。如果你在群里看到我一直安静，那不是不想理你，只是我在专心玩——或专心笑。");
        put("about.taste.title", "喜欢的游戏");
        put("about.taste.lead", "大概三类：沙盒创造、点击放置，还有剧情好看的游戏。");
        put("about.taste.p2", "Minecraft 和 GMOD 是玩得最久的两款——一个用来盖东西，一个用来和朋友乱搞。");
        put("about.app.title", "关于这个启动器");
        put("about.app.body", "这是一个 PCL 风格的桌面启动器：网站的内容已经打包进安装包，启动后不需要网络也能阅读笔记。界面使用 Java 17 + Swing，安装包不内置 Java 运行环境。");
        put("about.app.java", "需要 Java 17 或更新版本。启动器会自动检测；找不到时会先显示隐私政策，同意后自动从 GitHub 下载精简运行环境并解压使用。");
        put("about.app.offline", "两篇笔记与隐私政策随安装包提供，离线可读。");
        put("about.changelog.title", "更新说明");
        put("about.changelog.body", "• 全新 PCL 风格窗口：自绘标题栏、侧边导航与启动画面\n• 首页、笔记、社区、关于与隐私政策，支持繁體中文／简体中文／English 并记住选择\n• 笔记与隐私政策随包提供，离线可读\n• 安装包不内置 Java；缺少时同意隐私政策后自动下载精简运行环境\n• 启动器自行查询版本清单并下载更新，你只需决定更新或不更新\n• 取消下载 Java 时，自动清除已安装的启动器文件\n• 新增自绘安装与卸载界面，卸载会清理快捷方式和注册表\n• 修复重复启动与反复弹窗");
        put("about.tech", "技术");
        put("about.version", "版本");
        put("about.source.title", "源代码");
        put("about.source.web", "网页源代码（ZIP）");
        put("about.source.app", "软件源代码（ZIP）");
        put("about.source.hint", "两个压缩包都直接从 GitHub 下载，浏览器会打开新标签页。");
        put("about.site", "网站");
        put("about.repo", "GitHub 仓库");
        put("about.check", "检查更新");
        put("about.local", "本地内容");
        put("privacy.eyebrow", "PRIVACY");
        put("privacy.title", "隐私政策");
        put("privacy.sub", "这份政策同时适用于网站与桌面启动器。");
        put("privacy.missing", "无法载入隐私政策，请打开网页版阅读。");
        put("consent.title", "隐私政策");
        put("consent.sub", "柴米启动器 v{0} · 隐私政策版本 {1}");
        put("consent.check", "我已阅读并同意《隐私政策》");
        put("consent.agree", "同意并继续");
        put("consent.exit", "退出");
        put("consent.open", "打开网页版隐私政策");
        put("update.title", "发现更新");
        put("update.latestTitle", "检查更新");
        put("update.errorTitle", "检查更新失败");
        put("update.latestBody", "当前是最新版本 v{0}。");
        put("update.body", "发现新版本 v{0}。\n\n{1}\n\n是否现在下载并安装？");
        put("update.downloadTitle", "正在下载更新");
        put("update.downloadBody", "正在下载 v{0}，完成后会自动打开安装程序。");
        put("update.errorBody", "无法检查更新：\n{0}");
        put("update.open", "打开下载页面");

        put("note.cleanup.title", "内容清理完成：首页只留一篇公告");
        put("note.cleanup.date", "2026 年 11 月 30 日");
        put("note.cleanup.read", "5 分钟阅读");
        put("note.cleanup.excerpt", "下架四篇旧文章，只保留代码审查公告并改归「公告」，同步首页、i18n、sitemap 与 README，附完整变更报告 PDF。");
        put("note.review.title", "代码审查：把 12 条问题逐条修掉");
        put("note.review.date", "2026 年 11 月 29 日");
        put("note.review.read", "6 分钟阅读");
        put("note.review.excerpt", "从可访问性、SEO 到多语言目录，把一次代码审查提出的 12 条问题全部关掉，附上实际修改的代码片段。");
    }

    private void addEnglish() {
        put("nav.home", "Home");
        put("nav.notes", "Notes");
        put("nav.games", "Games");
        put("nav.community", "Community");
        put("nav.about", "About");
        put("nav.privacy", "Privacy");
        put("nav.label", "Navigation");
        put("games.eyebrow", "GAMES");
        put("games.title", "Games");
        put("games.lead", "One is open; the other two are still being prepared.");
        put("games.ready", "Available");
        put("games.locked", "Locked");
        put("lang.label", "Language");
        put("win.min", "Minimize");
        put("win.max", "Maximize");
        put("win.restore", "Restore");
        put("win.close", "Close");
        put("action.read", "Read more");
        put("action.openNote", "Read notes");
        put("action.browser", "Open in browser");
        put("action.visit", "Visit website");
        put("action.community", "Open community");
        put("action.checkUpdate", "Check for updates");
        put("action.back", "Back to notes");
        put("action.openOriginal", "Open the original in browser");
        put("action.openPolicy", "Open the web privacy policy");
        put("status.ready", "Ready · local content loaded");
        put("status.local", "On-device · {0} notes");
        put("status.version", "v{0} · Privacy v{1}");
        put("status.checking", "Checking GitHub for updates…");
        put("status.latest", "You're on the latest version, v{0}");
        put("status.update", "New version available: v{0}");
        put("status.failed", "Update check failed (try again later)");

        put("home.eyebrow", "CHAIMIE LAUNCHER");
        put("home.title", "The little things in games<br>are worth writing down.");
        put("home.lead", "Online sessions, sandbox and story games, plus notes on tinkering with software. Only things I've actually played and used.");
        put("home.stat.notes", "notes");
        put("home.stat.langs", "languages");
        put("home.stat.offline", "offline");
        put("home.latest", "Latest notes");
        put("home.latest.sub", "The two newest notices, bundled with the launcher.");
        put("home.community.title", "Play together");
        put("home.community.lead", "Join for a session, talk games, or just lurk.");
        put("home.local", "On-device · no network needed");
        put("notes.eyebrow", "NOTES");
        put("notes.title", "Latest notes");
        put("notes.sub", "Two notices bundled with the launcher, readable offline.");
        put("notes.empty", "The local copy of this note could not be found.");
        put("notes.browser", "Read on the website");
        put("detail.eyebrow", "NOTE");
        put("detail.missing", "The local copy of this note could not be loaded.");
        put("community.eyebrow", "COMMUNITY");
        put("community.title", "Find me");
        put("community.lead", "Want to play, talk games, or just lurk? Any door below works. Discord is best for live chat, the Steam group for updates and friend requests; email is welcome too.");
        put("community.discord", "Discord server");
        put("community.steam", "Steam group");
        put("community.github", "GitHub");
        put("community.mail.title", "Email");
        put("community.qq", "QQ Mail");
        put("community.outlook", "Outlook Mail");
        put("community.qqgroup", "QQ group");
        put("about.eyebrow", "ABOUT");
        put("about.title", "I only play.<br>But I play seriously.");
        put("about.who.title", "About me");
        put("about.who.p1", "A student, and most of my free time goes to games. More than digging into mechanics, I enjoy discovering things: a fun map, an absurd mod, or a small game a friend drops in chat.");
        put("about.who.p2", "I'm quiet on voice chat — I usually only speak up when something is funny. So if I sit silently in a channel, it isn't that I'm ignoring you; I'm just focused, or laughing.");
        put("about.taste.title", "Games I like");
        put("about.taste.lead", "Roughly three kinds: sandbox building, idle clickers, and games with a good story.");
        put("about.taste.p2", "Minecraft and GMod are the two I've played longest — one for building things, one for messing around with friends.");
        put("about.app.title", "About this launcher");
        put("about.app.body", "A PCL-style desktop launcher: the site content ships inside the installer, so notes stay readable offline. Built with Java 17 and Swing. The installer does not bundle a Java runtime.");
        put("about.app.java", "Java 17 or newer is required. The launcher detects it automatically; if it is missing, the privacy policy is shown first, and after you agree it downloads a trimmed runtime from GitHub and uses it.");
        put("about.app.offline", "Both notes and the privacy policy are included and readable offline.");
        put("about.changelog.title", "What's new");
        put("about.changelog.body", "• New PCL-style window with a custom title bar, side navigation and splash screen\n• Home, notes, community, about and privacy policy in Traditional Chinese, Simplified Chinese and English, with your choice remembered\n• Notes and privacy policy ship with the app and stay readable offline\n• The installer does not bundle Java; after you accept the privacy policy, a trimmed runtime is downloaded automatically when needed\n• The launcher checks the version manifest and downloads updates itself; you only decide whether to update\n• Cancelling the Java download removes the installed launcher files automatically\n• New custom installer and uninstaller; uninstalling removes shortcuts and registry entries\n• Fixed duplicate launches and repeated pop-ups");
        put("about.tech", "Tech");
        put("about.version", "Version");
        put("about.source.title", "Source");
        put("about.source.web", "Website source (ZIP)");
        put("about.source.app", "App source (ZIP)");
        put("about.source.hint", "Both ZIPs download directly from GitHub in a new browser tab.");
        put("about.site", "Website");
        put("about.repo", "GitHub repository");
        put("about.check", "Check for updates");
        put("about.local", "On-device content");
        put("privacy.eyebrow", "PRIVACY");
        put("privacy.title", "Privacy Policy");
        put("privacy.sub", "This policy covers both the website and the desktop launcher.");
        put("privacy.missing", "The privacy policy could not be loaded; please read the web version.");
        put("consent.title", "Privacy Policy");
        put("consent.sub", "Chaimie Launcher v{0} · Privacy Policy version {1}");
        put("consent.check", "I have read and agree to the Privacy Policy");
        put("consent.agree", "Agree and continue");
        put("consent.exit", "Exit");
        put("consent.open", "Open the web privacy policy");
        put("update.title", "Update available");
        put("update.latestTitle", "Check for updates");
        put("update.errorTitle", "Update check failed");
        put("update.latestBody", "You're already on the latest version, v{0}.");
        put("update.body", "Version v{0} is available.\n\n{1}\n\nDownload and install it now?");
        put("update.downloadTitle", "Downloading update");
        put("update.downloadBody", "Downloading v{0}; the installer will open automatically when it finishes.");
        put("update.errorBody", "Could not check for updates:\n{0}");
        put("update.open", "Open download page");

        put("note.cleanup.title", "Content cleanup: one notice, one clear homepage");
        put("note.cleanup.date", "November 30, 2026");
        put("note.cleanup.read", "5 min read");
        put("note.cleanup.excerpt", "Four older posts removed, only the code review notice kept and moved to Notice. Homepage, i18n, sitemap and README updated, with the full PDF report.");
        put("note.review.title", "Code review: closing 12 issues, one by one");
        put("note.review.date", "November 29, 2026");
        put("note.review.read", "6 min read");
        put("note.review.excerpt", "Accessibility, SEO and multilingual structure, plus the code changes that closed all 12 review findings.");
    }

    private void put(String key, String value) {
        strings.put(key, value);
    }

    private static Lang loadLanguage() {
        Properties properties = new Properties();
        if (Files.isRegularFile(SETTINGS_FILE)) {
            try (InputStream in = Files.newInputStream(SETTINGS_FILE)) {
                properties.load(in);
                String code = properties.getProperty("language", "").trim();
                for (Lang candidate : Lang.values()) {
                    if (candidate.code().equalsIgnoreCase(code)) return candidate;
                }
            } catch (IOException ignored) {
            }
        }
        Locale locale = Locale.getDefault();
        String language = locale.getLanguage().toLowerCase(Locale.ROOT);
        if ("zh".equals(language)) {
            String country = locale.getCountry().toUpperCase(Locale.ROOT);
            if ("CN".equals(country) || "SG".equals(country)) return Lang.ZH_HANS;
            return Lang.ZH_HANT;
        }
        if ("en".equals(language)) return Lang.EN;
        return Lang.ZH_HANT;
    }

    private void saveLanguage() {
        Properties properties = new Properties();
        properties.setProperty("language", lang.code());
        try {
            Files.createDirectories(SETTINGS_FILE.getParent());
            try (OutputStream out = Files.newOutputStream(SETTINGS_FILE)) {
                properties.store(out, "Chaimie Launcher settings");
            }
        } catch (IOException ex) {
            System.err.println("Could not save language: " + ex.getMessage());
        }
    }
}
