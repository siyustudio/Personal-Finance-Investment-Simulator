# Personal Finance and Investment Simulator (Tema D16)

Aplikasi desktop berbasis **Java Swing** untuk proyek Ujian Akhir Semester (UAS) Mata Kuliah **Pemrograman Berorientasi Objek (PBO)**, Program Studi Informatika, Fakultas Teknik, Universitas Siliwangi (Tahun Akademik 2026/2027).

## Anggota Kelompok
- **Hilmi Juliansyah** (257006111080)
- **Yudha Arief Permana** (257006111100)
- **Ridho Fadillah** (257006111114)

## Struktur Paket Aplikasi
```text
PersonalFinanceInvestmentSimulator_D16/
├── src/
│   ├── Main.java                       # Entry point aplikasi
│   ├── exception/
│   │   └── SaldoTidakCukupException.java
│   ├── model/
│   │   ├── AkunKeuangan.java
│   │   ├── AsetInvestasi.java          # Abstract class (implements BisaDisimulasikan)
│   │   ├── BisaDisimulasikan.java      # Interface simulasi
│   │   ├── Deposito.java               # Risiko rendah (+0,5% / +0,4% / +0,3% per bulan)
│   │   ├── JenisTransaksi.java         # Enum PEMASUKAN, PENGELUARAN
│   │   ├── Pengguna.java               # Association 1:1 dengan AkunKeuangan
│   │   ├── ReksaDana.java              # Risiko menengah (+1,5% / +0,5% / -0,8% per bulan)
│   │   ├── Saham.java                  # Risiko tinggi (+4,0% / +0,2% / -3,5% per bulan)
│   │   ├── SkenarioPasar.java          # Enum BULLISH, STAGNAN, BEARISH
│   │   ├── TingkatRisiko.java          # Enum RENDAH, MENENGAH, TINGGI
│   │   └── Transaksi.java              # Immutable cash-flow record (Composition)
│   ├── service/
│   │   └── FileStorageManager.java     # Persistensi CSV UTF-8 (profil.csv, transaksi.csv, aset.csv)
│   └── view/
│       ├── MainFrame.java              # JFrame utama dengan JTabbedPane (2 tab)
│       ├── PanelKeuangan.java          # Tab Keuangan Harian (UC-01 s.d. UC-04)
│       └── PanelPortofolio.java        # Tab Portofolio & Simulasi (UC-05 s.d. UC-07)
└── test/
    └── TestAplikasi.java               # 12 skenario pengujian otomatis (Black-box)
```

## Cara Menjalankan di Command Line (JDK 11 / 17 / 21)

1. **Kompilasi seluruh kode sumber:**
   ```bash
   mkdir -p out
   javac -encoding UTF-8 -d out src/exception/*.java src/model/*.java src/service/*.java src/view/*.java src/Main.java
   ```
2. **Jalankan aplikasi GUI (Java Swing):**
   ```bash
   java -cp out Main
   ```
3. **Jalankan 12 skenario pengujian otomatis:**
   ```bash
   javac -encoding UTF-8 -cp out -d out test/TestAplikasi.java
   java -cp out TestAplikasi
   ```

## Cara Membuka di Apache NetBeans
1. Pilih **File -> New Project -> Java with Ant -> Java Application** (atau *Java with Existing Sources*).
2. Arahkan *Source Package Folders* ke folder `src/`.
3. Set *Main Class* ke `Main` (atau `view.MainFrame`), lalu tekan **F6 (Run Project)**.
4. Data akan tersimpan otomatis di folder `data/` (`profil.csv`, `transaksi.csv`, `aset.csv`).
