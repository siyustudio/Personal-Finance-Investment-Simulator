package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Collections;
import java.util.List;
import javax.swing.JPanel;
import model.AsetInvestasi;

/**
 * Komponen grafik batang (Grouped Bar Chart) berbasis Java2D untuk membandingkan
 * Modal Awal vs. Nilai Saat Ini pada setiap aset aktif di portofolio.
 * Murni menggunakan Java AWT/Swing bawaan tanpa pustaka eksternal.
 */
public class PanelGrafikPortofolio extends JPanel {

    private List<AsetInvestasi> daftarAset = Collections.emptyList();

    private static final Color COLOR_MODAL = new Color(147, 197, 253);      // Biru muda (#93C5FD)
    private static final Color COLOR_NILAI_NAIK = new Color(29, 78, 216);   // Biru finansial (#1D4ED8)
    private static final Color COLOR_NILAI_UNTUNG = new Color(4, 120, 87);  // Hijau (#047857)
    private static final Color COLOR_NILAI_RUGI = new Color(220, 38, 38);   // Merah (#DC2626)
    private static final Color COLOR_GRID = new Color(226, 232, 240);       // Abu-abu halus

    public PanelGrafikPortofolio() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(380, 240));
    }

    public void setDaftarAset(List<AsetInvestasi> daftarAset) {
        this.daftarAset = (daftarAset == null) ? Collections.emptyList() : daftarAset;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (daftarAset.isEmpty()) {
            gambarStateKosong(g2, w, h);
            g2.dispose();
            return;
        }

        int padLeft = 68;
        int padRight = 16;
        int padTop = 34;
        int padBottom = 46;

        int chartW = Math.max(100, w - padLeft - padRight);
        int chartH = Math.max(80, h - padTop - padBottom);

        // Gambar legenda di bagian atas
        gambarLegenda(g2, padLeft, 16);

        // Cari nilai maksimum untuk skala sumbu Y
        double maxVal = 0.0;
        for (AsetInvestasi a : daftarAset) {
            maxVal = Math.max(maxVal, Math.max(a.getModalAwal(), a.getNilaiSekarang()));
        }
        if (maxVal <= 0.0) {
            maxVal = 1_000_000.0;
        }
        double scaleMax = maxVal * 1.18;

        // Gambar garis bantu horizontal (4 tingkat) dan label sumbu Y
        int jumlahGaris = 4;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        FontMetrics fmY = g2.getFontMetrics();
        for (int i = 0; i <= jumlahGaris; i++) {
            int y = padTop + chartH - (int) Math.round((chartH * i) / (double) jumlahGaris);
            g2.setColor(COLOR_GRID);
            g2.drawLine(padLeft, y, padLeft + chartW, y);

            double nilaiGrid = (scaleMax * i) / jumlahGaris;
            String labelY = formatRingkas(nilaiGrid);
            g2.setColor(UIStyle.TEXT_MUTED);
            g2.drawString(labelY, padLeft - fmY.stringWidth(labelY) - 8, y + 4);
        }

        // Garis sumbu dasar (X-axis)
        g2.setColor(new Color(148, 163, 184));
        g2.drawLine(padLeft, padTop + chartH, padLeft + chartW, padTop + chartH);

        // Gambar pasangan batang (Modal Awal vs Nilai Saat Ini) untuk tiap aset
        int n = daftarAset.size();
        double groupW = (double) chartW / n;
        int barW = Math.max(12, Math.min(34, (int) (groupW * 0.32)));
        int gapAntarBatang = Math.max(3, Math.min(8, barW / 4));

        Font fontLabelX = new Font("SansSerif", Font.BOLD, 10);
        Font fontNilaiBar = new Font("SansSerif", Font.PLAIN, 9);

        for (int i = 0; i < n; i++) {
            AsetInvestasi aset = daftarAset.get(i);
            int centerX = padLeft + (int) Math.round((i + 0.5) * groupW);
            int totalGroupBarW = (barW * 2) + gapAntarBatang;
            int xModal = centerX - (totalGroupBarW / 2);
            int xNilai = xModal + barW + gapAntarBatang;

            int hModal = (int) Math.round((aset.getModalAwal() / scaleMax) * chartH);
            int hNilai = (int) Math.round((aset.getNilaiSekarang() / scaleMax) * chartH);
            int yModal = padTop + chartH - hModal;
            int yNilai = padTop + chartH - hNilai;

            // Batang Modal Awal
            g2.setColor(COLOR_MODAL);
            g2.fillRoundRect(xModal, yModal, barW, hModal, 5, 5);

            // Batang Nilai Saat Ini (warna dinamis: hijau untung, merah rugi, biru tetap)
            double selisih = aset.getKeuntungan();
            Color warnaNilai = (selisih > 0.5) ? COLOR_NILAI_UNTUNG
                    : (selisih < -0.5) ? COLOR_NILAI_RUGI : COLOR_NILAI_NAIK;
            g2.setColor(warnaNilai);
            g2.fillRoundRect(xNilai, yNilai, barW, hNilai, 5, 5);

            // Label nilai ringkas di atas batang Nilai Saat Ini
            g2.setFont(fontNilaiBar);
            g2.setColor(warnaNilai);
            String teksNilai = formatRingkas(aset.getNilaiSekarang());
            FontMetrics fmVal = g2.getFontMetrics();
            g2.drawString(teksNilai, xNilai + (barW - fmVal.stringWidth(teksNilai)) / 2, Math.max(padTop + 10, yNilai - 4));

            // Label nama aset & ID di bawah sumbu X
            g2.setFont(fontLabelX);
            FontMetrics fmX = g2.getFontMetrics();
            String namaPendek = potongTeks(aset.getNamaAset(), 12);
            g2.setColor(UIStyle.TEXT_PRIMARY);
            g2.drawString(namaPendek, centerX - fmX.stringWidth(namaPendek) / 2, padTop + chartH + 16);

            g2.setFont(fontNilaiBar);
            FontMetrics fmId = g2.getFontMetrics();
            String subLabel = aset.getIdAset();
            g2.setColor(UIStyle.TEXT_MUTED);
            g2.drawString(subLabel, centerX - fmId.stringWidth(subLabel) / 2, padTop + chartH + 30);
        }

        g2.dispose();
    }

    private void gambarLegenda(Graphics2D g2, int xStart, int yBase) {
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        int x = xStart;

        x = gambarItemLegenda(g2, x, yBase, COLOR_MODAL, "Modal Awal");
        x = gambarItemLegenda(g2, x + 12, yBase, COLOR_NILAI_UNTUNG, "Nilai (Untung)");
        x = gambarItemLegenda(g2, x + 12, yBase, COLOR_NILAI_RUGI, "Nilai (Rugi)");
        gambarItemLegenda(g2, x + 12, yBase, COLOR_NILAI_NAIK, "Tetap");
    }

    private int gambarItemLegenda(Graphics2D g2, int x, int yBase, Color color, String label) {
        g2.setColor(color);
        g2.fillRoundRect(x, yBase - 8, 10, 10, 3, 3);
        g2.setColor(UIStyle.TEXT_MUTED);
        g2.drawString(label, x + 14, yBase);
        return x + 14 + g2.getFontMetrics().stringWidth(label);
    }

    private void gambarStateKosong(Graphics2D g2, int w, int h) {
        g2.setFont(UIStyle.FONT_BODY);
        g2.setColor(UIStyle.TEXT_MUTED);
        String msg1 = "Belum ada aset di portofolio.";
        String msg2 = "Beli aset untuk melihat grafik Modal vs. Nilai Saat Ini.";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(msg1, (w - fm.stringWidth(msg1)) / 2, (h / 2) - 8);
        g2.drawString(msg2, (w - fm.stringWidth(msg2)) / 2, (h / 2) + 12);
    }

    private String formatRingkas(double nilai) {
        if (nilai >= 1_000_000_000.0) {
            return String.format("%.1f M", nilai / 1_000_000_000.0);
        } else if (nilai >= 1_000_000.0) {
            return String.format("%.2f jt", nilai / 1_000_000.0);
        } else if (nilai >= 1_000.0) {
            return String.format("%.0f rb", nilai / 1_000.0);
        }
        return String.format("%.0f", nilai);
    }

    private String potongTeks(String teks, int maks) {
        if (teks == null) {
            return "";
        }
        if (teks.length() <= maks) {
            return teks;
        }
        return teks.substring(0, maks - 1) + "…";
    }
}
