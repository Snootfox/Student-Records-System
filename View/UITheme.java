// color palette, styled components, table renderers.
package View;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class UITheme {

    // Shared Application Color Palette
    public static final Color NAVY_PRIMARY   = new Color(30, 58, 95);
    public static final Color NAVY_DARK      = new Color(20, 40, 68);
    public static final Color ACCENT_BLUE    = new Color(37, 99, 235);
    public static final Color BG_CANVAS      = new Color(241, 245, 249);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color BORDER_SUBTLE  = new Color(203, 213, 225);
    public static final Color TEXT_PRIMARY   = new Color(15, 23, 42);
    public static final Color TEXT_MUTED     = new Color(100, 116, 139);
    public static final Color EMERALD_BG     = new Color(220, 252, 231);
    public static final Color EMERALD_TEXT   = new Color(21, 128, 61);
    public static final Color CRIMSON_BG     = new Color(254, 226, 226);
    public static final Color CRIMSON_TEXT   = new Color(185, 28, 28);
    public static final Color GOLD_BG        = new Color(254, 249, 195);
    public static final Color GOLD_TEXT      = new Color(161, 98, 7);

    private static final int BUTTON_RADIUS = 8;

    public static JPanel createSidebarCard() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(265, 0));
        panel.setBackground(CARD_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        return panel;
    }

    public static GridBagConstraints createSidebarGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 0, 3, 0);
        return gbc;
    }

    public static void addSectionHeader(JPanel panel, GridBagConstraints gbc, int gridy, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(NAVY_PRIMARY);
        label.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                new EmptyBorder(2, 0, 3, 0)
        ));
        gbc.gridy = gridy;
        gbc.insets = new Insets(gridy == 0 ? 0 : 6, 0, 4, 0);
        panel.add(label, gbc);
        gbc.insets = new Insets(2, 0, 3, 0);
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(0, 28));
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(3, 8, 3, 8)
        ));
    }

    public static void styleComboBox(JComboBox<String> box) {
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setForeground(TEXT_PRIMARY);
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new Dimension(0, 28));
    }

    public static void styleCheckBox(JCheckBox checkBox) {
        checkBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        checkBox.setForeground(TEXT_PRIMARY);
        checkBox.setOpaque(false);
        checkBox.setFocusPainted(false);
    }

    private static JButton createRoundedButtonBase(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fill = getBackground();
                if (getModel().isPressed()) {
                    fill = fill.darker();
                } else if (getModel().isRollover()) {
                    fill = new Color(
                            Math.max(0, fill.getRed() - 12),
                            Math.max(0, fill.getGreen() - 12),
                            Math.max(0, fill.getBlue() - 12)
                    );
                }

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BUTTON_RADIUS, BUTTON_RADIUS);
                g2.dispose();

                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = createRoundedButtonBase(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setBorder(new EmptyBorder(6, 16, 6, 16));
        Dimension natural = btn.getPreferredSize();
        btn.setPreferredSize(new Dimension(Math.max(natural.width, 74), 32));
        return btn;
    }

    public static JButton createNavButton(String text) {
        JButton btn = createRoundedButtonBase(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(new EmptyBorder(7, 16, 7, 16));
        return btn;
    }

    public static void styleNavState(JButton btn, boolean isActive) {
        if (isActive) {
            btn.setBackground(NAVY_PRIMARY);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(241, 245, 249));
            btn.setForeground(TEXT_PRIMARY);
        }
        btn.repaint();
    }

    public static JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(NAVY_PRIMARY);
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE));

        return table;
    }

    public static void configureStandardColumnAlignment(JTable table, int[] centerCols) {
        DefaultTableCellRenderer standardRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSel) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    lbl.setForeground(TEXT_PRIMARY);
                }
                boolean isCentered = false;
                for (int c : centerCols) {
                    if (c == col) {
                        isCentered = true;
                        break;
                    }
                }
                lbl.setHorizontalAlignment(isCentered ? SwingConstants.CENTER : SwingConstants.LEFT);
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(standardRenderer);
        }
    }

    public static void applyRankBadgeRenderer(JTable table, int rankColIndex) {
        table.getColumnModel().getColumn(rankColIndex).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                int rankVal = val != null ? Integer.parseInt(val.toString()) : (row + 1);
                lbl.setText("#" + rankVal);

                if (!isSel) {
                    if (rankVal <= 3) {
                        lbl.setBackground(GOLD_BG);
                        lbl.setForeground(GOLD_TEXT);
                    } else {
                        lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                        lbl.setForeground(TEXT_PRIMARY);
                    }
                }
                return lbl;
            }
        });
    }

    public static void applyEligibilityStatusRenderer(JTable table, int statusColIndex) {
        table.getColumnModel().getColumn(statusColIndex).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String status = val != null ? val.toString() : "";

                if (!isSel) {
                    if ("Eligible".equalsIgnoreCase(status)) {
                        lbl.setBackground(EMERALD_BG);
                        lbl.setForeground(EMERALD_TEXT);
                    } else {
                        lbl.setBackground(CRIMSON_BG);
                        lbl.setForeground(CRIMSON_TEXT);
                    }
                }
                return lbl;
            }
        });
    }

    public static JScrollPane wrapTableInCard(JTable table, String headerTitle) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(6, 8, 6, 8),
                        headerTitle,
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13),
                        NAVY_PRIMARY
                )
        ));
        scrollPane.setBackground(CARD_BG);
        return scrollPane;
    }

    public static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        public PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(TEXT_MUTED);
                g2.setFont(getFont().deriveFont(Font.ITALIC));
                Insets insets = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, insets.left, y);
                g2.dispose();
            }
        }
    }
}
