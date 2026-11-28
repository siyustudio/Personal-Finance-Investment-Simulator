package model;

import java.time.LocalDate;

/**
 * Kelas immutable yang mencatat satu kejadian arus kas (pemasukan atau pengeluaran).
 * Hanya menyediakan getter agar riwayat mutasi tidak dapat diubah setelah dicatat.
 */
public class Transaksi {

    private final String idTransaksi;
    private final LocalDate tanggal;
    private final JenisTransaksi jenis;
    private final String kategori;
    private final double nominal;
    private final String keterangan;

    public Transaksi(String idTransaksi, LocalDate tanggal, JenisTransaksi jenis,
                     String kategori, double nominal, String keterangan) {
        if (idTransaksi == null || idTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException("ID transaksi tidak boleh kosong.");
        }
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal transaksi tidak boleh null.");
        }
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis transaksi tidak boleh null.");
        }
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori transaksi tidak boleh kosong.");
        }
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal transaksi harus lebih dari Rp0.");
        }
        this.idTransaksi = idTransaksi.trim();
        this.tanggal = tanggal;
        this.jenis = jenis;
        this.kategori = kategori.trim();
        this.nominal = nominal;
        this.keterangan = (keterangan == null) ? "" : keterangan.trim();
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public JenisTransaksi getJenis() {
        return jenis;
    }

    public String getKategori() {
        return kategori;
    }

    public double getNominal() {
        return nominal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | Rp %,.0f | %s",
                idTransaksi, tanggal, jenis, kategori, nominal, keterangan);
    }
}
