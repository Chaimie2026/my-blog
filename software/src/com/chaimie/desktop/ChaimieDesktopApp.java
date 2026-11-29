package com.chaimie.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Chaimie's desktop client: home, latest notes, code downloads and updates. */
public class ChaimieDesktopApp extends JFrame {
    public static final String VERSION = "1.0.0";

    private static final String SITE = "https://chaimie2026.github.io/my-blog/";
    private static final String RAW = "https://raw.githubusercontent.com/Chaimie2026/my-blog/main/downloads/";
    private static final String WEB_SOURCE_ZIP = RAW + "chaimie-web-source-1.0.0.zip";
    private static final String APP_SOURCE_ZIP = RAW + "chaimie-desktop-source-1.0.0.zip";
    private static final String APP_ZIP = RAW + "ChaimieDesktop-1.0.0.zip";
    private static final String GITHUB = "https://github.com/Chaimie2026/my-blog";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);
    private final Map<String, Ui.NavButton> navButtons = new LinkedHashMap<>();
    private JLabel status;

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Chaimie Desktop " + VERSION);
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            ChaimieDesktopApp app = new ChaimieDesktopApp();
            if (!Privacy.ensureAccepted(app)) {
                app.dispose();
                System.exit(0);
                return;
            }
            app.setVisible(true);
            app.checkForUpdates(true);
        });
    }

    public ChaimieDesktopApp() {
        super("柴米 Chaimie · 桌面版");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(940, 680));
        setSize(1140, 800);
        setLocationRelativeTo(null);
        setIconImage(createBrandIcon(64));
        getContentPane().setBackground(Ui.BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        pages.setBackground(Ui.BG);
        pages.add(buildHomePage(), "home");
        pages.add(buildNotesPage(), "notes");
        pages.add(buildDownloadsPage(), "downloads");
        pages.add(buildPrivacyPage(), "privacy");
        add(pages, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
        showPage("home");
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(20, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Ui.LINE);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        header.setBackground(Ui.BG_ELEV);
        header.setBorder(new EmptyBorder(11, 26, 11, 26));

        JPanel brand = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JLabel mark = new JLabel(new ImageIcon(createBrandIcon(34)));
        JPanel brandText = Ui.column();
        brandText.add(Ui.label("柴米", Ui.SANS_BOLD, Ui.TEXT));
        brandText.add(Ui.label("CHAIMIE", Ui.SANS_SMALL, Ui.MUTED));
        brand.add(mark);
        brand.add(brandText);

        JPanel nav = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 2, 0));
        addNav(nav, "home", "首页");
        addNav(nav, "notes", "最新笔记");
        addNav(nav, "downloads", "代码下载");
        addNav(nav, "privacy", "隐私政策");

        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton check = Ui.ghostButton("检查更新", () -> checkForUpdates(false));
        check.setFont(Ui.SANS_SMALL);
        right.add(check);
        right.add(Ui.label("v" + VERSION, Ui.SANS_SMALL, Ui.MUTED));

        header.add(brand, BorderLayout.WEST);
        header.add(nav, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void addNav(JPanel nav, String key, String text) {
        Ui.NavButton button = Ui.navButton(text, () -> showPage(key));
        navButtons.put(key, button);
        nav.add(button);
    }

    private void showPage(String key) {
        cardLayout.show(pages, key);
        navButtons.forEach((name, button) -> button.setActive(name.equals(key)));
    }

    private JScrollPane buildHomePage() {
        JPanel content = Ui.column();
        content.setBorder(new EmptyBorder(40, 48, 46, 48));

        content.add(buildHero());
        content.add(Box.createVerticalStrut(32));
        content.add(sectionHead("最新笔记", "最近更新的两篇，更多内容在网站。"));
        content.add(Box.createVerticalStrut(14));

        JPanel notes = new JPanel(new GridLayout(1, 2, 18, 0));
        notes.setOpaque(false);
        notes.setAlignmentX(Component.LEFT_ALIGNMENT);
        notes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        notes.add(noteCard(
                "内容清理完成：首页只留一篇公告",
                "2026 年 11 月 30 日",
                "公告",
                "下架四篇旧文章，只保留代码审查公告并改归「公告」，同步首页、i18n、sitemap 与 README。",
                SITE + "posts/content-cleanup.html"));
        notes.add(noteCard(
                "代码审查：把 12 条问题逐条修掉",
                "2026 年 11 月 29 日",
                "公告",
                "从样式、导航到多语言与 SEO，把站点里积累的 12 条问题逐项修掉。",
                SITE + "posts/code-review.html"));
        content.add(notes);

        content.add(Box.createVerticalStrut(24));
        content.add(buildDownloadEntry());
        content.add(Box.createVerticalStrut(24));
        content.add(buildCommunityStrip());

        JPanel wrapper = Ui.transparent(new BorderLayout());
        wrapper.add(content, BorderLayout.NORTH);
        return Ui.scroll(wrapper);
    }

    private JPanel buildHero() {
        Ui.Card hero = Ui.card(new BorderLayout(28, 0));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        JPanel text = Ui.column();
        text.add(Ui.label("WELCOME BACK", Ui.SANS_SMALL, Ui.ACCENT));
        text.add(Box.createVerticalStrut(8));
        JLabel title = Ui.label("<html>游戏里的这些事，<br>值得被记录下来。</html>", Ui.SERIF, Ui.TEXT);
        text.add(title);
        text.add(Box.createVerticalStrut(12));
        text.add(textBlock("联机日常、沙盒与剧情游戏，还有一些折腾软件的小记录。"
                + "这里只放我真正玩过、用过的东西。", Ui.SANS, Ui.MUTED, 2, 620));

        JPanel stats = new JPanel(new GridLayout(3, 1, 0, 10));
        stats.setOpaque(false);
        stats.add(statCard("2", "篇笔记"));
        stats.add(statCard("1", "个桌面软件"));
        stats.add(statCard("3", "种网站语言"));
        stats.setPreferredSize(new Dimension(150, 0));

        hero.add(text, BorderLayout.CENTER);
        hero.add(stats, BorderLayout.EAST);
        return hero;
    }

    private JPanel statCard(String value, String label) {
        Ui.Card card = new Ui.Card(new BorderLayout());
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        card.add(Ui.label(value, new Font(Ui.SANS_BOLD.getName(), Font.BOLD, 24), Ui.ACCENT),
                BorderLayout.NORTH);
        card.add(Ui.label(label, Ui.SANS_SMALL, Ui.MUTED), BorderLayout.SOUTH);
        return card;
    }

    private JPanel sectionHead(String title, String subtitle) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel left = Ui.column();
        left.add(Ui.label(title, Ui.SERIF_SMALL, Ui.TEXT));
        left.add(Ui.label(subtitle, Ui.SANS_SMALL, Ui.MUTED));
        row.add(left, BorderLayout.WEST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        return row;
    }

    private JPanel noteCard(String title, String date, String tag, String excerpt, String url) {
        Ui.Card card = Ui.card(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel meta = Ui.row(8);
        meta.add(Ui.label(date, Ui.SANS_SMALL, Ui.MUTED));
        meta.add(Ui.label("·", Ui.SANS_SMALL, Ui.MUTED));
        meta.add(tagLabel(tag));
        card.add(meta);
        card.add(Box.createVerticalStrut(10));
        card.add(textBlock(title, Ui.SERIF_SMALL, Ui.TEXT, 2, 360));
        card.add(Box.createVerticalStrut(8));
        card.add(textBlock(excerpt, Ui.SANS, Ui.TEXT_SOFT, 3, 360));
        card.add(Box.createVerticalGlue());
        JButton read = Ui.ghostButton("在浏览器阅读", () -> Ui.openUri(url));
        read.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(read);
        return card;
    }

    private JPanel buildDownloadEntry() {
        Ui.Card card = Ui.card(new BorderLayout(24, 0));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JPanel text = Ui.column();
        text.add(Ui.label("SOURCE", Ui.SANS_SMALL, Ui.ACCENT));
        text.add(Box.createVerticalStrut(4));
        text.add(Ui.label("代码下载", Ui.SERIF_SMALL, Ui.TEXT));
        text.add(Box.createVerticalStrut(6));
        text.add(textBlock("网页源代码（HTML / CSS / JavaScript）和软件源代码（Java 17 / Swing），"
                + "都可以打包下载。", Ui.SANS_SMALL, Ui.MUTED, 2, 650));

        JButton open = Ui.primaryButton("打开代码下载", () -> showPage("downloads"));
        card.add(text, BorderLayout.CENTER);
        card.add(open, BorderLayout.EAST);
        return card;
    }

    private JPanel buildCommunityStrip() {
        Ui.Card card = Ui.card(new BorderLayout(18, 0));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel text = Ui.column();
        text.add(Ui.label("一起玩", Ui.SERIF_SMALL, Ui.TEXT));
        text.add(Ui.label("想联机、聊游戏，或者只是潜水看看，都可以来。",
                Ui.SANS_SMALL, Ui.MUTED));

        JPanel actions = Ui.row(8);
        actions.add(Ui.ghostButton("Discord", () -> Ui.openUri("https://discord.gg/gscmWhFmUf")));
        actions.add(Ui.ghostButton("Steam 群组", () -> Ui.openUri("https://steamcommunity.com/groups/Chaimie2026")));
        actions.add(Ui.ghostButton("GitHub", () -> Ui.openUri(GITHUB)));
        card.add(text, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JScrollPane buildNotesPage() {
        JPanel content = Ui.column();
        content.setBorder(new EmptyBorder(40, 48, 46, 48));
        content.add(pageTitle("最新笔记", "最近更新的两篇。完整内容与历史文章在网站。"));
        content.add(Box.createVerticalStrut(22));

        JPanel notes = new JPanel(new GridLayout(1, 2, 18, 0));
        notes.setOpaque(false);
        notes.setAlignmentX(Component.LEFT_ALIGNMENT);
        notes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        notes.add(noteCard("内容清理完成：首页只留一篇公告", "2026 年 11 月 30 日", "公告",
                "下架四篇旧文章，只保留代码审查公告并改归「公告」，同步首页、i18n、sitemap 与 README。",
                SITE + "posts/content-cleanup.html"));
        notes.add(noteCard("代码审查：把 12 条问题逐条修掉", "2026 年 11 月 29 日", "公告",
                "从样式、导航到多语言与 SEO，把站点里积累的 12 条问题逐项修掉。",
                SITE + "posts/code-review.html"));
        content.add(notes);
        content.add(Box.createVerticalStrut(24));
        content.add(Ui.ghostButton("打开网站查看全部笔记", () -> Ui.openUri(SITE + "#posts")));

        JPanel wrapper = Ui.transparent(new BorderLayout());
        wrapper.add(content, BorderLayout.NORTH);
        return Ui.scroll(wrapper);
    }

    private JScrollPane buildDownloadsPage() {
        JPanel content = Ui.column();
        content.setBorder(new EmptyBorder(40, 48, 46, 48));
        content.add(pageTitle("代码下载", "下载桌面软件、网页源代码或软件源代码。下载前需要先同意隐私政策。"));
        content.add(Box.createVerticalStrut(22));

        JPanel grid = new JPanel(new GridLayout(1, 3, 16, 0));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        grid.add(downloadCard("桌面软件安装包", "Java 17+ · Windows / macOS / Linux",
                "包含 ChaimieDesktop.jar、启动脚本与说明。首次启动会显示隐私政策。",
                "下载安装包", APP_ZIP, "ChaimieDesktop-1.0.0.zip", true));
        grid.add(downloadCard("网页源代码", "HTML / CSS / JavaScript",
                "当前网站的完整静态源码：页面、样式、脚本与资源。",
                "下载压缩包", WEB_SOURCE_ZIP, "chaimie-web-source-1.0.0.zip", false));
        grid.add(downloadCard("软件源代码", "Java 17（Swing）",
                "桌面端源码、构建脚本与说明，可自行编译。",
                "下载压缩包", APP_SOURCE_ZIP, "chaimie-desktop-source-1.0.0.zip", false));
        content.add(grid);
        content.add(Box.createVerticalStrut(22));

        Ui.Card privacy = Ui.card(new BorderLayout(0, 10));
        privacy.setAlignmentX(Component.LEFT_ALIGNMENT);
        privacy.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        privacy.add(Ui.label("下载前请阅读隐私政策", Ui.SANS_BOLD, Ui.TEXT), BorderLayout.NORTH);
        privacy.add(textBlock("本软件不会收集、上传或出售你的个人数据；只在检查更新时访问 GitHub。"
                + "下载和安装即表示你已阅读并同意《隐私政策》。", Ui.SANS_SMALL, Ui.MUTED, 2, 850),
                BorderLayout.CENTER);
        privacy.add(Ui.ghostButton("打开隐私政策", () -> showPage("privacy")), BorderLayout.SOUTH);
        content.add(privacy);

        content.add(Box.createVerticalStrut(18));
        Ui.Card updateCard = Ui.card(new BorderLayout(18, 0));
        updateCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        JPanel updateText = Ui.column();
        updateText.add(Ui.label("自动更新", Ui.SERIF_SMALL, Ui.TEXT));
        updateText.add(Ui.label("启动时检查 GitHub 上的新版本；发现更新后可下载新的 jar。",
                Ui.SANS_SMALL, Ui.MUTED));
        updateCard.add(updateText, BorderLayout.CENTER);
        updateCard.add(Ui.ghostButton("立即检查更新", () -> checkForUpdates(false)), BorderLayout.EAST);
        content.add(updateCard);

        JPanel wrapper = Ui.transparent(new BorderLayout());
        wrapper.add(content, BorderLayout.NORTH);
        return Ui.scroll(wrapper);
    }

    private JPanel downloadCard(String title, String language, String description,
                                String buttonText, String url, String fileName, boolean primary) {
        Ui.Card card = Ui.card(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(tagLabel(language));
        card.add(Box.createVerticalStrut(10));
        card.add(textBlock(title, Ui.SERIF_SMALL, Ui.TEXT, 2, 280));
        card.add(Box.createVerticalStrut(8));
        card.add(textBlock(description, Ui.SANS_SMALL, Ui.MUTED, 4, 280));
        card.add(Box.createVerticalGlue());
        JButton download = primary
                ? Ui.primaryButton(buttonText, () -> requestDownload(url, fileName))
                : Ui.ghostButton(buttonText, () -> requestDownload(url, fileName));
        download.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(download);
        return card;
    }

    private JScrollPane buildPrivacyPage() {
        JPanel content = Ui.column();
        content.setBorder(new EmptyBorder(40, 48, 46, 48));
        content.add(pageTitle("隐私政策", "这份政策同时适用于网站与桌面软件。"));
        content.add(Box.createVerticalStrut(18));

        JEditorPane policy = new JEditorPane();
        policy.setContentType("text/html");
        policy.setEditable(false);
        policy.setBackground(Ui.BG_ELEV);
        policy.setBorder(new EmptyBorder(22, 24, 22, 24));
        policy.setText(Privacy.policyHtml());
        policy.setCaretPosition(0);

        Ui.Card card = new Ui.Card(new BorderLayout());
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 560));
        card.add(Ui.scroll(policy), BorderLayout.CENTER);
        content.add(card);
        content.add(Box.createVerticalStrut(16));
        JPanel actions = Ui.row(10);
        actions.add(Ui.ghostButton("打开网页版隐私政策", () -> Ui.openUri(Privacy.POLICY_URL)));
        actions.add(Ui.ghostButton("返回首页", () -> showPage("home")));
        content.add(actions);

        JPanel wrapper = Ui.transparent(new BorderLayout());
        wrapper.add(content, BorderLayout.NORTH);
        return Ui.scroll(wrapper);
    }

    private JPanel pageTitle(String title, String subtitle) {
        JPanel box = Ui.column();
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(Ui.label("CHAIMIE DESKTOP", Ui.SANS_SMALL, Ui.ACCENT));
        box.add(Box.createVerticalStrut(4));
        box.add(Ui.label(title, Ui.SERIF, Ui.TEXT));
        box.add(Box.createVerticalStrut(6));
        box.add(textBlock(subtitle, Ui.SANS, Ui.MUTED, 2, 820));
        return box;
    }

    private JLabel tagLabel(String text) {
        JLabel tag = Ui.label(text, Ui.SANS_SMALL, Ui.ACCENT);
        tag.setOpaque(true);
        tag.setBackground(Ui.ACCENT_SOFT);
        tag.setBorder(new EmptyBorder(3, 10, 3, 10));
        return tag;
    }

    private JTextArea textBlock(String text, Font font, Color color, int rows, int width) {
        JTextArea area = new JTextArea(text);
        area.setFont(font);
        area.setForeground(color);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        area.setRows(rows);
        area.setColumns(0);
        area.setMaximumSize(new Dimension(width, area.getPreferredSize().height));
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Ui.BG_ELEV);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.LINE),
                new EmptyBorder(8, 26, 8, 26)));
        status = Ui.label("v" + VERSION + " · 隐私政策 v" + Privacy.VERSION
                + " · 本地数据只保存在你的电脑", Ui.SANS_SMALL, Ui.MUTED);
        bar.add(status, BorderLayout.WEST);

        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.add(linkLabel("GitHub", GITHUB));
        right.add(linkLabel("网站", SITE));
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JLabel linkLabel(String text, String url) {
        JLabel link = Ui.label(text, Ui.SANS_SMALL, Ui.ACCENT);
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                Ui.openUri(url);
            }
        });
        return link;
    }

    private void requestDownload(String url, String fileName) {
        if (!Privacy.confirmDownload(this, fileName)) return;
        JDialog dialog = new JDialog(this, "正在下载", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Ui.BG_ELEV);
        panel.setBorder(new EmptyBorder(22, 24, 20, 24));
        panel.add(Ui.label("正在下载：" + fileName, Ui.SANS_BOLD, Ui.TEXT), BorderLayout.NORTH);
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setForeground(Ui.ACCENT);
        bar.setBackground(Ui.BG_SUBTLE);
        panel.add(bar, BorderLayout.CENTER);
        dialog.setContentPane(panel);
        dialog.setSize(460, 130);
        dialog.setLocationRelativeTo(this);

        new SwingWorker<Path, Integer>() {
            @Override
            protected Path doInBackground() throws Exception {
                return DownloadService.download(url, fileName,
                        (percent, downloaded, total) -> publish(percent));
            }

            @Override
            protected void process(List<Integer> chunks) {
                int percent = chunks.get(chunks.size() - 1);
                if (percent < 0) {
                    bar.setIndeterminate(true);
                } else {
                    bar.setValue(percent);
                }
            }

            @Override
            protected void done() {
                dialog.dispose();
                try {
                    Path file = get();
                    status.setText("下载完成：" + file.getFileName());
                    Object[] options = {"打开文件夹", "关闭"};
                    int choice = JOptionPane.showOptionDialog(ChaimieDesktopApp.this,
                            "已保存到：\n" + file, "下载完成",
                            JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                            null, options, options[0]);
                    if (choice == 0) DownloadService.openFolder(file);
                } catch (Exception ex) {
                    status.setText("下载失败");
                    JOptionPane.showMessageDialog(ChaimieDesktopApp.this,
                            "下载失败：\n" + rootMessage(ex), "下载失败",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
        dialog.setVisible(true);
    }

    private void checkForUpdates(boolean silent) {
        status.setText("正在检查 GitHub 更新...");
        new SwingWorker<Updater.UpdateInfo, Void>() {
            @Override
            protected Updater.UpdateInfo doInBackground() throws Exception {
                return Updater.checkForUpdate();
            }

            @Override
            protected void done() {
                try {
                    Updater.UpdateInfo info = get();
                    if (info == null) {
                        status.setText("已是最新版本 v" + VERSION);
                        if (!silent) {
                            JOptionPane.showMessageDialog(ChaimieDesktopApp.this,
                                    "当前已是最新版本 v" + VERSION + "。",
                                    "检查更新", JOptionPane.INFORMATION_MESSAGE);
                        }
                        return;
                    }
                    status.setText("发现新版本 v" + info.version());
                    String notes = info.notes().isEmpty() ? "（无更新说明）" : info.notes();
                    int choice = JOptionPane.showConfirmDialog(ChaimieDesktopApp.this,
                            "发现新版本 v" + info.version() + "\n\n" + notes
                                    + "\n\n是否从 GitHub 下载更新？",
                            "发现更新", JOptionPane.YES_NO_OPTION,
                            JOptionPane.INFORMATION_MESSAGE);
                    if (choice == JOptionPane.YES_OPTION) downloadUpdate(info);
                } catch (Exception ex) {
                    status.setText("更新检查失败（可稍后重试）");
                    if (!silent) {
                        JOptionPane.showMessageDialog(ChaimieDesktopApp.this,
                                "无法检查更新：\n" + rootMessage(ex), "检查更新",
                                JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        }.execute();
    }

    private void downloadUpdate(Updater.UpdateInfo info) {
        JDialog dialog = new JDialog(this, "正在下载更新", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Ui.BG_ELEV);
        panel.setBorder(new EmptyBorder(22, 24, 20, 24));
        panel.add(Ui.label("正在从 GitHub 下载 v" + info.version() + "...",
                Ui.SANS_BOLD, Ui.TEXT), BorderLayout.NORTH);
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setForeground(Ui.ACCENT);
        bar.setBackground(Ui.BG_SUBTLE);
        panel.add(bar, BorderLayout.CENTER);
        dialog.setContentPane(panel);
        dialog.setSize(480, 130);
        dialog.setLocationRelativeTo(this);

        new SwingWorker<Path, Integer>() {
            @Override
            protected Path doInBackground() throws Exception {
                return Updater.download(info, (percent, downloaded, total) -> publish(percent));
            }

            @Override
            protected void process(List<Integer> chunks) {
                int percent = chunks.get(chunks.size() - 1);
                if (percent < 0) bar.setIndeterminate(true);
                else bar.setValue(percent);
            }

            @Override
            protected void done() {
                dialog.dispose();
                try {
                    Path file = get();
                    status.setText("更新已下载：v" + info.version());
                    Object[] options = {"立即运行新版本", "打开文件夹", "稍后"};
                    int choice = JOptionPane.showOptionDialog(ChaimieDesktopApp.this,
                            "更新已下载到：\n" + file + "\n\n当前版本 v" + VERSION
                                    + "，新版本 v" + info.version() + "。",
                            "更新已下载", JOptionPane.DEFAULT_OPTION,
                            JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
                    if (choice == 0) runJar(file);
                    else if (choice == 1) DownloadService.openFolder(file);
                } catch (Exception ex) {
                    status.setText("更新下载失败");
                    JOptionPane.showMessageDialog(ChaimieDesktopApp.this,
                            "下载更新失败：\n" + rootMessage(ex), "更新失败",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
        dialog.setVisible(true);
    }

    private void runJar(Path jar) {
        try {
            String executable = System.getProperty("os.name").toLowerCase().contains("win")
                    ? "java.exe" : "java";
            Path java = Path.of(System.getProperty("java.home"), "bin", executable);
            new ProcessBuilder(java.toString(), "-jar", jar.toString()).inheritIO().start();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "无法启动新版本：\n" + rootMessage(ex), "启动失败",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) current = current.getCause();
        return current.getMessage() == null ? current.toString() : current.getMessage();
    }

    private BufferedImage createBrandIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Ui.ACCENT);
        g2.fillRoundRect(1, 1, size - 2, size - 2, size / 3, size / 3);
        g2.setColor(Ui.BG);
        g2.setFont(new Font("Serif", Font.BOLD, (int) (size * 0.58)));
        FontMetrics metrics = g2.getFontMetrics();
        String text = "C";
        int x = (size - metrics.stringWidth(text)) / 2;
        int y = (size - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString(text, x, y);
        g2.dispose();
        return image;
    }
}
