package model;

/**
 * Subclass AsetInvestasi untuk instrumen Saham (Risiko Tinggi).
 * Imbal hasil simulasi per bulan: Bullish +4,0%, Stagnan +0,2%, Bearish -3,5%.
 */
public class Saham extends AsetInvestasi {

    private String kodeEmiten;

    public Saham(String idAset, String namaAset, double modalAwal, String kodeEmiten) {
        super(idAset, namaAset, modalAwal, TingkatRisiko.TINGGI);
        setKodeEmiten(kodeEmiten);
    }

    public String getKodeEmiten() {
        return kodeEmiten;
    }

    public void setKodeEmiten(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode emiten saham tidak boleh kosong.");
        }
        this.kodeEmiten = kode.trim().toUpperCase();
    }

    private double getPersentaseBulanan(SkenarioPasar skenario) {
        switch (skenario) {
            case BULLISH:
                return 4.0;
            case STAGNAN:
                return 0.2;
            case BEARISH:
                return -3.5;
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
        return "SAHAM";
    }
}
