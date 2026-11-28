package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Kelas utilitas styling antarmuka Java Swing bertema Putih-Biru Finansial.
 * Murni menggunakan pustaka Java Swing bawaan tanpa dependensi eksternal.
 */
public final class UIStyle {

    // Palet warna Putih-Biru Finansial
    public static final Color BG_APP = new Color(241, 245, 249);          // #F1F5F9
    public static final Color BG_CARD = Color.WHITE;                       // #FFFFFF
    public static final Color BG_HEADER = new Color(15, 41, 66);          // #0F2942
    public static final Color BORDER_SUBTLE = new Color(216, 226, 238);   // #D8E2EE
    public static final Color BORDER_INPUT = new Color(203, 213, 225);    // #CBD5E1

    public static final Color PRIMARY = new Color(29, 78, 216);           // #1D4ED8
    public static final Color PRIMARY_HOVER = new Color(30, 64, 175);     // #1E40AF
    public static final Color ACCENT_SKY = new Color(2, 132, 199);        // #0284C7
    public static final Color SUCCESS = new Color(4, 120, 87);            // #047857
    public static final Color DANGER = new Color(220, 38, 38);            // #DC2626
    public static final Color DANGER_HOVER = new Color(185, 28, 28);      // #B91C1C

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);       // #0F172A
    public static final Color TEXT_MUTED = new Color(100, 116, 139);      // #64748B
    public static final Color TABLE_STRIPE = new Color(248, 250, 252);    // #F8FAFC
    public static final Color TABLE_SELECT = new Color(219, 234, 254);    // #DBEAFE

    // Tipografi
    private static final String FONT_FAMILY = "SansSerif";
    public static final Font FONT_HEADER_TITLE = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_HEADER_SUB = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_KPI_LABEL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_KPI_VALUE = new Font(FONT_FAMILY, Font.BOLD, 17);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_LABEL = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_TABLE_HEADER = new Font(FONT_FAMILY, Font.BOLD, 12);

    private UIStyle() {
    }

    /**
     * Membuat panel kartu putih dengan judul seksi berwarna biru gelap dan border halus.
     */
    public static JPanel createCard(String title, Component content) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(12, 14, 14, 14)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_SECTION);
        lblTitle.setForeground(BG_HEADER);
        lblTitle.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(0, 0, 6, 0)));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /**
     * Membuat kartu metrik (KPI Card) dengan garis aksen warna di sisi kiri.
     */
    public static JPanel createKpiCard(String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(BG_CARD);
        Border outer = BorderFactory.createLineBorder(BORDER_SUBTLE, 1);
        Border leftAccent = BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor);
        Border padding = BorderFactory.createEmptyBorder(10, 12, 10, 12);
        card.setBorder(BorderFactory.createCompoundBorder(
                outer, BorderFactory.createCompoundBorder(leftAccent, padding)));

        JLabel lblCaption = new JLabel(label);
        lblCaption.setFont(FONT_KPI_LABEL);
        lblCaption.setForeground(TEXT_MUTED);

        valueLabel.setFont(FONT_KPI_VALUE);
        valueLabel.setForeground(accentColor);

        card.add(lblCaption, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public static JButton createPrimaryButton(String text) {
        return createRoundedButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return createRoundedButton(text, DANGER, DANGER_HOVER, Color.WHITE);
    }

    public static JButton createHeaderResetButton(String text) {
        return createRoundedButton(text, new Color(185, 28, 28), new Color(153, 27, 27), Color.WHITE);
    }

    private static JButton createRoundedButton(String text, Color baseBg, Color hoverBg, Color fg) {
        JButton button = new JButton(text) {
            private Color currentBg = baseBg;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        currentBg = hoverBg;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        currentBg = baseBg;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(currentBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BUTTON);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return button;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    /**
     * Menerapkan gaya tabel modern: header biru gelap, zebra striping, dan perataan kolom.
     */
    public static void styleTable(JTable table, int[] rightAlignedCols, int coloredStatusCol) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(TABLE_SELECT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_HEADER);
        header.setBackground(BG_HEADER);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setBackground(BG_HEADER);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_TABLE_HEADER);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setHorizontalAlignment(isRightAligned(col, rightAlignedCols)
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSel) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_STRIPE);
                }
                lbl.setHorizontalAlignment(isRightAligned(col, rightAlignedCols)
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);

                String teks = (val == null) ? "" : val.toString();
                if (col == coloredStatusCol) {
                    lbl.setFont(FONT_LABEL);
                    if (teks.startsWith("Rp +") || "Pemasukan".equalsIgnoreCase(teks)) {
                        lbl.setForeground(SUCCESS);
                    } else if (teks.startsWith("Rp -") || "Pengeluaran".equalsIgnoreCase(teks)) {
                        lbl.setForeground(DANGER);
                    } else {
                        lbl.setForeground(TEXT_PRIMARY);
                    }
                } else {
                    lbl.setFont(FONT_BODY);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    private static boolean isRightAligned(int col, int[] rightAlignedCols) {
        if (rightAlignedCols == null) {
            return false;
        }
        for (int c : rightAlignedCols) {
            if (c == col) {
                return true;
            }
        }
        return false;
    }
}
