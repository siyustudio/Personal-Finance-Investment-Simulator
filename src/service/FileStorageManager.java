package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import model.AkunKeuangan;
import model.AsetInvestasi;
import model.Deposito;
import model.JenisTransaksi;
import model.Pengguna;
import model.ReksaDana;
import model.Saham;
import model.TingkatRisiko;
import model.Transaksi;

/**
 * Mengelola penyimpanan dan pemuatan data profil, transaksi, serta portofolio aset
 * ke/dari tiga berkas CSV lokal (profil.csv, transaksi.csv, aset.csv) berkode UTF-8.
 */
public class FileStorageManager {

    private static final String FILE_PROFIL = "profil.csv";
    private static final String FILE_TRANSAKSI = "transaksi.csv";
    private static final String FILE_ASET = "aset.csv";

    private static final String HEADER_PROFIL = "nama,profilRisikoUtama,saldoKas,targetTabungan";
    private static final String HEADER_TRANSAKSI = "idTransaksi,tanggal,jenis,kategori,nominal,keterangan";
    private static final String HEADER_ASET = "idAset,jenisAset,namaAset,modalAwal,nilaiSekarang,tingkatRisiko,atributKhusus";

    private final String folderData;

    public FileStorageManager(String folderData) {
        this.folderData = (folderData == null || folderData.trim().isEmpty()) ? "data" : folderData.trim();
        File dir = new File(this.folderData);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public String getFolderData() {
        return folderData;
    }

    /**
     * Menulis data profil, transaksi, dan aset ke tiga berkas CSV secara terstruktur.
     */
    public void simpan(Pengguna pengguna) throws IOException {
        if (pengguna == null) {
            throw new IllegalArgumentException("Objek pengguna tidak boleh null.");
        }
        File dir = new File(folderData);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        AkunKeuangan akun = pengguna.getAkun();

        // 1. Simpan profil.csv
        List<String[]> barisProfil = new ArrayList<>();
        barisProfil.add(new String[]{
                pengguna.getNama(),
                pengguna.getProfilRisikoUtama().name(),
                Double.toString(akun.getSaldoKas()),
                Double.toString(akun.getTargetTabungan())
        });
        tulisCsv(FILE_PROFIL, HEADER_PROFIL, barisProfil);

        // 2. Simpan transaksi.csv
        List<String[]> barisTransaksi = new ArrayList<>();
        for (Transaksi t : akun.getDaftarTransaksi()) {
            barisTransaksi.add(new String[]{
                    t.getIdTransaksi(),
                    t.getTanggal().toString(),
                    t.getJenis().name(),
                    t.getKategori(),
                    Double.toString(t.getNominal()),
                    t.getKeterangan()
            });
        }
        tulisCsv(FILE_TRANSAKSI, HEADER_TRANSAKSI, barisTransaksi);

        // 3. Simpan aset.csv
        List<String[]> barisAset = new ArrayList<>();
        for (AsetInvestasi a : akun.getDaftarAset()) {
            String atributKhusus = "";
            if (a instanceof Deposito) {
                atributKhusus = Double.toString(((Deposito) a).getBungaTahunan());
            } else if (a instanceof ReksaDana) {
                atributKhusus = ((ReksaDana) a).getJenisReksaDana();
            } else if (a instanceof Saham) {
                atributKhusus = ((Saham) a).getKodeEmiten();
            }
            barisAset.add(new String[]{
                    a.getIdAset(),
                    a.getJenis(),
                    a.getNamaAset(),
                    Double.toString(a.getModalAwal()),
                    Double.toString(a.getNilaiSekarang()),
                    a.getTingkatRisiko().name(),
                    atributKhusus
            });
        }
        tulisCsv(FILE_ASET, HEADER_ASET, barisAset);
    }

    /**
     * Membaca ketiga berkas CSV dan merekonstruksi objek Pengguna beserta AkunKeuangan.
     * Bila berkas belum ada, mengembalikan Pengguna baru dengan saldo awal 0.
     */
    public Pengguna muat() throws IOException {
        File fileProfil = new File(folderData, FILE_PROFIL);
        if (!fileProfil.exists()) {
            AkunKeuangan akunBaru = new AkunKeuangan(0.0, 10_000_000.0);
            return new Pengguna("Pengguna", TingkatRisiko.MENENGAH, akunBaru);
        }

        // 1. Baca profil.csv
        List<String[]> dataProfil = bacaCsv(FILE_PROFIL);
        String nama = "Pengguna";
        TingkatRisiko profilRisiko = TingkatRisiko.MENENGAH;
        double saldoKas = 0.0;
        double targetTabungan = 10_000_000.0;

        if (!dataProfil.isEmpty()) {
            String[] kolom = dataProfil.get(0);
            if (kolom.length >= 4) {
                try {
                    if (!kolom[0].trim().isEmpty()) {
                        nama = kolom[0].trim();
                    }
                    profilRisiko = TingkatRisiko.valueOf(kolom[1].trim().toUpperCase());
                    saldoKas = Math.max(0.0, Double.parseDouble(kolom[2].trim()));
                    double target = Double.parseDouble(kolom[3].trim());
                    if (target > 0) {
                        targetTabungan = target;
                    }
                } catch (IllegalArgumentException e) {
                    // Tetap gunakan nilai default yang aman bila baris profil rusak
                }
            }
        }

        // 2. Baca transaksi.csv
        List<Transaksi> daftarTransaksi = new ArrayList<>();
        File fileTransaksi = new File(folderData, FILE_TRANSAKSI);
        if (fileTransaksi.exists()) {
            for (String[] kolom : bacaCsv(FILE_TRANSAKSI)) {
                if (kolom.length < 6) {
                    continue;
                }
                try {
                    String id = kolom[0].trim();
                    LocalDate tanggal = LocalDate.parse(kolom[1].trim());
                    JenisTransaksi jenis = JenisTransaksi.valueOf(kolom[2].trim().toUpperCase());
                    String kategori = kolom[3].trim();
                    double nominal = Double.parseDouble(kolom[4].trim());
                    String keterangan = kolom[5];
                    daftarTransaksi.add(new Transaksi(id, tanggal, jenis, kategori, nominal, keterangan));
                } catch (DateTimeParseException | IllegalArgumentException e) {
                    // Lewati baris rusak tanpa menghentikan pemuatan
                }
            }
        }

        // 3. Baca aset.csv
        List<AsetInvestasi> daftarAset = new ArrayList<>();
        File fileAset = new File(folderData, FILE_ASET);
        if (fileAset.exists()) {
            for (String[] kolom : bacaCsv(FILE_ASET)) {
                AsetInvestasi aset = buatAset(kolom);
                if (aset != null) {
                    daftarAset.add(aset);
                }
            }
        }

        AkunKeuangan akun = new AkunKeuangan(saldoKas, targetTabungan);
        akun.pulihkanData(saldoKas, targetTabungan, daftarTransaksi, daftarAset);
        return new Pengguna(nama, profilRisiko, akun);
    }

    private void tulisCsv(String namaFile, String header, List<String[]> baris) throws IOException {
        File file = new File(folderData, namaFile);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(header);
            writer.newLine();
            for (String[] kolom : baris) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < kolom.length; i++) {
                    if (i > 0) {
                        sb.append(',');
                    }
                    sb.append(escapeCsv(kolom[i]));
                }
                writer.write(sb.toString());
                writer.newLine();
            }
        }
    }

    private List<String[]> bacaCsv(String namaFile) throws IOException {
        List<String[]> hasil = new ArrayList<>();
        File file = new File(folderData, namaFile);
        if (!file.exists()) {
            return hasil;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String baris;
            boolean barisHeader = true;
            while ((baris = reader.readLine()) != null) {
                if (barisHeader) {
                    barisHeader = false;
                    continue;
                }
                if (baris.trim().isEmpty()) {
                    continue;
                }
                hasil.add(pisahBaris(baris));
            }
        }
        return hasil;
    }

    private AsetInvestasi buatAset(String[] kolom) {
        if (kolom == null || kolom.length < 7) {
            return null;
        }
        try {
            String idAset = kolom[0].trim();
            String jenisAset = kolom[1].trim().toUpperCase();
            String namaAset = kolom[2].trim();
            double modalAwal = Double.parseDouble(kolom[3].trim());
            double nilaiSekarang = Double.parseDouble(kolom[4].trim());
            String atributKhusus = kolom[6].trim();

            AsetInvestasi aset;
            switch (jenisAset) {
                case "DEPOSITO":
                    double bunga = Double.parseDouble(atributKhusus);
                    aset = new Deposito(idAset, namaAset, modalAwal, bunga);
                    break;
                case "REKSADANA":
                    aset = new ReksaDana(idAset, namaAset, modalAwal, atributKhusus);
                    break;
                case "SAHAM":
                    aset = new Saham(idAset, namaAset, modalAwal, atributKhusus);
                    break;
                default:
                    return null;
            }
            aset.setNilaiSekarang(nilaiSekarang);
            return aset;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String escapeCsv(String nilai) {
        if (nilai == null) {
            return "";
        }
        boolean perluKutip = nilai.contains(",") || nilai.contains("\"")
                || nilai.contains("\n") || nilai.contains("\r");
        if (!perluKutip) {
            return nilai;
        }
        return "\"" + nilai.replace("\"", "\"\"") + "\"";
    }

    private String[] pisahBaris(String baris) {
        List<String> kolom = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean dalamKutip = false;

        for (int i = 0; i < baris.length(); i++) {
            char c = baris.charAt(i);
            if (dalamKutip) {
                if (c == '"') {
                    if (i + 1 < baris.length() && baris.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        dalamKutip = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    dalamKutip = true;
                } else if (c == ',') {
                    kolom.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        kolom.add(sb.toString());
        return kolom.toArray(new String[0]);
    }
}
