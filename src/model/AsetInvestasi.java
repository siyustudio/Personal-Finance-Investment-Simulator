package model;

/**
 * Kelas induk abstrak untuk seluruh instrumen aset investasi.
 * Merealisasikan interface BisaDisimulasikan dan menyimpan atribut umum aset.
 */
public abstract class AsetInvestasi implements BisaDisimulasikan {

    private final String idAset;
    private final String namaAset;
    private final double modalAwal;
    private double nilaiSekarang;
    private final TingkatRisiko tingkatRisiko;

    protected AsetInvestasi(String idAset, String namaAset, double modalAwal, TingkatRisiko tingkatRisiko) {
        if (idAset == null || idAset.trim().isEmpty()) {
            throw new IllegalArgumentException("ID aset tidak boleh kosong.");
        }
        if (namaAset == null || namaAset.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama aset tidak boleh kosong.");
        }
        if (modalAwal <= 0) {
            throw new IllegalArgumentException("Modal awal investasi harus lebih dari Rp0.");
        }
        if (tingkatRisiko == null) {
            throw new IllegalArgumentException("Tingkat risiko tidak boleh null.");
        }
        this.idAset = idAset.trim();
        this.namaAset = namaAset.trim();
        this.modalAwal = modalAwal;
        this.nilaiSekarang = modalAwal;
        this.tingkatRisiko = tingkatRisiko;
    }

    public String getIdAset() {
        return idAset;
    }

    public String getNamaAset() {
        return namaAset;
    }

    public double getModalAwal() {
        return modalAwal;
    }

    public double getNilaiSekarang() {
        return nilaiSekarang;
    }

    public TingkatRisiko getTingkatRisiko() {
        return tingkatRisiko;
    }

    public void setNilaiSekarang(double nilai) {
        if (nilai < 0) {
            throw new IllegalArgumentException("Nilai aset tidak boleh bernilai negatif.");
        }
        this.nilaiSekarang = nilai;
    }

    /**
     * Menghitung selisih untung/rugi aset (nilaiSekarang - modalAwal).
     */
    public double getKeuntungan() {
        return nilaiSekarang - modalAwal;
    }

    /**
     * Mengembalikan nama jenis instrumen ("DEPOSITO", "REKSADANA", atau "SAHAM").
     */
    public abstract String getJenis();

    @Override
    public abstract double hitungSimulasi(SkenarioPasar skenario, int durasiBulan);

    @Override
    public String toString() {
        return String.format("[%s] %s (%s | Risiko: %s) - Modal: Rp %,.0f | Nilai: Rp %,.0f | Untung/Rugi: Rp %+,.0f",
                idAset, namaAset, getJenis(), tingkatRisiko, modalAwal, nilaiSekarang, getKeuntungan());
    }
}
