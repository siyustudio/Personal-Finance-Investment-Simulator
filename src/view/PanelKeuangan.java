package view;

import exception.SaldoTidakCukupException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.AkunKeuangan;
import model.JenisTransaksi;
import model.Pengguna;
import model.TingkatRisiko;
import model.Transaksi;
import service.FileStorageManager;

/**
 * Tab Keuangan Harian (UC-01 sampai UC-04) dengan desain kartu KPI modern bertema Putih-Biru Finansial.
 */
public class PanelKeuangan extends JPanel {

    private static final String[] KATEGORI_PEMASUKAN = {"Gaji", "Uang Saku", "Bonus"};
    private static final String[] KATEGORI_PENGELUARAN = {"Makan", "Transportasi", "Tagihan", "Hiburan"};

    private final Pengguna pengguna;
    private final FileStorageManager storageManager;
    private final Runnable onDataChanged;

    // Form Profil & Target
    private JTextField txtNamaAkun;
    private JComboBox<TingkatRisiko> cmbProfilRisiko;
    private JTextField txtSaldoAwal;
    private JTextField txtTargetTabungan;

    // KPI Ringkasan Keuangan
    private JLabel lblSaldoKas;
    private JLabel lblTotalPemasukan;
    private JLabel lblTotalPengeluaran;
    private JLabel lblProgresTarget;
    private JProgressBar progressTarget;

    // Form Input Transaksi
    private JComboBox<String> cmbJenisTransaksi;
    private JComboBox<String> cmbKategori;
    private JTextField txtNominal;
    private JTextField txtKeterangan;

    // Tabel Riwayat
    private DefaultTableModel modelTabelTransaksi;
    private JTable tblTransaksi;

    public PanelKeuangan(Pengguna pengguna, FileStorageManager storageManager, Runnable onDataChanged) {
        this.pengguna = pengguna;
        this.storageManager = storageManager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Baris 1: 4 Kartu KPI Ringkasan Keuangan + Progress Bar Target
        JPanel panelKpiWrapper = new JPanel(new BorderLayout(0, 8));
        panelKpiWrapper.setOpaque(false);
        panelKpiWrapper.add(buatBarisKpi(), BorderLayout.NORTH);
        panelKpiWrapper.add(buatBarProgresTarget(), BorderLayout.SOUTH);

        // Baris 2: Form Profil (kiri) & Form Input Transaksi (kanan)
        JPanel panelForm = new JPanel(new GridLayout(1, 2, 12, 12));
        panelForm.setOpaque(false);
        panelForm.add(buatPanelProfil());
        panelForm.add(buatPanelInputTransaksi());

        JPanel panelAtas = new JPanel(new BorderLayout(0, 12));
        panelAtas.setOpaque(false);
        panelAtas.add(panelKpiWrapper, BorderLayout.NORTH);
        panelAtas.add(panelForm, BorderLayout.CENTER);

        add(panelAtas, BorderLayout.NORTH);
        add(buatPanelRiwayatTransaksi(), BorderLayout.CENTER);

        perbaruiTampilan();
    }

    private JPanel buatBarisKpi() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);

        lblSaldoKas = new JLabel("Rp 0");
        lblTotalPemasukan = new JLabel("Rp 0");
        lblTotalPengeluaran = new JLabel("Rp 0");
        lblProgresTarget = new JLabel("0,0%");

        grid.add(UIStyle.createKpiCard("Saldo Kas Tersedia", lblSaldoKas, UIStyle.PRIMARY));
        grid.add(UIStyle.createKpiCard("Total Pemasukan", lblTotalPemasukan, UIStyle.SUCCESS));
        grid.add(UIStyle.createKpiCard("Total Pengeluaran", lblTotalPengeluaran, UIStyle.DANGER));
        grid.add(UIStyle.createKpiCard("Pencapaian Target", lblProgresTarget, UIStyle.ACCENT_SKY));
        return grid;
    }

    private JPanel buatBarProgresTarget() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(UIStyle.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JLabel lblJudul = UIStyle.createFieldLabel("Progres Target Tabungan:");
        progressTarget = new JProgressBar(0, 100);
        progressTarget.setStringPainted(true);
        progressTarget.setFont(UIStyle.FONT_LABEL);
        progressTarget.setForeground(UIStyle.PRIMARY);
        progressTarget.setBackground(new Color(226, 232, 240));
        progressTarget.setPreferredSize(new Dimension(300, 22));

        panel.add(lblJudul, BorderLayout.WEST);
        panel.add(progressTarget, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelProfil() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNamaAkun = new JTextField(16);
        UIStyle.styleTextField(txtNamaAkun);
        cmbProfilRisiko = new JComboBox<>(TingkatRisiko.values());
        UIStyle.styleComboBox(cmbProfilRisiko);
        txtSaldoAwal = new JTextField(16);
        UIStyle.styleTextField(txtSaldoAwal);
        txtTargetTabungan = new JTextField(16);
        UIStyle.styleTextField(txtTargetTabungan);
        JButton btnSimpanProfil = UIStyle.createPrimaryButton("Simpan Profil");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Nama Akun:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtNamaAkun, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Profil Risiko:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(cmbProfilRisiko, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Saldo Awal / Kas (Rp):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtSaldoAwal, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Target Tabungan (Rp):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtTargetTabungan, gbc);

        gbc.gridx = 1; gbc.gridy = 4; gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(8, 4, 0, 4);
        form.add(btnSimpanProfil, gbc);

        btnSimpanProfil.addActionListener(e -> aksiSimpanProfil());
        return UIStyle.createCard("Profil & Target Tabungan", form);
    }

    private JPanel buatPanelInputTransaksi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbJenisTransaksi = new JComboBox<>(new String[]{"Pemasukan", "Pengeluaran"});
        UIStyle.styleComboBox(cmbJenisTransaksi);
        cmbKategori = new JComboBox<>(KATEGORI_PEMASUKAN);
        UIStyle.styleComboBox(cmbKategori);
        txtNominal = new JTextField(16);
        UIStyle.styleTextField(txtNominal);
        txtKeterangan = new JTextField(16);
        UIStyle.styleTextField(txtKeterangan);
        JButton btnSimpanTransaksi = UIStyle.createPrimaryButton("Simpan Transaksi");

        cmbJenisTransaksi.addActionListener(e -> perbaruiDaftarKategori());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Jenis Transaksi:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(cmbJenisTransaksi, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Kategori:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(cmbKategori, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Nominal (Rp):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtNominal, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Keterangan:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtKeterangan, gbc);

        gbc.gridx = 1; gbc.gridy = 4; gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(8, 4, 0, 4);
        form.add(btnSimpanTransaksi, gbc);

        btnSimpanTransaksi.addActionListener(e -> aksiSimpanTransaksi());
        return UIStyle.createCard("Catat Transaksi Arus Kas", form);
    }

    private JPanel buatPanelRiwayatTransaksi() {
        String[] kolom = {"ID", "Tanggal", "Jenis", "Kategori", "Nominal", "Keterangan"};
        modelTabelTransaksi = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTransaksi = new JTable(modelTabelTransaksi);
        UIStyle.styleTable(tblTransaksi, new int[]{4}, 2);

        JScrollPane scrollPane = new JScrollPane(tblTransaksi);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setPreferredSize(new Dimension(840, 220));

        return UIStyle.createCard("Riwayat Transaksi", scrollPane);
    }

    private void perbaruiDaftarKategori() {
        String jenisDipilih = (String) cmbJenisTransaksi.getSelectedItem();
        if ("Pengeluaran".equals(jenisDipilih)) {
            cmbKategori.setModel(new DefaultComboBoxModel<>(KATEGORI_PENGELUARAN));
        } else {
            cmbKategori.setModel(new DefaultComboBoxModel<>(KATEGORI_PEMASUKAN));
        }
    }

    private double parseNominal(String teksNominal) {
        String bersih = teksNominal.trim().replace("Rp", "").replace(" ", "");
        return Double.parseDouble(bersih);
    }

    private void aksiSimpanProfil() {
        try {
            String nama = txtNamaAkun.getText();
            TingkatRisiko risiko = (TingkatRisiko) cmbProfilRisiko.getSelectedItem();
            double saldoBaru = parseNominal(txtSaldoAwal.getText());
            double targetBaru = parseNominal(txtTargetTabungan.getText());

            pengguna.setNama(nama);
            pengguna.setProfilRisikoUtama(risiko);
            pengguna.getAkun().setSaldoKas(saldoBaru);
            pengguna.getAkun().setTargetTabungan(targetBaru);

            simpanKeBerkas();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this,
                    "Profil dan target tabungan berhasil diperbarui.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Saldo awal dan target tabungan harus berupa angka yang valid.",
                    "Format Input Salah", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiSimpanTransaksi() {
        try {
            double nominal = parseNominal(txtNominal.getText());
            String jenis = (String) cmbJenisTransaksi.getSelectedItem();
            String kategori = (String) cmbKategori.getSelectedItem();
            String keterangan = txtKeterangan.getText();

            AkunKeuangan akun = pengguna.getAkun();
            if ("Pemasukan".equals(jenis)) {
                akun.catatPemasukan(kategori, nominal, keterangan);
            } else {
                akun.catatPengeluaran(kategori, nominal, keterangan);
            }

            txtNominal.setText("");
            txtKeterangan.setText("");
            simpanKeBerkas();
            onDataChanged.run();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Nominal harus berupa angka.",
                    "Format Input Salah", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Validasi Input", JOptionPane.WARNING_MESSAGE);
        } catch (SaldoTidakCukupException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage() + "\nTransaksi pengeluaran dibatalkan.",
                    "Saldo Tidak Mencukupi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpanKeBerkas() {
        try {
            storageManager.simpan(pengguna);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan data ke berkas CSV: " + ex.getMessage(),
                    "Kesalahan Penyimpanan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void perbaruiTampilan() {
        AkunKeuangan akun = pengguna.getAkun();

        txtNamaAkun.setText(pengguna.getNama());
        cmbProfilRisiko.setSelectedItem(pengguna.getProfilRisikoUtama());
        txtSaldoAwal.setText(String.format("%.0f", akun.getSaldoKas()));
        txtTargetTabungan.setText(String.format("%.0f", akun.getTargetTabungan()));

        lblSaldoKas.setText(formatRupiah(akun.getSaldoKas()));
        lblTotalPemasukan.setText(formatRupiah(akun.getTotalPemasukan()));
        lblTotalPengeluaran.setText(formatRupiah(akun.getTotalPengeluaran()));

        double progres = akun.getProgresTabungan();
        lblProgresTarget.setText(String.format("%.1f%%", progres));
        progressTarget.setValue((int) Math.round(progres));
        progressTarget.setString(String.format("%.1f%% dari target %s", progres, formatRupiah(akun.getTargetTabungan())));

        modelTabelTransaksi.setRowCount(0);
        for (Transaksi t : akun.getDaftarTransaksi()) {
            String jenisTeks = (t.getJenis() == JenisTransaksi.PEMASUKAN) ? "Pemasukan" : "Pengeluaran";
            modelTabelTransaksi.addRow(new Object[]{
                    t.getIdTransaksi(),
                    t.getTanggal().toString(),
                    jenisTeks,
                    t.getKategori(),
                    formatRupiah(t.getNominal()),
                    t.getKeterangan()
            });
        }
    }

    private String formatRupiah(double nilai) {
        return String.format("Rp %,.0f", nilai);
    }
}
