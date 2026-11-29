package com.chaimie.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URI;

/** Small Swing design system that mirrors the website's dark theme. */
public final class Ui {
    public static final Color BG = new Color(0x0B0D12);
    public static final Color BG_ELEV = new Color(0x12151C);
    public static final Color BG_SUBTLE = new Color(0x181C25);
    public static final Color TEXT = new Color(0xE8ECF3);
    public static final Color TEXT_SOFT = new Color(0xB9C1D0);
    public static final Color MUTED = new Color(0x8B94A7);
    public static final Color LINE = new Color(0x232834);
    public static final Color LINE_STRONG = new Color(0x333A49);
    public static final Color ACCENT = new Color(0x2EE6C5);
    public static final Color ACCENT_HOVER = new Color(0x63F2D8);
    public static final Color ACCENT_SOFT = new Color(46, 230, 197, 34);

    public static final Font SANS = new Font("Microsoft YaHei UI", Font.PLAIN, 14);
    public static final Font SANS_SMALL = new Font("Microsoft YaHei UI", Font.PLAIN, 12);
    public static final Font SANS_BOLD = new Font("Microsoft YaHei UI", Font.BOLD, 14);
    public static final Font SERIF = new Font("Serif", Font.PLAIN, 32);
    public static final Font SERIF_SMALL = new Font("Serif", Font.PLAIN, 22);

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
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getHorizontalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    public static void openUri(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                JOptionPane.showMessageDialog(null, url, "打开链接", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "无法打开链接：\n" + url, "打开链接", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static class Card extends JPanel {
        private final int radius = 18;

        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_ELEV);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.setColor(LINE);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundButton extends JButton {
        private final boolean primary;

        RoundButton(String text, boolean primary, Runnable action) {
            super(text);
            this.primary = primary;
            setFont(SANS_BOLD);
            setForeground(primary ? BG : TEXT);
            setBorder(new EmptyBorder(10, 18, 10, 18));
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
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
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
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 999, 999));
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
