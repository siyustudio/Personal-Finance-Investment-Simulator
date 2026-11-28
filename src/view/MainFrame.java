package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.Collections;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import model.AkunKeuangan;
import model.Pengguna;
import model.TingkatRisiko;
import service.FileStorageManager;

/**
 * Jendela utama aplikasi Personal Finance and Investment Simulator (Tema D16).
 * Menampilkan header modern bertema Putih-Biru Finansial, tombol Reset Data
 * (memanfaatkan method OOD AkunKeuangan.pulihkanData), serta dua tab utama.
 */
public class MainFrame extends JFrame {

    private final FileStorageManager storageManager;
    private final Pengguna pengguna;
    private final PanelKeuangan panelKeuangan;
    private final PanelPortofolio panelPortofolio;
    private JLabel lblInfoPengguna;

    public MainFrame() {
        this("data");
    }

    public MainFrame(String folderData) {
        super("Personal Finance and Investment Simulator (Tema D16)");
        this.storageManager = new FileStorageManager(folderData);
        this.pengguna = muatDataAwal();

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(940, 720));
        setSize(1120, 780);
        setLocationRelativeTo(null);

        Runnable sinkronisasiTampilan = this::perbaruiSemuaTab;
        this.panelKeuangan = new PanelKeuangan(pengguna, storageManager, sinkronisasiTampilan);
        this.panelPortofolio = new PanelPortofolio(pengguna, storageManager, sinkronisasiTampilan);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_APP);
        root.add(buatHeader(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIStyle.FONT_SECTION);
        tabbedPane.setBackground(UIStyle.BG_APP);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        tabbedPane.addTab("  Keuangan Harian  ", panelKeuangan);
        tabbedPane.addTab("  Portofolio & Simulasi  ", panelPortofolio);

        root.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(root);

        perbaruiHeader();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                simpanSaatKeluar();
                dispose();
                System.exit(0);
            }
        });
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(UIStyle.BG_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel panelKiri = new JPanel(new BorderLayout(0, 2));
        panelKiri.setOpaque(false);

        JLabel lblJudul = new JLabel("Personal Finance & Investment Simulator");
        lblJudul.setFont(UIStyle.FONT_HEADER_TITLE);
        lblJudul.setForeground(Color.WHITE);

        lblInfoPengguna = new JLabel();
        lblInfoPengguna.setFont(UIStyle.FONT_HEADER_SUB);
        lblInfoPengguna.setForeground(new Color(191, 219, 254));

        panelKiri.add(lblJudul, BorderLayout.NORTH);
        panelKiri.add(lblInfoPengguna, BorderLayout.SOUTH);

        JPanel panelKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        panelKanan.setOpaque(false);

        JButton btnReset = UIStyle.createHeaderResetButton("Reset Data");
        btnReset.setToolTipText("Kosongkan seluruh transaksi, portofolio, dan saldo kas ke kondisi awal");
        btnReset.addActionListener(e -> aksiResetData());
        panelKanan.add(btnReset);

        header.add(panelKiri, BorderLayout.WEST);
        header.add(panelKanan, BorderLayout.EAST);
        return header;
    }

    private void perbaruiHeader() {
        if (lblInfoPengguna != null) {
            lblInfoPengguna.setText(String.format(
                    "Tema D16  •  Akun: %s  •  Profil Risiko: %s",
                    pengguna.getNama(), pengguna.getProfilRisikoUtama().name()));
        }
    }

    /**
     * Mereset seluruh data akun ke kondisi awal menggunakan method OOD AkunKeuangan.pulihkanData(...)
     * lalu menimpa ketiga berkas CSV melalui FileStorageManager.simpan(...).
     */
    private void aksiResetData() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Seluruh riwayat transaksi, portofolio aset, dan saldo kas akan direset ke kondisi awal.\n"
                        + "Apakah Anda yakin ingin melanjutkan?",
                "Konfirmasi Reset Data",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        pengguna.setNama("Pengguna");
        pengguna.setProfilRisikoUtama(TingkatRisiko.MENENGAH);
        pengguna.getAkun().pulihkanData(0.0, 10_000_000.0, Collections.emptyList(), Collections.emptyList());

        try {
            storageManager.simpan(pengguna);
            perbaruiSemuaTab();
            JOptionPane.showMessageDialog(this,
                    "Seluruh data berhasil direset ke kondisi awal.",
                    "Reset Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Data di memori telah direset, namun gagal memperbarui berkas CSV: " + ex.getMessage(),
                    "Peringatan Penyimpanan", JOptionPane.WARNING_MESSAGE);
            perbaruiSemuaTab();
        }
    }

    private Pengguna muatDataAwal() {
        try {
            return storageManager.muat();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Gagal memuat data sebelumnya (" + ex.getMessage() + "). Aplikasi dimulai dengan data baru.",
                    "Peringatan Pemuatan Data", JOptionPane.WARNING_MESSAGE);
            return new Pengguna("Pengguna", TingkatRisiko.MENENGAH, new AkunKeuangan(0.0, 10_000_000.0));
        }
    }

    private void perbaruiSemuaTab() {
        perbaruiHeader();
        panelKeuangan.perbaruiTampilan();
        panelPortofolio.perbaruiTampilan();
    }

    private void simpanSaatKeluar() {
        try {
            storageManager.simpan(pengguna);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan data saat menutup aplikasi: " + ex.getMessage(),
                    "Kesalahan Penyimpanan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan Look and Feel bawaan bila sistem tidak tersedia
        }
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
