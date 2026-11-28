package view;

import exception.SaldoTidakCukupException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.NoSuchElementException;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.AkunKeuangan;
import model.AsetInvestasi;
import model.Deposito;
import model.Pengguna;
import model.ReksaDana;
import model.Saham;
import model.SkenarioPasar;
import service.FileStorageManager;

/**
 * Tab Portofolio dan Simulasi Investasi (UC-05 sampai UC-07)
 * dengan desain modern bertema Putih-Biru Finansial serta grafik perbandingan Modal vs. Nilai Saat Ini.
 */
public class PanelPortofolio extends JPanel {

    private final Pengguna pengguna;
    private final FileStorageManager storageManager;
    private final Runnable onDataChanged;

    // Form Beli Aset
    private JComboBox<String> cmbJenisInstrumen;
    private JTextField txtNamaAset;
    private JTextField txtNominalModal;
    private JLabel lblAtributKhusus;
    private JTextField txtAtributKhusus;

    // Tabel Portofolio & Grafik
    private DefaultTableModel modelTabelPortofolio;
    private JTable tblPortofolio;
    private PanelGrafikPortofolio panelGrafik;

    // Simulasi Pasar
    private JRadioButton rbBullish;
    private JRadioButton rbStagnan;
    private JRadioButton rbBearish;
    private JTextField txtDurasiBulan;

    // KPI Ringkasan Portofolio
    private JLabel lblTotalNilaiPortofolio;
    private JLabel lblTotalUntungRugi;
    private JLabel lblSaldoKas;

    public PanelPortofolio(Pengguna pengguna, FileStorageManager storageManager, Runnable onDataChanged) {
        this.pengguna = pengguna;
        this.storageManager = storageManager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Baris 1: 3 Kartu KPI Portofolio
        JPanel panelKpi = buatBarisKpiPortofolio();

        // Baris 2: Form Beli Aset (kiri) & Kontrol Simulasi Pasar (kanan)
        JPanel panelForm = new JPanel(new GridLayout(1, 2, 12, 12));
        panelForm.setOpaque(false);
        panelForm.add(buatPanelBeliAset());
        panelForm.add(buatPanelSimulasi());

        JPanel panelAtas = new JPanel(new BorderLayout(0, 12));
        panelAtas.setOpaque(false);
        panelAtas.add(panelKpi, BorderLayout.NORTH);
        panelAtas.add(panelForm, BorderLayout.CENTER);

        // Baris 3: SplitPane Tabel Portofolio (kiri) + Grafik Modal vs Nilai Saat Ini (kanan)
        panelGrafik = new PanelGrafikPortofolio();
        JPanel kartuGrafik = UIStyle.createCard("Grafik Modal vs. Nilai Saat Ini", panelGrafik);

        JSplitPane splitTengah = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buatPanelPortofolioAktif(),
                kartuGrafik);
        splitTengah.setResizeWeight(0.60);
        splitTengah.setDividerSize(8);
        splitTengah.setBorder(null);
        splitTengah.setOpaque(false);

        add(panelAtas, BorderLayout.NORTH);
        add(splitTengah, BorderLayout.CENTER);

        perbaruiLabelAtributKhusus();
        perbaruiTampilan();
    }

    private JPanel buatBarisKpiPortofolio() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 12, 0));
        grid.setOpaque(false);

        lblTotalNilaiPortofolio = new JLabel("Rp 0");
        lblTotalUntungRugi = new JLabel("Rp 0");
        lblSaldoKas = new JLabel("Rp 0");

        grid.add(UIStyle.createKpiCard("Total Nilai Portofolio", lblTotalNilaiPortofolio, UIStyle.PRIMARY));
        grid.add(UIStyle.createKpiCard("Total Untung / Rugi", lblTotalUntungRugi, UIStyle.ACCENT_SKY));
        grid.add(UIStyle.createKpiCard("Saldo Kas Tersedia", lblSaldoKas, UIStyle.SUCCESS));
        return grid;
    }

    private JPanel buatPanelBeliAset() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbJenisInstrumen = new JComboBox<>(new String[]{"Deposito", "Reksa Dana", "Saham"});
        UIStyle.styleComboBox(cmbJenisInstrumen);
        txtNamaAset = new JTextField(16);
        UIStyle.styleTextField(txtNamaAset);
        txtNominalModal = new JTextField(16);
        UIStyle.styleTextField(txtNominalModal);
        lblAtributKhusus = UIStyle.createFieldLabel("Bunga Tahunan (%):");
        txtAtributKhusus = new JTextField(16);
        UIStyle.styleTextField(txtAtributKhusus);
        JButton btnBeliAset = UIStyle.createPrimaryButton("Beli Aset");

        cmbJenisInstrumen.addActionListener(e -> perbaruiLabelAtributKhusus());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Jenis Instrumen:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(cmbJenisInstrumen, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Nama Aset:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtNamaAset, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Nominal Modal (Rp):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtNominalModal, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        form.add(lblAtributKhusus, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtAtributKhusus, gbc);

        gbc.gridx = 1; gbc.gridy = 4; gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(8, 4, 0, 4);
        form.add(btnBeliAset, gbc);

        btnBeliAset.addActionListener(e -> aksiBeliAset());
        return UIStyle.createCard("Beli Aset Investasi", form);
    }

    private JPanel buatPanelSimulasi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        rbBullish = new JRadioButton("Bullish (Menguat)", true);
        rbStagnan = new JRadioButton("Stagnan (Stabil)");
        rbBearish = new JRadioButton("Bearish (Melemah)");
        for (JRadioButton rb : new JRadioButton[]{rbBullish, rbStagnan, rbBearish}) {
            rb.setOpaque(false);
            rb.setFont(UIStyle.FONT_BODY);
            rb.setForeground(UIStyle.TEXT_PRIMARY);
        }
        ButtonGroup grupSkenario = new ButtonGroup();
        grupSkenario.add(rbBullish);
        grupSkenario.add(rbStagnan);
        grupSkenario.add(rbBearish);

        JPanel panelRadio = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelRadio.setOpaque(false);
        panelRadio.add(rbBullish);
        panelRadio.add(rbStagnan);
        panelRadio.add(rbBearish);

        txtDurasiBulan = new JTextField("12", 10);
        UIStyle.styleTextField(txtDurasiBulan);

        JLabel lblInfoTarif = new JLabel(
                "<html><span style='color:#64748B;font-size:10px;'>"
                        + "Imbal hasil/bln — Deposito: +0,5% / +0,4% / +0,3% | "
                        + "Reksa Dana: +1,5% / +0,5% / -0,8% | "
                        + "Saham: +4,0% / +0,2% / -3,5%</span></html>");

        JButton btnJalankanSimulasi = UIStyle.createPrimaryButton("Jalankan Simulasi");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Skenario Pasar:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(panelRadio, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(UIStyle.createFieldLabel("Durasi (bulan):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        form.add(txtDurasiBulan, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(lblInfoTarif, gbc);

        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(8, 4, 0, 4);
        form.add(btnJalankanSimulasi, gbc);

        btnJalankanSimulasi.addActionListener(e -> aksiJalankanSimulasi());
        return UIStyle.createCard("Simulasi Kondisi Pasar", form);
    }

    private JPanel buatPanelPortofolioAktif() {
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setOpaque(false);

        String[] kolom = {"ID", "Nama Aset", "Jenis", "Risiko", "Atribut", "Modal", "Nilai Saat Ini", "Selisih"};
        modelTabelPortofolio = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPortofolio = new JTable(modelTabelPortofolio);
        tblPortofolio.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UIStyle.styleTable(tblPortofolio, new int[]{5, 6, 7}, 7);

        JScrollPane scrollPane = new JScrollPane(tblPortofolio);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setPreferredSize(new Dimension(560, 220));

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelTombol.setOpaque(false);
        JButton btnCairkan = UIStyle.createDangerButton("Cairkan Aset Terpilih");
        btnCairkan.addActionListener(e -> aksiCairkanAset());
        panelTombol.add(btnCairkan);

        isi.add(scrollPane, BorderLayout.CENTER);
        isi.add(panelTombol, BorderLayout.SOUTH);
        return UIStyle.createCard("Portofolio Aset Aktif", isi);
    }

    private void perbaruiLabelAtributKhusus() {
        String jenis = (String) cmbJenisInstrumen.getSelectedItem();
        if ("Deposito".equals(jenis)) {
            lblAtributKhusus.setText("Bunga Tahunan (%):");
            txtAtributKhusus.setToolTipText("Contoh: 4.8");
        } else if ("Reksa Dana".equals(jenis)) {
            lblAtributKhusus.setText("Jenis Reksa Dana:");
            txtAtributKhusus.setToolTipText("Contoh: Pasar Uang, Pendapatan Tetap, Campuran");
        } else {
            lblAtributKhusus.setText("Kode Emiten:");
            txtAtributKhusus.setToolTipText("Contoh: BBCA, TLKM, BBRI");
        }
    }

    private double parseNominal(String teksModal) {
        String bersih = teksModal.trim().replace("Rp", "").replace(" ", "");
        return Double.parseDouble(bersih);
    }

    private int parseDurasi(String teksDurasi) {
        return Integer.parseInt(teksDurasi.trim());
    }

    private void aksiBeliAset() {
        try {
            double modal = parseNominal(txtNominalModal.getText());
            String jenis = (String) cmbJenisInstrumen.getSelectedItem();
            String namaAset = txtNamaAset.getText();
            String atribut = txtAtributKhusus.getText();

            AkunKeuangan akun = pengguna.getAkun();
            String idAset = akun.buatIdAset();

            AsetInvestasi aset;
            if ("Deposito".equals(jenis)) {
                double bungaTahunan = Double.parseDouble(atribut.trim());
                aset = new Deposito(idAset, namaAset, modal, bungaTahunan);
            } else if ("Reksa Dana".equals(jenis)) {
                aset = new ReksaDana(idAset, namaAset, modal, atribut);
            } else {
                aset = new Saham(idAset, namaAset, modal, atribut);
            }

            akun.beliAset(aset);

            txtNamaAset.setText("");
            txtNominalModal.setText("");
            txtAtributKhusus.setText("");
            simpanKeBerkas();
            onDataChanged.run();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Nominal modal (dan bunga tahunan untuk Deposito) harus berupa angka.",
                    "Format Input Salah", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Kesalahan Input Aset", JOptionPane.WARNING_MESSAGE);
        } catch (SaldoTidakCukupException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage() + "\nPembelian aset dibatalkan.",
                    "Saldo Tidak Mencukupi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiCairkanAset() {
        int barisTerpilih = tblPortofolio.getSelectedRow();
        if (barisTerpilih < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih aset pada tabel portofolio terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idAset = (String) modelTabelPortofolio.getValueAt(barisTerpilih, 0);
        String namaAset = (String) modelTabelPortofolio.getValueAt(barisTerpilih, 1);

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Cairkan aset " + namaAset + " (" + idAset + ") ke saldo kas?",
                "Konfirmasi Pencairan Aset", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            double nilaiDicairkan = pengguna.getAkun().cairkanAset(idAset);
            simpanKeBerkas();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this,
                    String.format("Aset %s berhasil dicairkan sebesar %s ke saldo kas.",
                            namaAset, formatRupiah(nilaiDicairkan)),
                    "Pencairan Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (NoSuchElementException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Aset Tidak Ditemukan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiJalankanSimulasi() {
        try {
            int durasi = parseDurasi(txtDurasiBulan.getText());
            SkenarioPasar skenario;
            if (rbBullish.isSelected()) {
                skenario = SkenarioPasar.BULLISH;
            } else if (rbStagnan.isSelected()) {
                skenario = SkenarioPasar.STAGNAN;
            } else {
                skenario = SkenarioPasar.BEARISH;
            }

            pengguna.getAkun().jalankanSimulasi(skenario, durasi);
            simpanKeBerkas();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this,
                    String.format("Simulasi pasar %s selama %d bulan selesai dijalankan.", skenario, durasi),
                    "Simulasi Selesai", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Durasi harus berupa angka bulat.",
                    "Format Input Salah", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Simulasi Tidak Dapat Dijalankan", JOptionPane.WARNING_MESSAGE);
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

        modelTabelPortofolio.setRowCount(0);
        for (AsetInvestasi aset : akun.getDaftarAset()) {
            String atributKhusus = "";
            String jenisLabel = aset.getJenis();
            if (aset instanceof Deposito) {
                jenisLabel = "Deposito";
                atributKhusus = String.format("%.2f%%/thn", ((Deposito) aset).getBungaTahunan());
            } else if (aset instanceof ReksaDana) {
                jenisLabel = "Reksa Dana";
                atributKhusus = ((ReksaDana) aset).getJenisReksaDana();
            } else if (aset instanceof Saham) {
                jenisLabel = "Saham";
                atributKhusus = ((Saham) aset).getKodeEmiten();
            }

            modelTabelPortofolio.addRow(new Object[]{
                    aset.getIdAset(),
                    aset.getNamaAset(),
                    jenisLabel,
                    aset.getTingkatRisiko().name(),
                    atributKhusus,
                    formatRupiah(aset.getModalAwal()),
                    formatRupiah(aset.getNilaiSekarang()),
                    formatSelisih(aset.getKeuntungan())
            });
        }

        if (panelGrafik != null) {
            panelGrafik.setDaftarAset(akun.getDaftarAset());
        }

        double totalNilai = akun.getTotalNilaiPortofolio();
        double totalUntung = akun.getTotalKeuntunganPortofolio();

        lblTotalNilaiPortofolio.setText(formatRupiah(totalNilai));
        lblTotalUntungRugi.setText(formatSelisih(totalUntung));
        if (totalUntung > 0) {
            lblTotalUntungRugi.setForeground(UIStyle.SUCCESS);
        } else if (totalUntung < 0) {
            lblTotalUntungRugi.setForeground(UIStyle.DANGER);
        } else {
            lblTotalUntungRugi.setForeground(UIStyle.TEXT_PRIMARY);
        }
        lblSaldoKas.setText(formatRupiah(akun.getSaldoKas()));
    }

    private String formatRupiah(double nilai) {
        return String.format("Rp %,.0f", nilai);
    }

    private String formatSelisih(double nilai) {
        return String.format("Rp %+,.0f", nilai);
    }
}
