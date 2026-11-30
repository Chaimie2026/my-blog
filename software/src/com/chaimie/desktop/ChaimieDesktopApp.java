package com.chaimie.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Chaimie Launcher: a PCL-style desktop window that bundles the website's notes,
 * community links and privacy policy so they can be read offline.
 */
public class ChaimieDesktopApp extends JFrame {
    public static final String VERSION = Version.value();

    private static final String SITE = "https://chaimie2026.github.io/my-blog/";
    private static final String RAW = "https://raw.githubusercontent.com/Chaimie2026/chaimie-downloads/main/";
    private static final String WEB_SOURCE_ZIP = RAW + "chaimie-web-source-" + VERSION + ".zip";
    private static final String APP_SOURCE_ZIP = RAW + "chaimie-desktop-source-" + VERSION + ".zip";
    private static final String INSTALLER = RAW + "ChaimieDesktop-Setup-" + VERSION + ".exe";
    private static final String GITHUB = "https://github.com/Chaimie2026/my-blog";

    private static final String DISCORD = "https://discord.gg/gscmWhFmUf";
    private static final String STEAM = "https://steamcommunity.com/groups/Chaimie2026";

    private final I18n i18n = I18n.get();
    private final CardLayout cardLayout = new CardLayout();
    private final Map<String, Ui.NavButton> navButtons = new LinkedHashMap<>();

    private JPanel pagesPanel;
    private JPanel detailHost;
    private JLabel status;
    private Ui.WindowButton maximizeButton;
    private String currentPage = "home";
    private String currentNote;
    private boolean maximizedWindow;
    private Rectangle restoreBounds;

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Chaimie Launcher " + VERSION);
            return;
        }
        if (!SingleInstance.acquire()) {
            System.out.println("Chaimie Launcher is already running.");
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            Splash splash = new Splash();
            splash.setVisible(true);
            ChaimieDesktopApp app = new ChaimieDesktopApp();
            Timer timer = new Timer(900, event -> {
                splash.dispose();
                if (!Privacy.ensureAccepted(app)) {
                    app.dispose();
                    System.exit(0);
                    return;
                }
                app.setVisible(true);
                app.checkForUpdates(true);
            });
            timer.setRepeats(false);
            timer.start();
        });
    }

    public ChaimieDesktopApp() {
        super();
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setSize(1180, 800);
        setLocationRelativeTo(null);
        setIconImage(Ui.brandIcon(64));
        rebuildUi();
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent event) {
                updateWindowShape();
            }
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent event) {
                updateWindowShape();
            }
        });
    }

    private void rebuildUi() {
        String page = currentPage;
        String note = currentNote;

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BG);
        root.setBorder(new EmptyBorder(1, 1, 1, 1));

        root.add(buildTitleBar(), BorderLayout.NORTH);

        JPanel shell = new JPanel(new BorderLayout());
        shell.setOpaque(false);
        shell.add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);

        pagesPanel = new JPanel(cardLayout);
        pagesPanel.setOpaque(false);
        pagesPanel.setBorder(new EmptyBorder(22, 28, 4, 28));
        pagesPanel.add(buildHomePage(), "home");
        pagesPanel.add(buildNotesPage(), "notes");
        detailHost = new JPanel(new BorderLayout());
        detailHost.setOpaque(false);
        pagesPanel.add(detailHost, "detail");
        pagesPanel.add(buildGamesPage(), "games");
        pagesPanel.add(buildCommunityPage(), "community");
        pagesPanel.add(buildAboutPage(), "about");
        pagesPanel.add(buildPrivacyPage(), "privacy");
        main.add(pagesPanel, BorderLayout.CENTER);
        main.add(buildStatusBar(), BorderLayout.SOUTH);

        shell.add(main, BorderLayout.CENTER);
        root.add(shell, BorderLayout.CENTER);

        setContentPane(root);
        setTitle(i18n.t("app.windowTitle"));
        setStatus(i18n.t("status.ready"));
        revalidate();
        repaint();

        if ("detail".equals(page) && note != null) {
            openNote(note);
        } else {
            showPage(page);
        }
    }

    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Ui.BG);
        bar.setPreferredSize(new Dimension(0, 46));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.LINE),
                new EmptyBorder(0, 18, 0, 8)));

        JPanel brand = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 8));
        brand.add(Ui.brandLabel(24));
        brand.add(Ui.label(i18n.t("app.name"), Ui.SANS_BOLD, Ui.TEXT));
        brand.add(Ui.label("· CHAIMIE", Ui.SANS_SMALL, Ui.MUTED));

        JPanel controls = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 2, 8));
        controls.add(Ui.windowButton(Ui.WindowButton.Kind.MIN, i18n.t("win.min"),
                () -> setState(Frame.ICONIFIED)));
        maximizeButton = Ui.windowButton(Ui.WindowButton.Kind.MAX,
                maximizedWindow ? i18n.t("win.restore") : i18n.t("win.max"),
                this::toggleMaximize);
        controls.add(maximizeButton);
        controls.add(Ui.windowButton(Ui.WindowButton.Kind.CLOSE, i18n.t("win.close"), () -> {
            dispose();
            System.exit(0);
        }));

        bar.add(brand, BorderLayout.WEST);
        bar.add(controls, BorderLayout.EAST);
        enableWindowDrag(bar);
        return bar;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Ui.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(224, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Ui.LINE));

        JPanel head = Ui.column();
        head.setBorder(new EmptyBorder(24, 20, 16, 20));
        JPanel identity = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 11, 0));
        identity.setAlignmentX(Component.LEFT_ALIGNMENT);
        identity.add(Ui.brandLabel(42));
        JPanel names = Ui.column();
        names.add(Ui.label(i18n.t("app.name"),
                new Font(Ui.SANS_BOLD.getName(), Font.BOLD, 17), Ui.TEXT));
        names.add(Box.createVerticalStrut(3));
        names.add(Ui.label(i18n.t("app.sub"), Ui.SANS_SMALL, Ui.MUTED));
        identity.add(names);
        head.add(identity);
        head.add(Box.createVerticalStrut(20));
        JLabel navLabel = Ui.label(i18n.t("nav.label"), Ui.SANS_SMALL, Ui.MUTED);
        navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.add(navLabel);

        JPanel nav = Ui.column();
        nav.setBorder(new EmptyBorder(8, 10, 8, 10));
        addNav(nav, "home", i18n.t("nav.home"));
        addNav(nav, "notes", i18n.t("nav.notes"));
        addNav(nav, "games", i18n.t("nav.games"));
        addNav(nav, "community", i18n.t("nav.community"));
        addNav(nav, "about", i18n.t("nav.about"));
        addNav(nav, "privacy", i18n.t("nav.privacy"));

        JPanel bottom = Ui.column();
        bottom.setBorder(new EmptyBorder(14, 20, 20, 20));
        bottom.add(divider());
        bottom.add(Box.createVerticalStrut(14));

        JLabel langLabel = Ui.label(i18n.t("lang.label"), Ui.SANS_SMALL, Ui.MUTED);
        langLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(langLabel);
        bottom.add(Box.createVerticalStrut(7));

        JPanel languages = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 5, 0));
        languages.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (I18n.Lang candidate : I18n.Lang.values()) {
            languages.add(Ui.segButton(candidate.shortLabel(), candidate == i18n.lang(),
                    () -> switchLanguage(candidate)));
        }
        bottom.add(languages);
        bottom.add(Box.createVerticalStrut(14));

        JLabel version = Ui.label("v" + VERSION, Ui.SANS_SMALL, Ui.MUTED);
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(version);
        bottom.add(Box.createVerticalStrut(6));
        JLabel check = actionLabel(i18n.t("action.checkUpdate"), () -> checkForUpdates(false));
        check.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(check);
        JLabel github = actionLabel("GitHub ↗", () -> Ui.openUri(GITHUB));
        github.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(github);

        sidebar.add(head, BorderLayout.NORTH);
        sidebar.add(nav, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNav(JPanel nav, String key, String text) {
        Ui.NavButton button = Ui.navButton(text, () -> showPage(key));
        navButtons.put(key, button);
        nav.add(button);
        nav.add(Box.createVerticalStrut(3));
    }

    private void showPage(String key) {
        if (pagesPanel == null) return;
        currentPage = key;
        cardLayout.show(pagesPanel, key);
        String active = "detail".equals(key) ? "notes" : key;
        navButtons.forEach((name, button) -> button.setActive(name.equals(active)));
    }

    private void openNote(String slug) {
        I18n.Note note = i18n.notes().stream()
                .filter(candidate -> candidate.slug().equals(slug))
                .findFirst().orElse(null);
        if (note == null) return;
        currentNote = slug;
        detailHost.removeAll();
        detailHost.add(buildDetailPage(note), BorderLayout.CENTER);
        detailHost.revalidate();
        detailHost.repaint();
        showPage("detail");
    }

    private void switchLanguage(I18n.Lang lang) {
        if (lang == i18n.lang()) return;
        i18n.setLang(lang);
        rebuildUi();
    }

    private JScrollPane buildHomePage() {
        JPanel content = pageContent();
        content.add(buildHero());
        content.add(Box.createVerticalStrut(28));
        content.add(sectionHead(i18n.t("home.latest"), i18n.t("home.latest.sub")));
        content.add(Box.createVerticalStrut(14));

        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 252));
        for (I18n.Note note : i18n.notes()) {
            grid.add(buildNoteCard(note, 340));
        }
        content.add(grid);
        content.add(Box.createVerticalStrut(24));
        content.add(buildCommunityStrip());
        return scrollPage(content);
    }

    private JPanel buildHero() {
        Ui.HeroCard hero = new Ui.HeroCard(new BorderLayout(26, 0));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));
        hero.setBorder(new EmptyBorder(32, 34, 32, 30));

        JPanel text = Ui.column();
        text.add(Ui.label(i18n.t("home.eyebrow"), Ui.SANS_SMALL, Ui.ACCENT));
        text.add(Box.createVerticalStrut(10));
        JLabel title = Ui.label("<html>" + i18n.t("home.title") + "</html>", Ui.HEADING, Ui.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(title);
        text.add(Box.createVerticalStrut(12));
        text.add(Ui.textBlock(i18n.t("home.lead"), Ui.SANS, Ui.MUTED, 2, 500));
        text.add(Box.createVerticalStrut(20));

        JPanel actions = Ui.row(10);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(Ui.primaryButton(i18n.t("action.openNote"), () -> showPage("notes")));
        actions.add(Ui.ghostButton(i18n.t("action.visit"), () -> Ui.openUri(SITE)));
        text.add(actions);

        JPanel stats = new JPanel(new GridLayout(3, 1, 0, 10));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(156, 0));
        stats.add(statCard("2", i18n.t("home.stat.notes")));
        stats.add(statCard("3", i18n.t("home.stat.langs")));
        stats.add(statCard("v" + VERSION, i18n.t("about.version")));

        hero.add(text, BorderLayout.CENTER);
        hero.add(stats, BorderLayout.EAST);
        return hero;
    }

    private JPanel statCard(String value, String caption) {
        Ui.Card card = new Ui.Card(new BorderLayout());
        card.setBorder(new EmptyBorder(13, 16, 13, 16));
        card.add(Ui.label(value, new Font(Ui.SANS_BOLD.getName(), Font.BOLD, 20), Ui.ACCENT),
                BorderLayout.CENTER);
        card.add(Ui.label(caption, Ui.SANS_SMALL, Ui.MUTED), BorderLayout.SOUTH);
        return card;
    }

    private JPanel sectionHead(String title, String subtitle) {
        JPanel box = Ui.column();
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(Ui.label(title, Ui.HEADING_SMALL, Ui.TEXT));
        box.add(Box.createVerticalStrut(3));
        box.add(Ui.label(subtitle, Ui.SANS_SMALL, Ui.MUTED));
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return box;
    }

    private JPanel buildNoteCard(I18n.Note note, int width) {
        Ui.Card card = Ui.card(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel meta = Ui.row(8);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.add(Ui.label(note.date(), Ui.SANS_SMALL, Ui.MUTED));
        meta.add(Ui.label("·", Ui.SANS_SMALL, Ui.MUTED));
        meta.add(Ui.label(note.read(), Ui.SANS_SMALL, Ui.MUTED));
        meta.add(new Ui.Pill(note.tag(), Ui.ACCENT_SOFT, Ui.ACCENT));
        card.add(meta);
        card.add(Box.createVerticalStrut(10));
        card.add(Ui.textBlock(note.title(), Ui.HEADING_SMALL, Ui.TEXT, 2, width));
        card.add(Box.createVerticalStrut(8));
        card.add(Ui.textBlock(note.excerpt(), Ui.SANS_SMALL, Ui.TEXT_SOFT, 3, width));
        card.add(Box.createVerticalGlue());
        JButton read = Ui.primaryButton(i18n.t("action.read"), () -> openNote(note.slug()));
        read.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(read);
        return card;
    }

    private JPanel buildWideNoteCard(I18n.Note note) {
        Ui.Card card = Ui.card(new BorderLayout(22, 0));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        JPanel text = Ui.column();
        JPanel meta = Ui.row(8);
        meta.add(Ui.label(note.date(), Ui.SANS_SMALL, Ui.MUTED));
        meta.add(Ui.label("·", Ui.SANS_SMALL, Ui.MUTED));
        meta.add(Ui.label(note.read(), Ui.SANS_SMALL, Ui.MUTED));
        meta.add(new Ui.Pill(note.tag(), Ui.ACCENT_SOFT, Ui.ACCENT));
        text.add(meta);
        text.add(Box.createVerticalStrut(7));
        text.add(Ui.textBlock(note.title(), Ui.HEADING_SMALL, Ui.TEXT, 2, 520));
        text.add(Box.createVerticalStrut(5));
        text.add(Ui.textBlock(note.excerpt(), Ui.SANS_SMALL, Ui.TEXT_SOFT, 2, 520));

        JPanel actions = Ui.column();
        actions.setPreferredSize(new Dimension(190, 0));
        JButton read = Ui.primaryButton(i18n.t("action.read"), () -> openNote(note.slug()));
        JButton browser = Ui.ghostButton(i18n.t("notes.browser"),
                () -> Ui.openUri(ContentStore.noteUrl(i18n.lang(), note.slug())));
        read.setAlignmentX(Component.LEFT_ALIGNMENT);
        browser.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(read);
        actions.add(Box.createVerticalStrut(8));
        actions.add(browser);

        card.add(text, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel buildCommunityStrip() {
        Ui.Card card = Ui.card(new BorderLayout(24, 0));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));

        JPanel text = Ui.column();
        text.add(Ui.label(i18n.t("home.community.title"), Ui.HEADING_SMALL, Ui.TEXT));
        text.add(Box.createVerticalStrut(4));
        text.add(Ui.textBlock(i18n.t("home.community.lead"), Ui.SANS_SMALL, Ui.MUTED, 2, 460));

        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        actions.add(Ui.ghostButton("Discord", () -> Ui.openUri(DISCORD)));
        actions.add(Ui.primaryButton(i18n.t("action.community"), () -> showPage("community")));

        card.add(text, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JScrollPane buildNotesPage() {
        JPanel content = pageContent();
        content.add(pageHeader(i18n.t("notes.eyebrow"), i18n.t("notes.title"), i18n.t("notes.sub")));
        content.add(Box.createVerticalStrut(20));
        for (I18n.Note note : i18n.notes()) {
            content.add(buildWideNoteCard(note));
            content.add(Box.createVerticalStrut(14));
        }
        content.add(Box.createVerticalStrut(4));
        content.add(Ui.ghostButton(i18n.t("action.visit"), () -> Ui.openUri(SITE)));
        return scrollPage(content);
    }

    private JPanel buildDetailPage(I18n.Note note) {
        JPanel content = pageContent();
        JPanel backRow = Ui.row(8);
        backRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        backRow.add(Ui.ghostButton("← " + i18n.t("action.back"), () -> showPage("notes")));
        content.add(backRow);
        content.add(Box.createVerticalStrut(16));
        content.add(Ui.label(i18n.t("detail.eyebrow"), Ui.SANS_SMALL, Ui.ACCENT));
        content.add(Box.createVerticalStrut(6));
        content.add(Ui.textBlock(note.title(), Ui.HEADING, Ui.TEXT, 2, 700));
        content.add(Box.createVerticalStrut(8));

        JPanel meta = Ui.row(8);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.add(Ui.label(note.date(), Ui.SANS_SMALL, Ui.MUTED));
        meta.add(Ui.label("·", Ui.SANS_SMALL, Ui.MUTED));
        meta.add(Ui.label(note.read(), Ui.SANS_SMALL, Ui.MUTED));
        meta.add(new Ui.Pill(note.tag(), Ui.ACCENT_SOFT, Ui.ACCENT));
        meta.add(Ui.label("· " + i18n.t("home.local"), Ui.SANS_SMALL, Ui.MUTED));
        content.add(meta);
        content.add(Box.createVerticalStrut(18));

        Ui.Card card = Ui.card(new BorderLayout());
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 620));
        String body = ContentStore.noteBody(i18n.lang(), note.slug());
        if (body == null || body.isBlank()) {
            card.add(Ui.label(i18n.t("detail.missing"), Ui.SANS, Ui.MUTED), BorderLayout.NORTH);
        } else {
            JScrollPane articleScroll = Ui.scroll(Html.view(body));
            articleScroll.setPreferredSize(new Dimension(700, 600));
            articleScroll.getViewport().setBackground(Ui.BG_ELEV);
            card.add(articleScroll, BorderLayout.CENTER);
        }
        content.add(card);
        content.add(Box.createVerticalStrut(16));

        JPanel actions = Ui.row(10);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(Ui.ghostButton(i18n.t("action.openOriginal"),
                () -> Ui.openUri(ContentStore.noteUrl(i18n.lang(), note.slug()))));
        actions.add(Ui.ghostButton(i18n.t("action.back"), () -> showPage("notes")));
        content.add(actions);
        return content;
    }

    private JScrollPane buildGamesPage() {
        JPanel content = pageContent();
        content.add(pageHeader(i18n.t("games.eyebrow"), i18n.t("games.title"),
                i18n.t("games.lead")));
        content.add(Box.createVerticalStrut(20));

        JPanel modules = Ui.transparent(new GridLayout(1, 3, 14, 14));
        modules.setAlignmentX(Component.LEFT_ALIGNMENT);
        modules.setMaximumSize(new Dimension(Integer.MAX_VALUE, 196));
        modules.add(gameCard("Minecraft", i18n.t("games.ready"), true));
        modules.add(gameCard("?", i18n.t("games.locked"), false));
        modules.add(gameCard("?", i18n.t("games.locked"), false));
        content.add(modules);
        return scrollPage(content);
    }

    private JComponent gameCard(String title, String status, boolean unlocked) {
        Ui.Card card = Ui.card(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel art = Ui.transparent(new FlowLayout(FlowLayout.CENTER, 0, 0));
        art.setAlignmentX(Component.CENTER_ALIGNMENT);
        art.add(new JLabel(unlocked ? Ui.minecraftIcon(50) : Ui.icon("lock", 34, Ui.MUTED)));
        card.add(art);
        card.add(Box.createVerticalStrut(10));

        JLabel name = Ui.label(title, unlocked ? Ui.SANS_BOLD : Ui.HEADING,
                unlocked ? Ui.TEXT : Ui.TEXT_SOFT);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(name);
        card.add(Box.createVerticalStrut(4));

        JLabel state = Ui.label(status, Ui.SANS_SMALL, unlocked ? Ui.ACCENT : Ui.MUTED);
        state.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(state);
        return card;
    }

    private JScrollPane buildCommunityPage() {
        JPanel content = pageContent();
        content.add(pageHeader(i18n.t("community.eyebrow"), i18n.t("community.title"),
                i18n.t("community.lead")));
        content.add(Box.createVerticalStrut(20));

        Ui.Card socials = Ui.card(new GridLayout(1, 3, 12, 12));
        socials.setAlignmentX(Component.LEFT_ALIGNMENT);
        socials.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        socials.add(socialButton(i18n.t("community.discord"), DISCORD, "discord", new Color(0x5865F2)));
        socials.add(socialButton(i18n.t("community.steam"), STEAM, "steam", new Color(0x66C0F4)));
        socials.add(socialButton(i18n.t("community.github"), GITHUB, "github", new Color(0xE8ECF3)));
        content.add(socials);
        content.add(Box.createVerticalStrut(20));

        Ui.Card mail = Ui.card(null);
        mail.setLayout(new BoxLayout(mail, BoxLayout.Y_AXIS));
        mail.setAlignmentX(Component.LEFT_ALIGNMENT);
        mail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        mail.add(Ui.label(i18n.t("community.mail.title"), Ui.HEADING_SMALL, Ui.TEXT));
        mail.add(Box.createVerticalStrut(10));
        mail.add(copyRow(i18n.t("community.qq"), "2727489585@qq.com", "qq", new Color(0x12B7F5)));
        mail.add(Box.createVerticalStrut(8));
        mail.add(copyRow(i18n.t("community.outlook"), "cn_site811@outlook.com", "microsoft", new Color(0x0078D4)));
        mail.add(Box.createVerticalStrut(8));
        mail.add(copyRow(i18n.t("community.qqgroup"), "1121370697", "users", Ui.TEXT_SOFT));
        content.add(mail);
        content.add(Box.createVerticalStrut(16));
        JPanel extra = Ui.row(10);
        extra.setAlignmentX(Component.LEFT_ALIGNMENT);
        extra.add(Ui.ghostButton(i18n.t("action.visit"), () -> Ui.openUri(SITE)));
        content.add(extra);
        return scrollPage(content);
    }

    private JButton socialButton(String text, String url, String icon, Color color) {
        JButton button = Ui.ghostButton(text + "  ↗", () -> Ui.openUri(url));
        button.setIcon(Ui.icon(icon, 18, color));
        button.setIconTextGap(9);
        button.setFont(Ui.SANS);
        return button;
    }

    private JButton copyRow(String label, String value, String icon, Color color) {
        JButton button = Ui.ghostButton(label + " · " + value, () -> {
            Ui.copy(value);
            setStatus(i18n.t("status.copiedSimple"));
        });
        button.setIcon(Ui.icon(icon, 16, color));
        button.setIconTextGap(9);
        button.setFont(Ui.SANS_SMALL);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return button;
    }

    private JScrollPane buildAboutPage() {
        JPanel content = pageContent();
        content.add(Ui.label(i18n.t("about.eyebrow"), Ui.SANS_SMALL, Ui.ACCENT));
        content.add(Box.createVerticalStrut(6));
        content.add(Ui.textBlock(i18n.t("about.title").replace("<br>", "\n"),
                Ui.HEADING, Ui.TEXT, 2, 700));
        content.add(Box.createVerticalStrut(22));

        JPanel profile = new JPanel(new GridLayout(1, 2, 16, 0));
        profile.setOpaque(false);
        profile.setAlignmentX(Component.LEFT_ALIGNMENT);
        profile.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        profile.add(proseCard(i18n.t("about.who.title"),
                i18n.t("about.who.p1"), i18n.t("about.who.p2")));
        profile.add(proseCard(i18n.t("about.taste.title"),
                i18n.t("about.taste.lead"), i18n.t("about.taste.p2")));
        content.add(profile);
        content.add(Box.createVerticalStrut(20));
        content.add(buildLauncherCard());
        content.add(Box.createVerticalStrut(16));
        content.add(buildChangelogCard());
        return scrollPage(content);
    }

    private JPanel buildChangelogCard() {
        Ui.Card card = Ui.card(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        card.add(Ui.label(i18n.t("about.changelog.title"), Ui.HEADING_SMALL, Ui.TEXT));
        card.add(Box.createVerticalStrut(4));
        card.add(Ui.label("v" + VERSION, Ui.SANS_SMALL, Ui.ACCENT));
        card.add(Box.createVerticalStrut(8));
        card.add(Ui.textBlock(i18n.t("about.changelog.body"), Ui.SANS_SMALL, Ui.TEXT_SOFT, 8, 700));
        return card;
    }

    private JPanel proseCard(String title, String first, String second) {
        Ui.Card card = Ui.card(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(Ui.label(title, Ui.HEADING_SMALL, Ui.TEXT));
        card.add(Box.createVerticalStrut(8));
        card.add(Ui.textBlock(first, Ui.SANS_SMALL, Ui.TEXT_SOFT, 4, 330));
        card.add(Box.createVerticalStrut(6));
        card.add(Ui.textBlock(second, Ui.SANS_SMALL, Ui.TEXT_SOFT, 4, 330));
        return card;
    }

    private JPanel buildLauncherCard() {
        Ui.Card card = Ui.card(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));

        card.add(Ui.label(i18n.t("about.app.title"), Ui.HEADING_SMALL, Ui.TEXT));
        card.add(Box.createVerticalStrut(8));
        card.add(Ui.textBlock(i18n.t("about.app.body"), Ui.SANS_SMALL, Ui.TEXT_SOFT, 3, 700));
        card.add(Box.createVerticalStrut(8));
        card.add(Ui.textBlock(i18n.t("about.app.java"), Ui.SANS_SMALL, Ui.ACCENT, 2, 700));
        card.add(Box.createVerticalStrut(4));
        card.add(Ui.textBlock(i18n.t("about.app.offline"), Ui.SANS_SMALL, Ui.MUTED, 2, 700));
        card.add(Box.createVerticalStrut(12));

        JPanel badges = Ui.row(8);
        badges.setAlignmentX(Component.LEFT_ALIGNMENT);
        badges.add(new Ui.Pill("Java 17+", Ui.ACCENT_SOFT, Ui.ACCENT));
        badges.add(new Ui.Pill("Swing", Ui.BG_SUBTLE, Ui.TEXT_SOFT));
        badges.add(new Ui.Pill("v" + VERSION, Ui.BG_SUBTLE, Ui.TEXT_SOFT));
        card.add(badges);
        card.add(Box.createVerticalStrut(16));
        card.add(divider());
        card.add(Box.createVerticalStrut(12));

        card.add(Ui.label(i18n.t("about.source.title"), Ui.SANS_MEDIUM, Ui.TEXT));
        card.add(Box.createVerticalStrut(4));
        card.add(Ui.textBlock(i18n.t("about.source.hint"), Ui.SANS_SMALL, Ui.MUTED, 2, 700));
        card.add(Box.createVerticalStrut(10));

        JPanel sources = Ui.row(10);
        sources.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton web = Ui.ghostButton(i18n.t("about.source.web"), () -> Ui.openUri(WEB_SOURCE_ZIP));
        JButton app = Ui.ghostButton(i18n.t("about.source.app"), () -> Ui.openUri(APP_SOURCE_ZIP));
        web.setFont(Ui.SANS_SMALL);
        app.setFont(Ui.SANS_SMALL);
        sources.add(web);
        sources.add(app);
        card.add(sources);
        card.add(Box.createVerticalStrut(10));

        JPanel links = Ui.row(10);
        links.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton site = Ui.ghostButton(i18n.t("about.site"), () -> Ui.openUri(SITE));
        JButton repo = Ui.ghostButton(i18n.t("about.repo"), () -> Ui.openUri(GITHUB));
        JButton update = Ui.primaryButton(i18n.t("about.check"), () -> checkForUpdates(false));
        site.setFont(Ui.SANS_SMALL);
        repo.setFont(Ui.SANS_SMALL);
        update.setFont(Ui.SANS_SMALL);
        links.add(site);
        links.add(repo);
        links.add(update);
        card.add(links);
        return card;
    }

    private JScrollPane buildPrivacyPage() {
        JPanel content = pageContent();
        content.add(pageHeader(i18n.t("privacy.eyebrow"), i18n.t("privacy.title"),
                i18n.t("privacy.sub")));
        content.add(Box.createVerticalStrut(8));
        content.add(Ui.label(i18n.t("privacy.meta"), Ui.SANS_SMALL, Ui.MUTED));
        content.add(Box.createVerticalStrut(16));

        Ui.Card card = Ui.card(new BorderLayout());
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 620));
        String body = ContentStore.privacyBody(i18n.lang());
        if (body == null || body.isBlank()) {
            card.add(Ui.label(i18n.t("privacy.missing"), Ui.SANS, Ui.MUTED), BorderLayout.NORTH);
        } else {
            JScrollPane policy = Ui.scroll(Html.view(body));
            policy.setPreferredSize(new Dimension(700, 570));
            policy.getViewport().setBackground(Ui.BG_ELEV);
            card.add(policy, BorderLayout.CENTER);
        }
        content.add(card);
        content.add(Box.createVerticalStrut(16));

        JPanel actions = Ui.row(10);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(Ui.ghostButton(i18n.t("action.openPolicy"),
                () -> Ui.openUri(ContentStore.privacyUrl(i18n.lang()))));
        actions.add(Ui.ghostButton(i18n.t("action.back"), () -> showPage("notes")));
        content.add(actions);
        return scrollPage(content);
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Ui.BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.LINE),
                new EmptyBorder(7, 28, 7, 28)));
        status = Ui.label(i18n.t("status.ready"), Ui.SANS_SMALL, Ui.MUTED);
        bar.add(status, BorderLayout.WEST);

        JPanel right = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.add(Ui.label(i18n.format("status.version", VERSION, Privacy.VERSION),
                Ui.SANS_SMALL, Ui.MUTED));
        right.add(Ui.label(i18n.format("status.java", System.getProperty("java.version")),
                Ui.SANS_SMALL, Ui.MUTED));
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JScrollPane scrollPage(JPanel content) {
        JPanel wrapper = Ui.transparent(new BorderLayout());
        wrapper.add(content, BorderLayout.NORTH);
        return Ui.scroll(wrapper);
    }

    private JPanel pageContent() {
        JPanel content = Ui.column();
        content.setBorder(new EmptyBorder(8, 4, 34, 4));
        return content;
    }

    private JPanel pageHeader(String eyebrow, String title, String subtitle) {
        JPanel box = Ui.column();
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(Ui.label(eyebrow, Ui.SANS_SMALL, Ui.ACCENT));
        box.add(Box.createVerticalStrut(5));
        box.add(Ui.label(title, Ui.HEADING, Ui.TEXT));
        box.add(Box.createVerticalStrut(7));
        box.add(Ui.textBlock(subtitle, Ui.SANS, Ui.MUTED, 2, 700));
        return box;
    }

    private JPanel divider() {
        JPanel line = new JPanel();
        line.setBackground(Ui.LINE);
        line.setPreferredSize(new Dimension(10, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        return line;
    }

    private JLabel actionLabel(String text, Runnable action) {
        JLabel label = Ui.label(text, Ui.SANS_SMALL, Ui.ACCENT);
        label.setCursor(new Cursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                action.run();
            }
        });
        return label;
    }

    private void setStatus(String text) {
        if (status != null) status.setText(text);
    }

    private void checkForUpdates(boolean silent) {
        setStatus(i18n.t("status.checking"));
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
                        setStatus(i18n.format("status.latest", VERSION));
                        if (!silent) {
                            JOptionPane.showMessageDialog(ChaimieDesktopApp.this,
                                    i18n.format("update.latestBody", VERSION),
                                    i18n.t("update.latestTitle"), JOptionPane.INFORMATION_MESSAGE);
                        }
                        return;
                    }
                    setStatus(i18n.format("status.update", info.version()));
                    String notes = info.notes().isEmpty() ? i18n.t("update.notesEmpty") : info.notes();
                    int choice = JOptionPane.showConfirmDialog(ChaimieDesktopApp.this,
                            i18n.format("update.body", info.version(), notes),
                            i18n.t("update.title"), JOptionPane.YES_NO_OPTION,
                            JOptionPane.INFORMATION_MESSAGE);
                    if (choice == JOptionPane.YES_OPTION) {
                        downloadUpdate(info);
                    }
                } catch (Exception ex) {
                    setStatus(i18n.t("status.failed"));
                    if (!silent) {
                        JOptionPane.showMessageDialog(ChaimieDesktopApp.this,
                                i18n.format("update.errorBody", rootMessage(ex)),
                                i18n.t("update.errorTitle"), JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        }.execute();
    }

    private void downloadUpdate(Updater.UpdateInfo info) {
        JDialog dialog = new JDialog(this, i18n.t("update.downloadTitle"), true);
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        panel.setBackground(Ui.BG);

        JLabel label = new JLabel(i18n.format("update.downloadBody", info.version()));
        label.setForeground(Ui.TEXT);
        label.setFont(Ui.SANS);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setBackground(Ui.BG_SUBTLE);
        bar.setForeground(Ui.ACCENT);
        bar.setBorderPainted(false);

        panel.add(label, BorderLayout.NORTH);
        panel.add(bar, BorderLayout.CENTER);
        dialog.setContentPane(panel);
        dialog.setSize(440, 132);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);

        new SwingWorker<java.nio.file.Path, Integer>() {
            @Override
            protected java.nio.file.Path doInBackground() throws Exception {
                java.nio.file.Path target = java.nio.file.Files
                        .createTempFile("ChaimieDesktop-Setup-", ".exe");
                return Updater.downloadUpdate(info.url(), target, value -> publish(value));
            }

            @Override
            protected void process(List<Integer> values) {
                bar.setValue(values.get(values.size() - 1));
            }

            @Override
            protected void done() {
                dialog.dispose();
                try {
                    java.nio.file.Path file = get();
                    new ProcessBuilder(file.toString()).start();
                    dispose();
                    System.exit(0);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ChaimieDesktopApp.this,
                            i18n.format("update.errorBody", rootMessage(ex)),
                            i18n.t("update.errorTitle"), JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();

        dialog.setVisible(true);
    }

    private String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) current = current.getCause();
        return current.getMessage() == null ? current.toString() : current.getMessage();
    }

    private void toggleMaximize() {
        if (!maximizedWindow) {
            restoreBounds = getBounds();
            Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getMaximumWindowBounds();
            maximizedWindow = true;
            setBounds(usable);
            setShape(null);
            if (maximizeButton != null) maximizeButton.setToolTipText(i18n.t("win.restore"));
        } else {
            maximizedWindow = false;
            if (restoreBounds != null) setBounds(restoreBounds);
            updateWindowShape();
            if (maximizeButton != null) maximizeButton.setToolTipText(i18n.t("win.max"));
        }
    }

    private void updateWindowShape() {
        if (maximizedWindow) {
            setShape(null);
            return;
        }
        if (getWidth() > 0 && getHeight() > 0) {
            setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));
        }
    }

    private void enableWindowDrag(Component component) {
        if (component instanceof JButton) return;
        final Point[] press = {null};
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                press[0] = event.getLocationOnScreen();
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                press[0] = null;
            }

            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(event)) {
                    toggleMaximize();
                }
            }
        });
        component.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent event) {
                if (maximizedWindow || press[0] == null) return;
                Point now = event.getLocationOnScreen();
                Point location = getLocation();
                setLocation(location.x + now.x - press[0].x,
                        location.y + now.y - press[0].y);
                press[0] = now;
            }
        });
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                enableWindowDrag(child);
            }
        }
    }

    /** Borderless startup splash, close to the PCL launch screen. */
    private static final class Splash extends JWindow {
        Splash() {
            I18n i18n = I18n.get();
            JPanel panel = new JPanel(new BorderLayout(18, 0)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setPaint(new GradientPaint(0, 0, new Color(0x151A23), getWidth(), getHeight(),
                            new Color(0x0F211E)));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                    g2.setPaint(new RadialGradientPaint(new Point(getWidth() - 46, 40),
                            150f, new float[]{0f, 1f},
                            new Color[]{new Color(46, 230, 197, 46), new Color(46, 230, 197, 0)}));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                    g2.setColor(Ui.LINE);
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 20, 20));
                    g2.dispose();
                }
            };
            panel.setOpaque(false);
            panel.setBorder(new EmptyBorder(26, 28, 26, 28));

            JPanel mark = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 14));
            mark.add(Ui.brandLabel(64));
            panel.add(mark, BorderLayout.WEST);

            JPanel text = Ui.column();
            text.add(Ui.label(i18n.t("app.name"),
                    new Font(Ui.SANS_BOLD.getName(), Font.BOLD, 22), Ui.TEXT));
            text.add(Box.createVerticalStrut(3));
            text.add(Ui.label("CHAIMIE LAUNCHER · v" + VERSION, Ui.SANS_SMALL, Ui.MUTED));
            text.add(Box.createVerticalStrut(18));
            JProgressBar progress = new JProgressBar(0, 100);
            progress.setValue(12);
            progress.setStringPainted(false);
            progress.setBorderPainted(false);
            progress.setForeground(Ui.ACCENT);
            progress.setBackground(Ui.BG_SUBTLE);
            progress.setPreferredSize(new Dimension(250, 5));
            text.add(progress);
            text.add(Box.createVerticalStrut(7));
            JLabel loading = Ui.label(i18n.t("splash.loading"), Ui.SANS_SMALL, Ui.MUTED);
            text.add(loading);
            panel.add(text, BorderLayout.CENTER);

            setContentPane(panel);
            setSize(470, 196);
            setLocationRelativeTo(null);
            setAlwaysOnTop(true);
            setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));

            Timer timer = new Timer(28, event -> {
                int next = Math.min(100, progress.getValue() + 6);
                progress.setValue(next);
                if (next >= 100) {
                    ((Timer) event.getSource()).stop();
                    loading.setText(i18n.t("status.ready"));
                }
            });
            timer.start();
        }
    }
}

