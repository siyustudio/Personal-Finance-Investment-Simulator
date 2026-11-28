package model;

import exception.SaldoTidakCukupException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Pusat logika bisnis aplikasi: mengelola saldo kas, target tabungan,
 * riwayat transaksi (Composition), dan portofolio aset investasi (Aggregation).
 */
public class AkunKeuangan {

    private double saldoKas;
    private double targetTabungan;
    private final ArrayList<Transaksi> daftarTransaksi;
    private final ArrayList<AsetInvestasi> daftarAset;
    private int nomorUrutTransaksi;
    private int nomorUrutAset;

    public AkunKeuangan(double saldoAwal, double targetTabungan) {
        if (saldoAwal < 0) {
            throw new IllegalArgumentException("Saldo awal tidak boleh bernilai negatif.");
        }
        if (targetTabungan <= 0) {
            throw new IllegalArgumentException("Target tabungan harus lebih dari Rp0.");
        }
        this.saldoKas = saldoAwal;
        this.targetTabungan = targetTabungan;
        this.daftarTransaksi = new ArrayList<>();
        this.daftarAset = new ArrayList<>();
        this.nomorUrutTransaksi = 0;
        this.nomorUrutAset = 0;
    }

    public double getSaldoKas() {
        return saldoKas;
    }

    public double getTargetTabungan() {
        return targetTabungan;
    }

    /**
     * Memperbarui saldo awal/kas pengguna (KF-01) dengan validasi >= 0.
     */
    public void setSaldoKas(double saldo) {
        if (saldo < 0) {
            throw new IllegalArgumentException("Saldo kas tidak boleh bernilai negatif.");
        }
        this.saldoKas = saldo;
    }

    /**
     * Memperbarui target tabungan (KF-01) dengan validasi > 0.
     */
    public void setTargetTabungan(double target) {
        if (target <= 0) {
            throw new IllegalArgumentException("Target tabungan harus lebih dari Rp0.");
        }
        this.targetTabungan = target;
    }

    public List<Transaksi> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    public List<AsetInvestasi> getDaftarAset() {
        return Collections.unmodifiableList(daftarAset);
    }

    /**
     * Mencatat transaksi pemasukan (KF-02), menambah saldo kas,
     * dan menyimpannya ke daftar riwayat (Composition).
     */
    public Transaksi catatPemasukan(String kategori, double nominal, String keterangan) {
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal pemasukan harus lebih dari Rp0.");
        }
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori pemasukan tidak boleh kosong.");
        }
        Transaksi transaksi = new Transaksi(
                buatIdTransaksi(),
                LocalDate.now(),
                JenisTransaksi.PEMASUKAN,
                kategori,
                nominal,
                keterangan);
        saldoKas += nominal;
        daftarTransaksi.add(transaksi);
        return transaksi;
    }

    /**
     * Mencatat transaksi pengeluaran (KF-03) dengan validasi nominal > 0
     * dan kecukupan saldo kas (melempar SaldoTidakCukupException bila kurang).
     */
    public Transaksi catatPengeluaran(String kategori, double nominal, String keterangan)
            throws SaldoTidakCukupException {
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal pengeluaran harus lebih dari Rp0.");
        }
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori pengeluaran tidak boleh kosong.");
        }
        if (nominal > saldoKas) {
            throw new SaldoTidakCukupException(saldoKas, nominal);
        }
        Transaksi transaksi = new Transaksi(
                buatIdTransaksi(),
                LocalDate.now(),
                JenisTransaksi.PENGELUARAN,
                kategori,
                nominal,
                keterangan);
        saldoKas -= nominal;
        daftarTransaksi.add(transaksi);
        return transaksi;
    }

    /**
     * Menghasilkan ID aset berikutnya dengan format AST-001, AST-002, dst.
     */
    public String buatIdAset() {
        nomorUrutAset++;
        return String.format("AST-%03d", nomorUrutAset);
    }

    /**
     * Membeli aset investasi baru (KF-05) menggunakan dana saldo kas.
     * Relasi Aggregation: objek AsetInvestasi dibuat di luar akun lalu dikelola di portofolio.
     * Tidak membentuk objek Transaksi baru sesuai spesifikasi OOD.
     */
    public void beliAset(AsetInvestasi aset) throws SaldoTidakCukupException {
        if (aset == null) {
            throw new IllegalArgumentException("Objek aset investasi tidak boleh null.");
        }
        if (aset.getModalAwal() > saldoKas) {
            throw new SaldoTidakCukupException(saldoKas, aset.getModalAwal());
        }
        saldoKas -= aset.getModalAwal();
        daftarAset.add(aset);
    }

    /**
     * Menjalankan simulasi perubahan nilai seluruh aset di portofolio (KF-06).
     * Menerapkan Polymorphism melalui pemanggilan hitungSimulasi() pada setiap subclass AsetInvestasi.
     */
    public void jalankanSimulasi(SkenarioPasar skenario, int durasiBulan) {
        if (daftarAset.isEmpty()) {
            throw new IllegalStateException("Belum ada aset investasi yang dapat disimulasikan.");
        }
        if (skenario == null) {
            throw new IllegalArgumentException("Skenario pasar harus dipilih.");
        }
        if (durasiBulan <= 0) {
            throw new IllegalArgumentException("Durasi simulasi minimal 1 bulan.");
        }
        for (AsetInvestasi aset : daftarAset) {
            aset.hitungSimulasi(skenario, durasiBulan);
        }
    }

    /**
     * Mencairkan/menjual aset investasi (KF-07): menghapus aset dari portofolio aktif
     * dan menambahkan nilai terakhirnya kembali ke saldo kas (tidak membentuk Transaksi).
     */
    public double cairkanAset(String idAset) {
        AsetInvestasi aset = cariAset(idAset);
        daftarAset.remove(aset);
        double nilaiDicairkan = aset.getNilaiSekarang();
        saldoKas += nilaiDicairkan;
        return nilaiDicairkan;
    }

    public double getTotalPemasukan() {
        double total = 0.0;
        for (Transaksi t : daftarTransaksi) {
            if (t.getJenis() == JenisTransaksi.PEMASUKAN) {
                total += t.getNominal();
            }
        }
        return total;
    }

    public double getTotalPengeluaran() {
        double total = 0.0;
        for (Transaksi t : daftarTransaksi) {
            if (t.getJenis() == JenisTransaksi.PENGELUARAN) {
                total += t.getNominal();
            }
        }
        return total;
    }

    /**
     * Persentase pencapaian target tabungan = (saldoKas / targetTabungan) * 100,
     * dibatasi maksimum 100%.
     */
    public double getProgresTabungan() {
        if (targetTabungan <= 0) {
            return 0.0;
        }
        double progres = (saldoKas / targetTabungan) * 100.0;
        return Math.min(100.0, Math.max(0.0, progres));
    }

    public double getTotalNilaiPortofolio() {
        double total = 0.0;
        for (AsetInvestasi aset : daftarAset) {
            total += aset.getNilaiSekarang();
        }
        return total;
    }

    public double getTotalKeuntunganPortofolio() {
        double total = 0.0;
        for (AsetInvestasi aset : daftarAset) {
            total += aset.getKeuntungan();
        }
        return total;
    }

    /**
     * Memulihkan state akun dari berkas CSV dan menyetel ulang penghitung ID
     * berdasarkan nomor urut terbesar yang tersimpan.
     */
    public void pulihkanData(double saldoKas, double targetTabungan,
                             List<Transaksi> transaksi, List<AsetInvestasi> aset) {
        if (saldoKas < 0) {
            throw new IllegalArgumentException("Saldo kas tidak boleh negatif.");
        }
        if (targetTabungan <= 0) {
            throw new IllegalArgumentException("Target tabungan harus lebih dari Rp0.");
        }
        this.saldoKas = saldoKas;
        this.targetTabungan = targetTabungan;

        this.daftarTransaksi.clear();
        int maxTrx = 0;
        if (transaksi != null) {
            for (Transaksi t : transaksi) {
                this.daftarTransaksi.add(t);
                maxTrx = Math.max(maxTrx, ekstrakNomorUrut(t.getIdTransaksi()));
            }
        }
        this.nomorUrutTransaksi = maxTrx;

        this.daftarAset.clear();
        int maxAset = 0;
        if (aset != null) {
            for (AsetInvestasi a : aset) {
                this.daftarAset.add(a);
                maxAset = Math.max(maxAset, ekstrakNomorUrut(a.getIdAset()));
            }
        }
        this.nomorUrutAset = maxAset;
    }

    private String buatIdTransaksi() {
        nomorUrutTransaksi++;
        return String.format("TRX-%03d", nomorUrutTransaksi);
    }

    private AsetInvestasi cariAset(String idAset) {
        if (idAset == null || idAset.trim().isEmpty()) {
            throw new NoSuchElementException("ID aset tidak boleh kosong.");
        }
        for (AsetInvestasi aset : daftarAset) {
            if (aset.getIdAset().equalsIgnoreCase(idAset.trim())) {
                return aset;
            }
        }
        throw new NoSuchElementException("Aset dengan ID " + idAset + " tidak ditemukan di portofolio.");
    }

    private int ekstrakNomorUrut(String id) {
        if (id == null) {
            return 0;
        }
        int strip = id.lastIndexOf('-');
        if (strip < 0 || strip + 1 >= id.length()) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(strip + 1).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public String toString() {
        return String.format("AkunKeuangan{saldoKas=Rp %,.0f, targetTabungan=Rp %,.0f, transaksi=%d, aset=%d}",
                saldoKas, targetTabungan, daftarTransaksi.size(), daftarAset.size());
    }
}
