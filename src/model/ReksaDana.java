package model;

/**
 * Subclass AsetInvestasi untuk instrumen Reksa Dana (Risiko Menengah).
 * Imbal hasil simulasi per bulan: Bullish +1,5%, Stagnan +0,5%, Bearish -0,8%.
 */
public class ReksaDana extends AsetInvestasi {

    private String jenisReksaDana;

    public ReksaDana(String idAset, String namaAset, double modalAwal, String jenisReksaDana) {
        super(idAset, namaAset, modalAwal, TingkatRisiko.MENENGAH);
        setJenisReksaDana(jenisReksaDana);
    }

    public String getJenisReksaDana() {
        return jenisReksaDana;
    }

    public void setJenisReksaDana(String jenis) {
        if (jenis == null || jenis.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis reksa dana tidak boleh kosong.");
        }
        this.jenisReksaDana = jenis.trim();
    }

    private double getPersentaseBulanan(SkenarioPasar skenario) {
        switch (skenario) {
            case BULLISH:
                return 1.5;
            case STAGNAN:
                return 0.5;
            case BEARISH:
                return -0.8;
            default:
                throw new IllegalArgumentException("Skenario pasar tidak dikenali.");
        }
    }

    @Override
    public double hitungSimulasi(SkenarioPasar skenario, int durasiBulan) {
        if (skenario == null) {
            throw new IllegalArgumentException("Skenario pasar tidak boleh null.");
        }
        if (durasiBulan <= 0) {
            throw new IllegalArgumentException("Durasi simulasi minimal 1 bulan.");
        }
        double r = getPersentaseBulanan(skenario);
        double nilaiBaru = getNilaiSekarang() * Math.pow(1.0 + (r / 100.0), durasiBulan);
        setNilaiSekarang(nilaiBaru);
        return nilaiBaru;
    }

    @Override
    public String getJenis() {
        return "REKSADANA";
    }
}
