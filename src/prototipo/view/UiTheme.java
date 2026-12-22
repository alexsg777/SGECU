package prototipo.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;

public final class UiTheme {

    public static final Color BACKGROUND = new Color(239, 240, 242);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(221, 225, 231);
    public static final Color TEXT = new Color(35, 45, 58);
    public static final Color MUTED = new Color(117, 128, 143);
    public static final Color PRIMARY = new Color(45, 58, 76);
    public static final Color PRIMARY_DARK = new Color(25, 31, 40);
    public static final Color SELECTED = new Color(244, 246, 248);
    public static final Color BADGE = new Color(232, 236, 241);

    public static final Color TABLE_SELECTED_BG = new Color(225, 240, 255);
    public static final Color TABLE_SELECTED_FG = new Color(15, 23, 42);

    public static final Color TABLE_HEADER_BG = new Color(222, 233, 245);
    public static final Color TABLE_HEADER_FG = new Color(20, 35, 55);
    public static final Color TABLE_HEADER_BORDER = new Color(175, 198, 222);

    public static final Color TABLE_ROW_ALT = new Color(245, 248, 252);
    public static final Color TABLE_GRID = new Color(220, 226, 235);

    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font BASE = new Font(FONT_FAMILY, Font.PLAIN, 15);
    public static final Font SMALL = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font MEDIUM_BOLD = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);

    public static final int RADIUS = 14;
    public static final int RADIUS_PILL = 999;

    public static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    public static final Color TEXT_SECONDARY = new Color(108, 117, 125);
    public static final Color TEXT_MUTED = new Color(173, 181, 189);

    private UiTheme() {
    }

    public static Border padded(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    public static Border panelBorder() {
        return roundedBorder(BORDER, RADIUS, 14, 14, 14, 14);
    }

    public static Border fieldBorder() {
        return roundedBorder(BORDER, RADIUS, 8, 12, 8, 12);
    }

    public static Border roundedBorder(Color color, int radius, int top, int left, int bottom, int right) {
        return new RoundedBorder(color, radius, top, left, bottom, right);
    }

    public static class RoundedBorder extends AbstractBorder {

        private final Color color;
        private final int radius;
        private final Insets insets;

        public RoundedBorder(Color color, int radius, int top, int left, int bottom, int right) {
            this.color = color;
            this.radius = radius;
            this.insets = new Insets(top, left, bottom, right);
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            if (color == null) {
                return;
            }
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2d.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return (Insets) insets.clone();
        }

        @Override
        public Insets getBorderInsets(Component c, Insets ins) {
            ins.top = insets.top;
            ins.left = insets.left;
            ins.bottom = insets.bottom;
            ins.right = insets.right;
            return ins;
        }
    }

    static class BODY {

        static Font deriveFont(int PLAIN, float f) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        public BODY() {
        }
    }
}