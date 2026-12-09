package com.beautysalon.client.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/** Shared dark theme for the Beauty Salon Swing application. */
public final class DarkTheme {

    public static final Color BACKGROUND = new Color(24, 22, 28);
    public static final Color SURFACE = new Color(33, 30, 37);
    public static final Color CARD = new Color(41, 37, 45);
    public static final Color CARD_ALT = new Color(46, 41, 50);
    public static final Color INPUT = new Color(29, 27, 33);
    public static final Color BORDER = new Color(68, 60, 70);

    // Keep the original pink accent color.
    public static final Color ACCENT = new Color(173, 120, 137);
    public static final Color ACCENT_HOVER = new Color(190, 139, 155);
    public static final Color ACCENT_PRESSED = new Color(145, 96, 113);
    public static final Color ACCENT_DARK = new Color(82, 54, 66);

    public static final Color TEXT = new Color(244, 237, 241);
    public static final Color MUTED = new Color(177, 165, 174);
    public static final Color SUBTLE = new Color(135, 125, 135);
    public static final Color SUCCESS = new Color(125, 194, 157);
    public static final Color SUCCESS_BG = new Color(39, 67, 55);
    public static final Color DANGER = new Color(224, 145, 158);
    public static final Color DANGER_BG = new Color(75, 43, 53);

    private static boolean installed;

    private DarkTheme() {
    }

    public static void install() {
        if (installed) {
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Keep the current look and feel if the platform theme cannot be changed.
        }

        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.background", CARD);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("TextField.background", INPUT);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", ACCENT_HOVER);
        UIManager.put("PasswordField.background", INPUT);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("PasswordField.caretForeground", ACCENT_HOVER);
        UIManager.put("TextArea.background", INPUT);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("ComboBox.background", INPUT);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("List.background", CARD);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("ScrollPane.background", CARD);
        UIManager.put("Viewport.background", CARD);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.buttonAreaBackground", SURFACE);
        UIManager.put("OptionPane.foreground", TEXT);
        UIManager.put("TabbedPane.background", BACKGROUND);
        UIManager.put("TabbedPane.foreground", TEXT);
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.selectionBackground", ACCENT_DARK);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.background", SURFACE);
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("ToolTip.background", CARD_ALT);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", new LineBorder(BORDER, 1, true));

        installed = true;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(INPUT);
        field.setCaretColor(ACCENT_HOVER);
        field.setSelectionColor(ACCENT_DARK);
        field.setSelectedTextColor(TEXT);
        field.setOpaque(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(9, 12, 9, 12)
        ));
    }

    public static void stylePasswordField(JPasswordField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(INPUT);
        field.setCaretColor(ACCENT_HOVER);
        field.setSelectionColor(ACCENT_DARK);
        field.setSelectedTextColor(TEXT);
        field.setOpaque(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(9, 12, 9, 12)
        ));
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        comboBox.setForeground(TEXT);
        comboBox.setBackground(INPUT);
        comboBox.setBorder(new LineBorder(BORDER, 1, true));
        comboBox.setFocusable(true);
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );
                setOpaque(true);
                setFont(new Font("SansSerif", Font.PLAIN, 13));
                setForeground(isSelected ? TEXT : TEXT);
                setBackground(isSelected ? ACCENT_DARK : CARD);
                setBorder(new EmptyBorder(6, 9, 6, 9));
                return this;
            }
        });
    }

    public static void styleLabel(JLabel label) {
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
    }

    public static void styleTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setSelectionBackground(ACCENT_DARK);
        table.setSelectionForeground(TEXT);
        table.setGridColor(BORDER);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(44);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setOpaque(true);

        table.setDefaultRenderer(Object.class, new DarkTableCellRenderer());

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 46));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DarkHeaderRenderer());
        header.setBackground(SURFACE);
        header.setForeground(MUTED);
    }

    public static void styleTabbedPane(JTabbedPane tabs) {
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setForeground(TEXT);
        tabs.setBackground(BACKGROUND);
        tabs.setOpaque(false);
        tabs.setBorder(new EmptyBorder(5, 0, 0, 0));
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void paintTabBackground(
                    Graphics graphics, int tabPlacement, int tabIndex,
                    int x, int y, int w, int h, boolean isSelected) {

                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected ? ACCENT : CARD);
                g2.fillRoundRect(x + 3, y + 3, w - 6, h - 5, 15, 15);
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(
                    Graphics graphics, int tabPlacement, int tabIndex,
                    int x, int y, int w, int h, boolean isSelected) {
                // No default square border; the rounded background is enough.
            }

            @Override
            protected void paintContentBorder(
                    Graphics graphics, int tabPlacement, int selectedIndex) {
                // The content panel draws its own rounded card.
            }

            @Override
            protected void paintText(
                    Graphics graphics, int tabPlacement, Font font,
                    FontMetrics metrics, int tabIndex, String title,
                    Rectangle textRect, boolean isSelected) {

                graphics.setColor(isSelected ? Color.WHITE : MUTED);
                super.paintText(graphics, tabPlacement, font, metrics,
                        tabIndex, title, textRect, isSelected);
            }

            @Override
            protected Insets getTabInsets(int tabPlacement, int tabIndex) {
                return new Insets(11, 17, 11, 17);
            }

            @Override
            protected Insets getContentBorderInsets(int tabPlacement) {
                return new Insets(8, 0, 0, 0);
            }
        });
    }

    public enum ButtonStyle {
        PRIMARY,
        SECONDARY,
        DANGER,
        GHOST
    }

    public static class RoundedButton extends JButton {
        private final ButtonStyle style;

        public RoundedButton(String text, ButtonStyle style) {
            super(text);
            this.style = style;
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setForeground(style == ButtonStyle.GHOST ? TEXT : Color.WHITE);
            setBorder(new EmptyBorder(10, 17, 10, 17));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(0, 0, 0, 0));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = switch (style) {
                case PRIMARY -> ACCENT;
                case SECONDARY -> CARD_ALT;
                case DANGER -> DANGER_BG;
                case GHOST -> SURFACE;
            };

            if (!isEnabled()) {
                fill = BORDER;
            } else if (getModel().isPressed()) {
                fill = style == ButtonStyle.PRIMARY
                        ? ACCENT_PRESSED : fill.darker();
            } else if (getModel().isRollover()) {
                fill = style == ButtonStyle.PRIMARY
                        ? ACCENT_HOVER : fill.brighter();
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

            if (style == ButtonStyle.GHOST) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1,
                        getHeight() - 1, 18, 18);
            }

            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class RoundedPanel extends JPanel {
        private final Color fill;
        private final Color outline;
        private final int radius;

        public RoundedPanel(Color fill, Color outline, int radius) {
            this.fill = fill;
            this.outline = outline;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1,
                    getHeight() - 1, radius, radius);
            if (outline != null) {
                g2.setColor(outline);
                g2.drawRoundRect(0, 0, getWidth() - 1,
                        getHeight() - 1, radius, radius);
            }
            g2.dispose();
        }
    }

    private static class DarkTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
            );
            setOpaque(true);
            setForeground(TEXT);
            setBackground(isSelected
                    ? ACCENT_DARK
                    : (row % 2 == 0 ? CARD : CARD_ALT));
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setHorizontalAlignment(value instanceof Number
                    ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return this;
        }
    }

    private static class DarkHeaderRenderer extends DefaultTableCellRenderer {
        DarkHeaderRenderer() {
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
            );
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setForeground(MUTED);
            setBackground(SURFACE);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            return this;
        }
    }

    public static class StatusCellRenderer extends DefaultTableCellRenderer {
        private Color pillColor;
        private Color pillTextColor;

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            String text = value == null ? "" : value.toString();
            super.getTableCellRendererComponent(
                    table, text, isSelected, hasFocus, row, column
            );
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(false);
            setBorder(new EmptyBorder(0, 7, 0, 7));

            boolean positive = text.equalsIgnoreCase("Да")
                    || text.equalsIgnoreCase("Свободно")
                    || text.equalsIgnoreCase("Активна")
                    || text.equalsIgnoreCase("Активен")
                    || text.equalsIgnoreCase("true");

            pillColor = positive ? SUCCESS_BG : DANGER_BG;
            pillTextColor = positive ? SUCCESS : DANGER;
            setForeground(pillTextColor);
            return this;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int pillWidth = Math.min(getWidth() - 16,
                    getFontMetrics(getFont()).stringWidth(getText()) + 26);
            int pillHeight = Math.min(26, getHeight() - 10);
            int x = (getWidth() - pillWidth) / 2;
            int y = (getHeight() - pillHeight) / 2;
            g2.setColor(pillColor == null ? CARD_ALT : pillColor);
            g2.fillRoundRect(x, y, pillWidth, pillHeight, 18, 18);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }
}
