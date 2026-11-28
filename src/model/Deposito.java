package model;

/**
 * Subclass AsetInvestasi untuk instrumen Deposito (Risiko Rendah).
 * Imbal hasil simulasi per bulan: Bullish +0,5%, Stagnan +0,4%, Bearish +0,3%.
 */
public class Deposito extends AsetInvestasi {

    private double bungaTahunan;

    public Deposito(String idAset, String namaAset, double modalAwal, double bungaTahunan) {
        super(idAset, namaAset, modalAwal, TingkatRisiko.RENDAH);
        setBungaTahunan(bungaTahunan);
    }

    public double getBungaTahunan() {
        return bungaTahunan;
    }

    public void setBungaTahunan(double bunga) {
        if (bunga < 0) {
            throw new IllegalArgumentException("Bunga tahunan deposito tidak boleh negatif.");
        }
        this.bungaTahunan = bunga;
    }

    private double getPersentaseBulanan(SkenarioPasar skenario) {
        switch (skenario) {
            case BULLISH:
                return 0.5;
            case STAGNAN:
                return 0.4;
            case BEARISH:
                return 0.3;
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
        return "DEPOSITO";
    }
}
