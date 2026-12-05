# Kesehatan 2410010125

Aplikasi desktop **Java Swing** untuk mengelola data klinik perawatan luka GoCare: jadwal perawat, pemesanan, rekam medis (termasuk penilaian luka), obat, obat yang diberikan pada rekam medis, dan data keluarga. Semua data disimpan di database **MySQL** `klinik_gocare`.

| | |
|---|---|
| **Nama** | Dony Hares Subrata |
| **NPM** | 2410010125 |

Singkatnya, aplikasi ini adalah kumpulan **form CRUD** (Create, Read, Update, Delete). Setiap form mewakili satu tabel di database. Lewat form itu pengguna bisa menambah, melihat, mengubah, dan menghapus data.

---

## Fitur

Halaman utama berisi 6 tombol. Setiap tombol membuka form untuk satu tabel:

| Form | Tabel database | Isi data |
|---|---|---|
| Form Jadwal Perawat | `jadwal_perawat` | Jadwal perawat: hari, jam, status (0/1) |
| Form Pemesanan | `pemesanan` | Pemesanan layanan berdasarkan jadwal: hari, jam, tanggal, biaya, tanggal bayar, status (0/1) |
| Form Rekam Medis | `rekam_medis` | Keluhan, riwayat, terapi, lokasi luka, dan 8 nilai penilaian luka (1-5) per pemesanan |
| Form Rekam Medis Obat | `rm_obat` | Penghubung: obat apa saja yang diberikan pada satu rekam medis |
| Form Obat | `obat` | Daftar obat beserta keterangannya |
| Form Keluarga | `keluarga` | Data keluarga: nama, hubungan, alamat, nomor telepon |

### Hubungan antar tabel

```
jadwal_perawat ──< pemesanan ──< rekam_medis ──< rm_obat >── obat

keluarga   (berdiri sendiri, tidak terhubung ke tabel lain)
```

`A ──< B` artinya satu data A bisa punya banyak data B. Contoh: satu pemesanan bisa punya banyak rekam medis.

---

## Teknologi

- **Java 25** (memakai `record` dan *pattern matching* `instanceof`)
- **Java Swing** untuk tampilan, dengan tema Nimbus
- **MySQL** dan driver `mysql-connector-java` 8.0.33
- **Maven** untuk build

---

## Struktur Proyek

```
kesehatan_2410010125/
├── pom.xml                         # Konfigurasi Maven
└── src/main/java/
    ├── praktekpbo2_dony/
    │   └── Praktekpbo2_Dony.java      # Titik masuk program (main)
    ├── crud/
    │   └── Crud.java                  # Koneksi database dan semua query SQL
    └── frame/
        ├── FrameUtama.java            # Halaman utama (menu tombol)
        ├── FrameTabel.java            # Kerangka umum semua form CRUD
        ├── Kolom.java                 # Definisi satu isian form
        ├── SkalaFont.java             # Ukuran tulisan ikut ukuran jendela
        └── Frame*.java                # 6 form, satu untuk setiap tabel
```

---

## Cara Kerja

### 1. Program dimulai

`Praktekpbo2_Dony.main()` memanggil `FrameUtama.main()`. Fungsi ini memasang tema Nimbus lalu menampilkan **Halaman Utama**.

### 2. Halaman Utama (`FrameUtama`)

Daftar menu disimpan dalam array `DAFTAR_MENU`. Setiap menu berisi judul tombol dan cara membuat form-nya. Tombol disusun dua kolom. Saat tombol diklik, form dibuka dengan ukuran dan posisi yang sama dengan halaman utama, termasuk saat layar penuh.

### 3. Satu kerangka untuk semua form (`FrameTabel`)

Keenam form **tidak ditulis satu per satu**. Semuanya mewarisi kelas abstrak `FrameTabel`. Setiap form cukup menyebutkan:

- judul jendela,
- nama tabel,
- nama kolom ID dan labelnya,
- apakah ID dibuat otomatis oleh database (`true`) atau diketik sendiri (`false`),
- daftar kolom (`Kolom`): nama kolom di database, label, apakah wajib diisi, dan (untuk kolom ENUM) nilai yang boleh diisi.

Contoh lengkap satu form, `FrameJadwalPerawat.java`:

```java
super("Frame Jadwal Perawat", "jadwal_perawat", "id_jadwal", "Id Jadwal", false,
    new Kolom("hari", "Hari", true),
    new Kolom("jam", "Jam (hh:mm:ss)", true),
    new Kolom("status", "Status (0/1)", true, "0", "1"));
```

Dari data itu, `FrameTabel` membuat tampilan secara otomatis:

1. Judul di bagian atas.
2. Satu baris label dan kotak isian untuk setiap kolom. Kolom wajib diberi tanda `*`. Kolom bernama `password` memakai kotak sandi (`JPasswordField`).
3. Jika isian lebih dari 10 (seperti Form Rekam Medis), isian dibagi menjadi dua kolom supaya jendela tidak terlalu tinggi, dan tabel di bawah bisa digeser ke samping.
4. Tombol **SIMPAN**, **UBAH**, dan **HAPUS**.
5. Tabel berisi semua data di bagian bawah.

Kolom diberi tanda wajib (`*`) jika kolom itu `NOT NULL` di `klinik_gocare.sql`.

### 4. Jenis ID

Di database `klinik_gocare`, sebagian besar ID berupa **teks** (`varchar`), misalnya `J01` atau `RM01`, dan harus diketik sendiri. Hanya `rm_obat.id` yang berupa angka `AUTO_INCREMENT`.

| Form | Kolom ID | Cara mengisi |
|---|---|---|
| Jadwal Perawat, Pemesanan, Rekam Medis, Obat, Keluarga | `id_jadwal`, `id_pemesanan`, `id_rm`, `id_obat`, `id_keluarga` | Teks, **wajib** diketik |
| Rekam Medis Obat | `id` | Angka, boleh dikosongkan saat simpan (dibuat otomatis) |

### 5. Alur penggunaan form

| Aksi | Yang terjadi |
|---|---|
| **Membuka form** | Semua data tabel diambil (`SELECT * ... ORDER BY id`) dan ditampilkan di tabel. |
| **Klik baris tabel** | Data baris itu dimuat ke kotak isian. |
| **Mengetik ID** | Jika ID ada di database, isian langsung terisi otomatis. |
| **SIMPAN** | Memeriksa ID, isian wajib, dan nilai pilihan (misalnya status harus 0 atau 1). Jika ID sudah ada, data ditolak. Setelah berhasil, form dikosongkan dan tabel dimuat ulang. |
| **UBAH** | ID wajib diisi. Data dengan ID itu diperbarui. |
| **HAPUS** | ID wajib diisi. Ada konfirmasi "Yakin hapus?" sebelum data dihapus. |

### 6. Lapisan database (`Crud`)

Kelas `Crud` menangani koneksi ke MySQL dan menyusun query SQL secara dinamis dari nama tabel dan kolom yang diberikan form:

- `simpanData()` → `INSERT INTO ...`
- `ubahData()` → `UPDATE ... SET ... WHERE id = ?`
- `hapusData()` → `DELETE FROM ... WHERE id = ?`
- `cariData()` → mengambil satu baris berdasarkan ID
- `tampilData()` → mengambil semua baris untuk ditampilkan di `JTable`

Nilai isian dikirim dengan `PreparedStatement`, jadi aman dari SQL injection. Isian kosong disimpan sebagai `NULL`.

Pesan kesalahan MySQL diubah menjadi pesan yang mudah dipahami:

| Kode error MySQL | Pesan yang ditampilkan |
|---|---|
| 1062 | Data sudah ada (nilai harus unik) |
| 1452 | ID yang diisi tidak ada di tabel lain (foreign key tidak valid) |
| 1451 | Data tidak bisa dihapus karena masih dipakai tabel lain |
| 1265 | Nilai tidak sesuai pilihan |
| 1292 | Format tanggal atau jam salah |
| 1366 | Isian harus berupa angka |

### 7. Tulisan ikut membesar (`SkalaFont`)

Saat jendela diperbesar, misalnya ke layar penuh, `SkalaFont` memperbesar semua tulisan dan tinggi baris tabel sesuai ukuran jendela, sampai maksimal 1,8 kali ukuran awal. Ukuran awal jendela menjadi ukuran terkecil.

---

## Cara Menjalankan

### Prasyarat

- JDK 25
- Maven
- Server MySQL di `localhost:3306`

### Langkah-langkah

1. **Siapkan database.** Buat database `klinik_gocare` lalu impor `klinik_gocare.sql` (ada di folder induk proyek ini):
   ```bash
   mysql -u <username> -p -e "CREATE DATABASE klinik_gocare CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci"
   mysql -u <username> -p klinik_gocare < klinik_gocare.sql
   ```

2. **Atur koneksi.** Ubah username dan password MySQL di `src/main/java/crud/Crud.java`:
   ```java
   private String username = "...";
   private String password = "...";
   private String urlDatabase = "jdbc:mysql://localhost:3306/klinik_gocare";
   ```

3. **Jalankan aplikasi:**
   ```bash
   mvn compile exec:java
   ```
   Atau buat file JAR terlebih dahulu:
   ```bash
   mvn package
   java -cp target/kesehatan_2410010125-1.0-SNAPSHOT.jar:<path-ke-mysql-connector.jar> praktekpbo2_dony.Praktekpbo2_Dony
   ```
   (JAR hasil `mvn package` tidak memuat driver MySQL, jadi driver perlu ditambahkan ke classpath.)

Setiap form juga punya `main()` sendiri, jadi satu form bisa dijalankan langsung untuk pengujian, misalnya `FrameObat`.

---

## Menambah Form Baru

Karena semua form memakai `FrameTabel`, menambah form untuk tabel baru cukup dengan dua langkah:

1. Buat kelas baru, misalnya `FramePasien.java`:
   ```java
   package frame;

   public class FramePasien extends FrameTabel {
       public FramePasien() {
           super("Frame Pasien", "pasien", "id_pasien", "Id Pasien", false,
               new Kolom("nama_pasien", "Nama Pasien", true),
               new Kolom("jenis_kelamin", "Jenis Kelamin (L/P)", false, "L", "P"));
       }

       public static void main(String args[]) {
           tampilkan(FramePasien::new);
       }
   }
   ```
2. Tambahkan menunya di `DAFTAR_MENU` dalam `FrameUtama.java`:
   ```java
   new Menu("Form Pasien", FramePasien::new),
   ```

Tampilan, validasi, dan query SQL langsung tersedia tanpa kode tambahan.

---

## Catatan dan Keterbatasan

- Username dan password database ditulis langsung di kode (`Crud.java`), bukan di file konfigurasi.
- Belum ada fitur login.
- Database belum punya tabel pasien dan perawat, jadi pemesanan dan rekam medis belum tercatat milik pasien atau perawat tertentu. Tabel `keluarga` juga belum terhubung ke tabel lain.
- Kolom yang berhubungan dengan tabel lain (misalnya `Id Jadwal`) diisi dengan mengetik ID, bukan memilih dari daftar.
- Format tanggal harus `yyyy-mm-dd`, format jam `hh:mm:ss`.

---

## Pembuat

**Dony Hares Subrata**, NPM **2410010125**

---

## Lisensi

Proyek ini memakai [Lisensi MIT](LICENSE). Hak cipta © 2026 Dony Hares Subrata.
