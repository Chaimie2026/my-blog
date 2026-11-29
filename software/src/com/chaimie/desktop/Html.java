package com.chaimie.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import java.awt.Dimension;
import java.awt.Rectangle;

/** Renders the bundled article and policy fragments with the launcher's dark styling. */
public final class Html {
    private Html() {
    }

    public static JEditorPane view(String body) {
        HTMLEditorKit kit = new HTMLEditorKit();
        StyleSheet sheet = new StyleSheet();
        sheet.addRule("body { font-family: 'Microsoft YaHei UI', sans-serif; font-size: 12pt; "
                + "color: #B9C1D0; background-color: #12151C; margin: 0; }");
        sheet.addRule("p { margin-top: 5pt; margin-bottom: 9pt; }");
        sheet.addRule("h1 { font-family: 'Serif'; font-size: 22pt; color: #E8ECF3; "
                + "margin-top: 2pt; margin-bottom: 8pt; }");
        sheet.addRule("h2 { font-family: 'Serif'; font-size: 15pt; color: #E8ECF3; "
                + "margin-top: 16pt; margin-bottom: 5pt; }");
        sheet.addRule("h3 { font-family: 'Serif'; font-size: 13pt; color: #E8ECF3; "
                + "margin-top: 12pt; margin-bottom: 4pt; }");
        sheet.addRule("a { color: #2EE6C5; text-decoration: underline; }");
        sheet.addRule("code { font-family: 'Consolas'; font-size: 10pt; color: #63F2D8; }");
        sheet.addRule("pre { font-family: 'Consolas'; font-size: 9pt; color: #B9C1D0; "
                + "background-color: #0B0D12; margin-top: 6pt; margin-bottom: 10pt; }");
        sheet.addRule("li { margin-top: 3pt; margin-bottom: 3pt; }");
        sheet.addRule("blockquote { color: #8B94A7; font-style: italic; margin-left: 16pt; }");
        sheet.addRule("strong { color: #E8ECF3; }");
        kit.setStyleSheet(sheet);

        JEditorPane pane = new WrapEditor();
        pane.setEditorKit(kit);
        pane.setEditable(false);
        pane.setOpaque(true);
        pane.setBackground(Ui.BG_ELEV);
        pane.setForeground(Ui.TEXT_SOFT);
        pane.setBorder(new EmptyBorder(4, 6, 4, 6));
        pane.setText("<html><body>" + body + "</body></html>");
        pane.setCaretPosition(0);
        pane.addHyperlinkListener(event -> {
            if (event.getEventType() == HyperlinkEvent.EventType.ACTIVATED && event.getURL() != null) {
                Ui.openUri(event.getURL().toString());
            }
        });
        return pane;
    }

    /** Makes the rendered page wrap to the viewport instead of growing horizontally. */
    private static final class WrapEditor extends JEditorPane implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(visibleRect.height - 40, 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
