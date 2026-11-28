import exception.SaldoTidakCukupException;
import java.io.File;
import java.io.IOException;
import model.AkunKeuangan;
import model.AsetInvestasi;
import model.Deposito;
import model.Pengguna;
import model.ReksaDana;
import model.Saham;
import model.SkenarioPasar;
import model.TingkatRisiko;
import model.Transaksi;
import service.FileStorageManager;

/**
 * Pengujian fungsional (Black-box Testing) otomatis dengan 12 skenario
 * (mencakup alur normal maupun alur error sesuai ketentuan UAS PBO & OOA/OOD).
 *
 * Cara menjalankan dari root folder proyek:
 *   javac -d out src/exception/*.java src/model/*.java src/service/*.java src/view/*.java src/Main.java test/TestAplikasi.java
 *   java -cp out TestAplikasi
 */
public class TestAplikasi {

    private static int lulus = 0;
    private static int gagal = 0;

    private static void assertCondition(boolean kondisi, String namaUji, String detail) {
        if (kondisi) {
            lulus++;
            System.out.println("[VALID]       " + namaUji + " -> " + detail);
        } else {
            gagal++;
            System.out.println("[TIDAK VALID] " + namaUji + " -> " + detail);
        }
    }

    private static void hapusFolderRekursif(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        File[] isi = file.listFiles();
        if (isi != null) {
            for (File f : isi) {
                hapusFolderRekursif(f);
            }
        }
        file.delete();
    }

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println(" PENGUJIAN OTOMATIS — PERSONAL FINANCE & INVESTMENT SIMULATOR (D16) ");
        System.out.println("======================================================================");

        AkunKeuangan akun = new AkunKeuangan(0.0, 10_000_000.0);
        Pengguna pengguna = new Pengguna("Budi Santoso", TingkatRisiko.MENENGAH, akun);

        // Skenario 1: Pengaturan Profil & Target Tabungan (KF-01)
        pengguna.setNama("Budi Santoso");
        pengguna.setProfilRisikoUtama(TingkatRisiko.MENENGAH);
        akun.setTargetTabungan(10_000_000.0);
        assertCondition(
                "Budi Santoso".equals(pengguna.getNama())
                        && pengguna.getProfilRisikoUtama() == TingkatRisiko.MENENGAH
                        && akun.getTargetTabungan() == 10_000_000.0,
                "T01 - Pengaturan Profil & Target Tabungan (Normal)",
                "Nama=" + pengguna.getNama() + ", Target=Rp 10.000.000");

        // Skenario 2: Pencatatan Transaksi Pemasukan (KF-02)
        Transaksi trx1 = akun.catatPemasukan("Gaji", 5_000_000.0, "Gaji November");
        assertCondition(
                "TRX-001".equals(trx1.getIdTransaksi())
                        && akun.getSaldoKas() == 5_000_000.0
                        && akun.getTotalPemasukan() == 5_000_000.0
                        && Math.abs(akun.getProgresTabungan() - 50.0) < 0.01,
                "T02 - Catat Pemasukan Valid (Normal)",
                "ID=" + trx1.getIdTransaksi() + ", Saldo=Rp 5.000.000, Progres=50,0%");

        // Skenario 3: Pencatatan Transaksi Pengeluaran Valid (KF-03)
        try {
            Transaksi trx2 = akun.catatPengeluaran("Makan", 45_000.0, "Makan siang, kantin");
            assertCondition(
                    "TRX-002".equals(trx2.getIdTransaksi())
                            && akun.getSaldoKas() == 4_955_000.0
                            && akun.getTotalPengeluaran() == 45_000.0,
                    "T03 - Catat Pengeluaran Valid (Normal)",
                    "ID=" + trx2.getIdTransaksi() + ", Saldo tersisa=Rp 4.955.000");
        } catch (SaldoTidakCukupException e) {
            assertCondition(false, "T03 - Catat Pengeluaran Valid (Normal)", "Exception tak terduga: " + e.getMessage());
        }

        // Skenario 4: Validasi Input Nominal Negatif / Nol (Error)
        boolean lemparIllegalArg = false;
        try {
            akun.catatPemasukan("Bonus", -100_000.0, "Input negatif");
        } catch (IllegalArgumentException e) {
            lemparIllegalArg = true;
        }
        assertCondition(lemparIllegalArg && akun.getSaldoKas() == 4_955_000.0,
                "T04 - Validasi Nominal Negatif (Error)",
                "IllegalArgumentException tertangkap, saldo tidak berubah");

        // Skenario 5: Pengeluaran Melebihi Saldo Kas (Error - SaldoTidakCukupException)
        boolean lemparSaldoKurang = false;
        double kekurangan = 0.0;
        try {
            akun.catatPengeluaran("Tagihan", 6_000_000.0, "Melebihi saldo");
        } catch (SaldoTidakCukupException e) {
            lemparSaldoKurang = true;
            kekurangan = e.getKekurangan();
        }
        assertCondition(lemparSaldoKurang && Math.abs(kekurangan - 1_045_000.0) < 0.01 && akun.getSaldoKas() == 4_955_000.0,
                "T05 - Pengeluaran Melebihi Saldo (Error)",
                "SaldoTidakCukupException tertangkap, kekurangan=Rp 1.045.000");

        // Skenario 6: Simulasi pada Portofolio Kosong (Error - IllegalStateException)
        boolean lemparPortofolioKosong = false;
        try {
            akun.jalankanSimulasi(SkenarioPasar.BULLISH, 6);
        } catch (IllegalStateException e) {
            lemparPortofolioKosong = true;
        }
        assertCondition(lemparPortofolioKosong,
                "T06 - Simulasi saat Portofolio Kosong (Error)",
                "IllegalStateException tertangkap");

        // Skenario 7: Pembelian 3 Jenis Aset Investasi: Deposito, Reksa Dana, Saham (KF-05)
        try {
            Deposito dep = new Deposito(akun.buatIdAset(), "Deposito BRI 6 Bulan", 1_000_000.0, 4.8);
            ReksaDana rd = new ReksaDana(akun.buatIdAset(), "Reksa Dana Sucorinvest", 1_000_000.0, "Pendapatan Tetap");
            Saham shm = new Saham(akun.buatIdAset(), "Saham BBCA", 1_000_000.0, "BBCA");
            akun.beliAset(dep);
            akun.beliAset(rd);
            akun.beliAset(shm);

            assertCondition(
                    akun.getDaftarAset().size() == 3
                            && akun.getSaldoKas() == 1_955_000.0
                            && akun.getTotalNilaiPortofolio() == 3_000_000.0
                            && akun.getDaftarTransaksi().size() == 2, // beliAset tidak membentuk Transaksi
                    "T07 - Pembelian Deposito, Reksa Dana & Saham (Normal)",
                    "3 aset masuk portofolio, Saldo=Rp 1.955.000, Total Portofolio=Rp 3.000.000");
        } catch (SaldoTidakCukupException e) {
            assertCondition(false, "T07 - Pembelian Aset (Normal)", "Exception tak terduga: " + e.getMessage());
        }

        // Skenario 8: Pembelian Aset Melebihi Saldo Kas (Error - SaldoTidakCukupException)
        boolean lemparBeliKurang = false;
        try {
            Saham shmMahal = new Saham("AST-999", "Saham TLKM", 5_000_000.0, "TLKM");
            akun.beliAset(shmMahal);
        } catch (SaldoTidakCukupException e) {
            lemparBeliKurang = true;
        }
        assertCondition(lemparBeliKurang && akun.getDaftarAset().size() == 3,
                "T08 - Pembelian Aset Melebihi Saldo (Error)",
                "SaldoTidakCukupException tertangkap, pembelian dibatalkan");

        // Skenario 9: Simulasi Pasar Bullish 12 Bulan (Polymorphism, KF-06)
        akun.jalankanSimulasi(SkenarioPasar.BULLISH, 12);
        double expectedDep = 1_000_000.0 * Math.pow(1.005, 12); // ~1.061.677,81
        double expectedRd = 1_000_000.0 * Math.pow(1.015, 12);  // ~1.195.618,17
        double expectedShm = 1_000_000.0 * Math.pow(1.040, 12); // ~1.601.032,22
        AsetInvestasi aDep = akun.getDaftarAset().get(0);
        AsetInvestasi aRd = akun.getDaftarAset().get(1);
        AsetInvestasi aShm = akun.getDaftarAset().get(2);
        assertCondition(
                Math.abs(aDep.getNilaiSekarang() - expectedDep) < 1.0
                        && Math.abs(aRd.getNilaiSekarang() - expectedRd) < 1.0
                        && Math.abs(aShm.getNilaiSekarang() - expectedShm) < 1.0,
                "T09 - Simulasi Pasar Bullish 12 Bulan (Normal / Polymorphism)",
                String.format("Deposito=Rp %,.0f, ReksaDana=Rp %,.0f, Saham=Rp %,.0f",
                        aDep.getNilaiSekarang(), aRd.getNilaiSekarang(), aShm.getNilaiSekarang()));

        // Skenario 10: Simulasi Durasi <= 0 & Skenario Bearish (Error + Normal)
        boolean lemparDurasiInvalid = false;
        try {
            akun.jalankanSimulasi(SkenarioPasar.BEARISH, 0);
        } catch (IllegalArgumentException e) {
            lemparDurasiInvalid = true;
        }
        double nilaiSahamSebelumBearish = aShm.getNilaiSekarang();
        akun.jalankanSimulasi(SkenarioPasar.BEARISH, 6);
        assertCondition(
                lemparDurasiInvalid && aShm.getNilaiSekarang() < nilaiSahamSebelumBearish,
                "T10 - Validasi Durasi <= 0 & Simulasi Bearish 6 Bulan",
                String.format("Durasi 0 ditolak; Saham turun dari Rp %,.0f ke Rp %,.0f",
                        nilaiSahamSebelumBearish, aShm.getNilaiSekarang()));

        // Skenario 11: Pencairan (Redeem) Aset Investasi (KF-07)
        double saldoSebelumCair = akun.getSaldoKas();
        double nilaiDepSaatIni = aDep.getNilaiSekarang();
        double hasilCair = akun.cairkanAset("AST-001");
        assertCondition(
                Math.abs(hasilCair - nilaiDepSaatIni) < 0.01
                        && Math.abs(akun.getSaldoKas() - (saldoSebelumCair + nilaiDepSaatIni)) < 0.01
                        && akun.getDaftarAset().size() == 2,
                "T11 - Pencairan Aset AST-001 ke Saldo Kas (Normal)",
                String.format("Dicairkan Rp %,.0f, aset aktif tersisa=%d", hasilCair, akun.getDaftarAset().size()));

        // Skenario 12: Persistensi Simpan & Muat Data CSV termasuk escape koma (KF-08)
        String folderUji = "data_test_tmp";
        FileStorageManager storage = new FileStorageManager(folderUji);
        try {
            storage.simpan(pengguna);
            Pengguna penggunaMuat = storage.muat();
            AkunKeuangan akunMuat = penggunaMuat.getAkun();

            boolean cocok = penggunaMuat.getNama().equals(pengguna.getNama())
                    && Math.abs(akunMuat.getSaldoKas() - akun.getSaldoKas()) < 0.01
                    && akunMuat.getDaftarTransaksi().size() == 2
                    && "Makan siang, kantin".equals(akunMuat.getDaftarTransaksi().get(1).getKeterangan())
                    && akunMuat.getDaftarAset().size() == 2
                    && "AST-004".equals(akunMuat.buatIdAset()); // Counter ID dipulihkan dari AST-003

            assertCondition(cocok,
                    "T12 - Persistensi Simpan & Muat Berkas CSV (Normal)",
                    "Profil, 2 transaksi (termasuk koma), 2 aset, dan counter ID AST-004 pulih akurat");
        } catch (IOException e) {
            assertCondition(false, "T12 - Persistensi CSV", "IOException: " + e.getMessage());
        } finally {
            hapusFolderRekursif(new File(folderUji));
        }

        System.out.println("======================================================================");
        System.out.printf(" RINGKASAN PENGUJIAN: %d VALID, %d TIDAK VALID (Total %d Skenario)%n",
                lulus, gagal, (lulus + gagal));
        System.out.println("======================================================================");
        if (gagal > 0) {
            System.exit(1);
        }
    }
}
