package com.chaimie.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Properties;

/** First-run consent and the download privacy gate. */
public final class Privacy {
    public static final String VERSION = "1.0";
    public static final String POLICY_URL = "https://chaimie2026.github.io/my-blog/privacy.html";

    private static final Path DIR = Path.of(System.getProperty("user.home"), ".chaimie-desktop");
    private static final Path CONSENT_FILE = DIR.resolve("consent.properties");

    private Privacy() {
    }

    public static boolean isAccepted() {
        if (!Files.isRegularFile(CONSENT_FILE)) return false;
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(CONSENT_FILE)) {
            properties.load(in);
            return VERSION.equals(properties.getProperty("privacy.version"))
                    && "true".equalsIgnoreCase(properties.getProperty("privacy.accepted"));
        } catch (IOException ex) {
            return false;
        }
    }

    private static void saveAccepted() {
        Properties properties = new Properties();
        properties.setProperty("privacy.version", VERSION);
        properties.setProperty("privacy.accepted", "true");
        properties.setProperty("privacy.acceptedAt", Instant.now().toString());
        try {
            Files.createDirectories(DIR);
            try (OutputStream out = Files.newOutputStream(CONSENT_FILE)) {
                properties.store(out, "Chaimie Desktop privacy consent");
            }
        } catch (IOException ex) {
            System.err.println("Could not save consent: " + ex.getMessage());
        }
    }

    public static boolean ensureAccepted(JFrame parent) {
        if (isAccepted()) return true;
        return showDialog(parent, "隐私政策", "同意并继续", "退出");
    }

    public static boolean confirmDownload(Component parent, String fileName) {
        return showDialog(parent, "下载前请阅读隐私政策", "同意并下载", "取消");
    }

    private static boolean showDialog(Component parent, String title, String confirmText, String cancelText) {
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Ui.BG_ELEV);
        root.setBorder(new EmptyBorder(24, 26, 22, 26));

        JLabel heading = Ui.label(title, new Font(Ui.SANS_BOLD.getName(), Font.BOLD, 20), Ui.TEXT);
        JLabel sub = Ui.label("柴米 Chaimie · 桌面版 " + ChaimieDesktopApp.VERSION
                + " · 隐私政策版本 " + VERSION, Ui.SANS_SMALL, Ui.MUTED);
        JPanel headingBox = Ui.column();
        headingBox.add(heading);
        headingBox.add(Box.createVerticalStrut(4));
        headingBox.add(sub);
        root.add(headingBox, BorderLayout.NORTH);

        JEditorPane policy = new JEditorPane();
        policy.setContentType("text/html");
        policy.setEditable(false);
        policy.setBackground(Ui.BG_ELEV);
        policy.setForeground(Ui.TEXT_SOFT);
        policy.setBorder(new EmptyBorder(4, 0, 4, 0));
        policy.setText(policyHtml());
        policy.setCaretPosition(0);

        JScrollPane scroll = Ui.scroll(policy);
        scroll.setPreferredSize(new Dimension(620, 380));
        scroll.getViewport().setBackground(Ui.BG_ELEV);
        root.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);

        JCheckBox agree = new JCheckBox("我已阅读并同意《隐私政策》");
        agree.setFont(Ui.SANS);
        agree.setForeground(Ui.TEXT_SOFT);
        agree.setBackground(Ui.BG_ELEV);
        agree.setFocusPainted(false);
        agree.setCursor(new Cursor(Cursor.HAND_CURSOR));

        final boolean[] accepted = {false};
        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton openPolicy = Ui.ghostButton("打开网页版隐私政策", () -> Ui.openUri(POLICY_URL));
        JButton cancel = Ui.ghostButton(cancelText, dialog::dispose);
        JButton confirm = Ui.primaryButton(confirmText, () -> {
            if (!agree.isSelected()) return;
            saveAccepted();
            accepted[0] = true;
            dialog.dispose();
        });
        confirm.setEnabled(false);
        agree.addActionListener(event -> confirm.setEnabled(agree.isSelected()));
        actions.add(openPolicy);
        actions.add(cancel);
        actions.add(confirm);

        bottom.add(agree, BorderLayout.NORTH);
        bottom.add(actions, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);

        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                accepted[0] = false;
                dialog.dispose();
            }
        });

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return accepted[0];
    }

    public static String policyHtml() {
        return """
                <html><head><meta charset="utf-8"></head>
                <body style="background:#12151C;color:#B9C1D0;font-family:'Microsoft YaHei UI',sans-serif;font-size:13px;line-height:1.75;margin:0;padding:16px 18px;">
                <p style="color:#2EE6C5;font-size:12px;letter-spacing:0.08em;margin:0 0 6px;">PRIVACY</p>
                <h1 style="color:#E8ECF3;font-size:22px;margin:0 0 6px;">隐私政策</h1>
                <p style="color:#8B94A7;font-size:12px;margin:0 0 18px;">最后更新：2026 年 11 月 30 日 · 版本 1.0</p>

                <h2 style="color:#E8ECF3;font-size:15px;margin:18px 0 6px;">一、我们不会收集什么</h2>
                <p style="margin:0 0 10px;">桌面软件没有账号系统、没有遥测、没有广告，也不会上传你的游戏记录、文件、剪贴板或浏览数据。它不会窃取、出售或分享你的个人资料。</p>

                <h2 style="color:#E8ECF3;font-size:15px;margin:18px 0 6px;">二、本地保存的内容</h2>
                <p style="margin:0 0 10px;">软件只在你自己的电脑上保存：隐私政策同意状态、界面偏好和更新缓存。位置是 <span style="color:#2EE6C5;">~/.chaimie-desktop</span>（Windows 为 <span style="color:#2EE6C5;">%USERPROFILE%\\.chaimie-desktop</span>）。删除这个文件夹即可全部清除。</p>

                <h2 style="color:#E8ECF3;font-size:15px;margin:18px 0 6px;">三、联网说明</h2>
                <p style="margin:0 0 10px;">只有在你检查或下载更新、下载源代码时，软件才会访问 GitHub（github.com、raw.githubusercontent.com）。请求中不包含你的个人信息。GitHub 可能按其隐私政策记录访问日志。</p>

                <h2 style="color:#E8ECF3;font-size:15px;margin:18px 0 6px;">四、下载与第三方链接</h2>
                <p style="margin:0 0 10px;">软件内打开的网站链接会交给系统浏览器处理。Discord、Steam、Bilibili 等平台适用它们自己的隐私政策。</p>

                <h2 style="color:#E8ECF3;font-size:15px;margin:18px 0 6px;">五、桌面软件免责声明</h2>
                <p style="margin:0 0 10px;">本软件按“现状”提供，不保证完全没有错误或适合特定用途。请只从官方 GitHub 仓库下载。源代码公开，可自行审查或自行构建。</p>

                <h2 style="color:#E8ECF3;font-size:15px;margin:18px 0 6px;">六、未成年人</h2>
                <p style="margin:0 0 10px;">未满 13 岁的使用者请在家长或监护人陪同下使用。</p>

                <h2 style="color:#E8ECF3;font-size:15px;margin:18px 0 6px;">七、政策更新</h2>
                <p style="margin:0 0 10px;">政策有重大变更时，会更新版本号，并在软件启动时再次征求同意。</p>

                <h2 style="color:#E8ECF3;font-size:15px;margin:18px 0 6px;">八、联系</h2>
                <p style="margin:0 0 10px;">隐私问题：2727489585@qq.com 或 cn_site811@outlook.com。</p>
                </body></html>
                """;
    }
}
