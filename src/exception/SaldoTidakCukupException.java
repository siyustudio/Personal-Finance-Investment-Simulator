package exception;

/**
 * Custom checked exception yang dilempar ketika nominal pengeluaran atau
 * pembelian aset investasi melebihi saldo kas yang tersedia.
 */
public class SaldoTidakCukupException extends Exception {

    private final double saldoTersedia;
    private final double nominalDiminta;

    public SaldoTidakCukupException(double saldoTersedia, double nominalDiminta) {
        super(String.format(
                "Saldo kas tidak mencukupi. Saldo tersedia: Rp %,.0f, nominal diminta: Rp %,.0f (kekurangan: Rp %,.0f).",
                saldoTersedia, nominalDiminta, (nominalDiminta - saldoTersedia)));
        this.saldoTersedia = saldoTersedia;
        this.nominalDiminta = nominalDiminta;
    }

    public double getSaldoTersedia() {
        return saldoTersedia;
    }

    public double getNominalDiminta() {
        return nominalDiminta;
    }

    public double getKekurangan() {
        return nominalDiminta - saldoTersedia;
    }
}
