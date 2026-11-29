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

/** First-run consent for the bundled privacy policy. */
public final class Privacy {
    public static final String VERSION = "2.1";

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
                properties.store(out, "Chaimie Launcher privacy consent");
            }
        } catch (IOException ex) {
            System.err.println("Could not save consent: " + ex.getMessage());
        }
    }

    public static boolean ensureAccepted(JFrame parent) {
        if (isAccepted()) return true;
        return showDialog(parent);
    }

    private static boolean showDialog(JFrame parent) {
        I18n i18n = I18n.get();
        JDialog dialog = new JDialog(parent, i18n.t("consent.title"), Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Ui.BG_ELEV);
        root.setBorder(new EmptyBorder(24, 26, 22, 26));

        JPanel headingBox = Ui.column();
        headingBox.add(Ui.label(i18n.t("consent.title"),
                new Font(Ui.SANS_BOLD.getName(), Font.BOLD, 20), Ui.TEXT));
        headingBox.add(Box.createVerticalStrut(4));
        headingBox.add(Ui.label(i18n.format("consent.sub", ChaimieDesktopApp.VERSION, VERSION),
                Ui.SANS_SMALL, Ui.MUTED));
        root.add(headingBox, BorderLayout.NORTH);

        String body = ContentStore.privacyBody(i18n.lang());
        JEditorPane policy = Html.view(body == null || body.isBlank()
                ? "<p>" + Ui.escapeHtml(i18n.t("privacy.missing")) + "</p>"
                : body);
        JScrollPane scroll = Ui.scroll(policy);
        scroll.setPreferredSize(new Dimension(640, 370));
        scroll.getViewport().setBackground(Ui.BG_ELEV);
        root.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);

        JCheckBox agree = new JCheckBox(i18n.t("consent.check"));
        agree.setFont(Ui.SANS);
        agree.setForeground(Ui.TEXT_SOFT);
        agree.setBackground(Ui.BG_ELEV);
        agree.setFocusPainted(false);
        agree.setCursor(new Cursor(Cursor.HAND_CURSOR));

        final boolean[] accepted = {false};
        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton openPolicy = Ui.ghostButton(i18n.t("consent.open"),
                () -> Ui.openUri(ContentStore.privacyUrl(i18n.lang())));
        JButton exit = Ui.ghostButton(i18n.t("consent.exit"), dialog::dispose);
        JButton confirm = Ui.primaryButton(i18n.t("consent.agree"), () -> {
            if (!agree.isSelected()) return;
            saveAccepted();
            accepted[0] = true;
            dialog.dispose();
        });
        confirm.setEnabled(false);
        agree.addActionListener(event -> confirm.setEnabled(agree.isSelected()));
        actions.add(openPolicy);
        actions.add(exit);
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
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return accepted[0];
    }
}
