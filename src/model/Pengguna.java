package model;

/**
 * Merepresentasikan pemilik akun keuangan (single-user) dengan relasi
 * Association 1 : 1 terhadap AkunKeuangan.
 */
public class Pengguna {

    private String nama;
    private TingkatRisiko profilRisikoUtama;
    private final AkunKeuangan akun;

    public Pengguna(String nama, TingkatRisiko profilRisikoUtama, AkunKeuangan akun) {
        setNama(nama);
        setProfilRisikoUtama(profilRisikoUtama);
        if (akun == null) {
            throw new IllegalArgumentException("Akun keuangan tidak boleh null.");
        }
        this.akun = akun;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public TingkatRisiko getProfilRisikoUtama() {
        return profilRisikoUtama;
    }

    public void setProfilRisikoUtama(TingkatRisiko profil) {
        if (profil == null) {
            throw new IllegalArgumentException("Profil risiko utama tidak boleh null.");
        }
        this.profilRisikoUtama = profil;
    }

    public AkunKeuangan getAkun() {
        return akun;
    }

    @Override
    public String toString() {
        return String.format("Pengguna{nama='%s', profilRisiko=%s, %s}",
                nama, profilRisikoUtama, akun);
    }
}
