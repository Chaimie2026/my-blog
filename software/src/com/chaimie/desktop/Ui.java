package com.chaimie.desktop;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URI;

/** Small Swing design system for the Chaimie launcher, mirroring the website's dark theme. */
public final class Ui {
    public static final Color BG = new Color(0x0B0D12);
    public static final Color BG_ELEV = new Color(0x12151C);
    public static final Color BG_SUBTLE = new Color(0x181C25);
    public static final Color SIDEBAR = new Color(0x0E1117);
    public static final Color TEXT = new Color(0xE8ECF3);
    public static final Color TEXT_SOFT = new Color(0xB9C1D0);
    public static final Color MUTED = new Color(0x8B94A7);
    public static final Color LINE = new Color(0x232834);
    public static final Color LINE_STRONG = new Color(0x333A49);
    public static final Color ACCENT = new Color(0x2EE6C5);
    public static final Color ACCENT_HOVER = new Color(0x63F2D8);
    public static final Color ACCENT_SOFT = new Color(46, 230, 197, 30);
    public static final Color PURPLE = new Color(0x7C5CFF);
    public static final Color DANGER = new Color(0xE5484D);

    public static final Font SANS = new Font("Microsoft YaHei UI", Font.PLAIN, 14);
    public static final Font SANS_SMALL = new Font("Microsoft YaHei UI", Font.PLAIN, 12);
    public static final Font SANS_MEDIUM = new Font("Microsoft YaHei UI", Font.BOLD, 13);
    public static final Font SANS_BOLD = new Font("Microsoft YaHei UI", Font.BOLD, 14);
    public static final Font HEADING = new Font("Serif", Font.PLAIN, 32);
    public static final Font HEADING_SMALL = new Font("Serif", Font.PLAIN, 23);
    public static final Font MONO = new Font("Consolas", Font.PLAIN, 12);

    private Ui() {
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JPanel transparent(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel column() {
        JPanel panel = transparent(null);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    public static JPanel row(int gap) {
        JPanel panel = transparent(null);
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, gap, 0));
        return panel;
    }

    public static JButton primaryButton(String text, Runnable action) {
        return new RoundButton(text, true, action);
    }

    public static JButton ghostButton(String text, Runnable action) {
        return new RoundButton(text, false, action);
    }

    public static NavButton navButton(String text, Runnable action) {
        return new NavButton(text, action);
    }

    public static WindowButton windowButton(WindowButton.Kind kind, String tooltip, Runnable action) {
        WindowButton button = new WindowButton(kind, action);
        button.setToolTipText(tooltip);
        return button;
    }

    public static SegButton segButton(String text, boolean active, Runnable action) {
        return new SegButton(text, active, action);
    }

    public static Card card(LayoutManager layout) {
        Card card = new Card(layout);
        card.setBorder(new EmptyBorder(24, 26, 24, 26));
        return card;
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        return scroll;
    }

    /** Image-based brand mark so the title bar, sidebar and splash use the launcher icon. */
    public static JLabel brandLabel(int size) {
        JLabel label = new JLabel(new ImageIcon(brandIcon(size)));
        label.setPreferredSize(new Dimension(size, size));
        label.setMinimumSize(new Dimension(size, size));
        label.setMaximumSize(new Dimension(size, size));
        return label;
    }

    public static JTextArea textBlock(String text, Font font, Color color, int rows, int width) {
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
        area.setSize(new Dimension(width, Short.MAX_VALUE));
        Dimension preferred = area.getPreferredSize();
        int height = Math.max(preferred.height, font.getSize() * 3);
        area.setPreferredSize(new Dimension(width, height));
        area.setMaximumSize(new Dimension(width, height));
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    public static JLabel linkLabel(String text, String url) {
        JLabel link = label(text, SANS_SMALL, ACCENT);
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                openUri(url);
            }
        });
        return link;
    }

    public static void openUri(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                JOptionPane.showMessageDialog(null, url, "Link", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, url, "Link", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void copy(String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(text), null);
    }

    public static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static Font brandsFont;
    private static Font solidFont;
    private static boolean fontsLoaded;

    private static void loadIconFonts() {
        if (fontsLoaded) return;
        fontsLoaded = true;
        try (InputStream in = Ui.class.getResourceAsStream("/fonts/fa-brands-400.ttf")) {
            if (in != null) brandsFont = Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception ignored) {
        }
        try (InputStream in = Ui.class.getResourceAsStream("/fonts/fa-solid-900.ttf")) {
            if (in != null) solidFont = Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception ignored) {
        }
    }

    /** Brand mark rendered from the bundled Font Awesome fonts: discord, steam, github, qq, microsoft, users. */
    public static ImageIcon icon(String name, int size, Color color) {
        loadIconFonts();
        Font font;
        int codePoint;
        switch (name) {
            case "discord" -> {
                font = brandsFont;
                codePoint = 0xF392;
            }
            case "steam" -> {
                font = brandsFont;
                codePoint = 0xF1B6;
            }
            case "github" -> {
                font = brandsFont;
                codePoint = 0xF09B;
            }
            case "qq" -> {
                font = brandsFont;
                codePoint = 0xF1D6;
            }
            case "microsoft" -> {
                font = brandsFont;
                codePoint = 0xF3CA;
            }
            case "users" -> {
                font = solidFont;
                codePoint = 0xF0C0;
            }
            case "lock" -> {
                font = solidFont;
                codePoint = 0xF023;
            }
            default -> {
                font = null;
                codePoint = 0;
            }
        }

        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(color);
        if (font != null) {
            g2.setFont(font.deriveFont((float) size * 0.94f));
            String glyph = new String(Character.toChars(codePoint));
            FontMetrics metrics = g2.getFontMetrics();
            int x = (size - metrics.stringWidth(glyph)) / 2;
            int y = (size - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(glyph, x, y);
        } else {
            g2.setFont(SANS_BOLD.deriveFont((float) size * 0.7f));
            String initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            FontMetrics metrics = g2.getFontMetrics();
            int x = (size - metrics.stringWidth(initial)) / 2;
            int y = (size - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(initial, x, y);
        }
        g2.dispose();
        return new ImageIcon(image);
    }

    /** Simple isometric grass-block mark used by the Minecraft module. */
    public static ImageIcon minecraftIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float s = size;
        int cx = size / 2;
        int top = (int) (s * 0.10f);
        int upper = (int) (s * 0.33f);
        int mid = (int) (s * 0.55f);
        int lower = (int) (s * 0.72f);
        int bottom = (int) (s * 0.93f);
        int left = (int) (s * 0.07f);
        int right = (int) (s * 0.93f);

        Polygon topFace = new Polygon(new int[]{cx, right, cx, left}, new int[]{top, upper, mid, upper}, 4);
        Polygon leftFace = new Polygon(new int[]{left, cx, cx, left}, new int[]{upper, mid, bottom, lower}, 4);
        Polygon rightFace = new Polygon(new int[]{right, cx, cx, right}, new int[]{upper, mid, bottom, lower}, 4);

        g2.setColor(new Color(0x6FBF4A));
        g2.fill(topFace);
        g2.setColor(new Color(0x8B5A2B));
        g2.fill(leftFace);
        g2.setColor(new Color(0x6B4320));
        g2.fill(rightFace);
        g2.setColor(new Color(0x23301C));
        g2.setStroke(new BasicStroke(Math.max(1f, s * 0.02f)));
        g2.draw(topFace);
        g2.draw(leftFace);
        g2.draw(rightFace);
        g2.dispose();
        return new ImageIcon(image);
    }

    public static Image brandIcon(int size) {
        try (InputStream in = Ui.class.getResourceAsStream("/icon.png")) {
            if (in != null) {
                BufferedImage source = ImageIO.read(in);
                if (source != null) {
                    BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = scaled.createGraphics();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.drawImage(source, 0, 0, size, size, null);
                    g2.dispose();
                    return scaled;
                }
            }
        } catch (Exception ignored) {
        }
        return drawBrand(size);
    }

    private static BufferedImage drawBrand(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, PURPLE, size, size, ACCENT));
        g2.fill(new RoundRectangle2D.Float(1, 1, size - 2, size - 2, size * 0.28f, size * 0.28f));
        g2.setColor(BG);
        g2.setFont(new Font("Serif", Font.BOLD, (int) (size * 0.56)));
        FontMetrics metrics = g2.getFontMetrics();
        String text = "C";
        int x = (size - metrics.stringWidth(text)) / 2;
        int y = (size - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString(text, x, y);
        g2.dispose();
        return image;
    }

    /** Neon rounded-square mark used in the title bar and sidebar. */
    public static class BrandMark extends JComponent {
        private final int size;

        public BrandMark(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            RoundRectangle2D shape = new RoundRectangle2D.Float(1, 1, size - 2, size - 2,
                    size * 0.30f, size * 0.30f);
            g2.setPaint(new GradientPaint(0, 0, PURPLE, size, size, ACCENT));
            g2.fill(shape);
            g2.setColor(new Color(255, 255, 255, 40));
            g2.setStroke(new BasicStroke(Math.max(1f, size / 28f)));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, size - 3, size - 3,
                    size * 0.30f, size * 0.30f));
            g2.setColor(BG);
            g2.setFont(new Font("Serif", Font.BOLD, (int) (size * 0.54)));
            FontMetrics metrics = g2.getFontMetrics();
            String text = "C";
            int x = (size - metrics.stringWidth(text)) / 2;
            int y = (size - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(text, x, y);
            g2.setColor(new Color(255, 255, 255, 210));
            g2.fill(new Ellipse2D.Float(size * 0.70f, size * 0.18f, size * 0.10f, size * 0.10f));
            g2.dispose();
        }
    }

    /** Card with the website's rounded elevated surface. */
    public static class Card extends JPanel {
        private final int radius;
        private final Color fill;

        public Card(LayoutManager layout) {
            this(layout, BG_ELEV, 18);
        }

        public Card(LayoutManager layout, Color fill, int radius) {
            super(layout);
            this.fill = fill;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.setColor(LINE);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Hero panel with a subtle teal glow, in the spirit of PCL's banner. */
    public static class HeroCard extends JPanel {
        public HeroCard(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x151A23), w, h, new Color(0x0F211E)));
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 20, 20));
            g2.setPaint(new RadialGradientPaint(new Point((int) (w * 0.86), (int) (h * 0.16)),
                    Math.max(w, h) * 0.55f, new float[]{0f, 1f},
                    new Color[]{new Color(46, 230, 197, 38), new Color(46, 230, 197, 0)}));
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 20, 20));
            g2.setColor(LINE);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 2, h - 2, 20, 20));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class Pill extends JLabel {
        private final Color fill;
        private final Color textColor;

        public Pill(String text, Color fill, Color textColor) {
            super(text);
            this.fill = fill;
            this.textColor = textColor;
            setFont(SANS_SMALL);
            setForeground(textColor);
            setOpaque(false);
            setBorder(new EmptyBorder(4, 11, 4, 11));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 999, 999));
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        public Color getForeground() {
            return textColor;
        }
    }

    public static class RoundButton extends JButton {
        private final boolean primary;

        RoundButton(String text, boolean primary, Runnable action) {
            super(text);
            this.primary = primary;
            setFont(SANS_BOLD);
            setForeground(primary ? BG : TEXT);
            setBorder(new EmptyBorder(10, 20, 10, 20));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addActionListener(event -> action.run());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill;
            if (primary) {
                fill = getModel().isRollover() ? ACCENT_HOVER : ACCENT;
            } else {
                fill = getModel().isRollover() ? BG_SUBTLE : new Color(0, 0, 0, 0);
            }
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 999, 999));
            if (!primary) {
                g2.setColor(getModel().isRollover() ? ACCENT : LINE_STRONG);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 999, 999));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class NavButton extends JButton {
        private boolean active;

        NavButton(String text, Runnable action) {
            super(text);
            setFont(SANS);
            setForeground(TEXT_SOFT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(10, 18, 10, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!active) setForeground(TEXT);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!active) setForeground(TEXT_SOFT);
                }
            });
            addActionListener(event -> action.run());
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? ACCENT : TEXT_SOFT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active || getModel().isRollover()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? ACCENT_SOFT : BG_SUBTLE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                if (active) {
                    g2.setColor(ACCENT);
                    g2.fill(new RoundRectangle2D.Float(0, 10, 3, getHeight() - 20, 3, 3));
                }
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    public static class WindowButton extends JButton {
        public enum Kind { MIN, MAX, CLOSE }

        private final Kind kind;

        WindowButton(Kind kind, Runnable action) {
            this.kind = kind;
            setPreferredSize(new Dimension(46, 30));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addActionListener(event -> action.run());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color hover = kind == Kind.CLOSE ? DANGER : BG_SUBTLE;
            if (getModel().isRollover()) {
                g2.setColor(hover);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
            }
            g2.setColor(kind == Kind.CLOSE && getModel().isRollover() ? Color.WHITE : TEXT_SOFT);
            g2.setStroke(new BasicStroke(1.3f));
            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            int cy = h / 2;
            int r = 4;
            switch (kind) {
                case MIN -> g2.drawLine(cx - r, cy + 1, cx + r, cy + 1);
                case MAX -> g2.drawRect(cx - r, cy - r, r * 2, r * 2);
                case CLOSE -> {
                    g2.drawLine(cx - r, cy - r, cx + r, cy + r);
                    g2.drawLine(cx + r, cy - r, cx - r, cy + r);
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class SegButton extends JButton {
        private final boolean active;

        SegButton(String text, boolean active, Runnable action) {
            super(text);
            this.active = active;
            setFont(active ? SANS_MEDIUM : SANS_SMALL);
            setForeground(active ? BG : TEXT_SOFT);
            setBorder(new EmptyBorder(4, 8, 4, 8));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(54, 26));
            addActionListener(event -> action.run());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(ACCENT);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 999, 999));
            } else if (getModel().isRollover()) {
                g2.setColor(BG_SUBTLE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 999, 999));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
