package model;

/**
 * Kontrak perilaku simulasi perubahan nilai aset investasi berdasarkan
 * skenario kondisi pasar dan durasi waktu dalam satuan bulan.
 */
public interface BisaDisimulasikan {

    /**
     * Menghitung dan menerapkan perubahan nilai aset berdasarkan skenario pasar
     * dan durasi (bulan), lalu mengembalikan nilai aset yang baru.
     *
     * @param skenario    skenario kondisi pasar (BULLISH, STAGNAN, atau BEARISH)
     * @param durasiBulan durasi simulasi dalam bulan (harus lebih dari 0)
     * @return nilai aset terkini setelah simulasi
     */
    double hitungSimulasi(SkenarioPasar skenario, int durasiBulan);
}
