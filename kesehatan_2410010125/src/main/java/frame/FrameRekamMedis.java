package frame;

/**
 * Form CRUD untuk tabel rekam_medis.
 * Penilaian luka (ukuran luka sampai jaringan yang edema) diisi angka 1-5.
 */
public class FrameRekamMedis extends FrameTabel {

    public FrameRekamMedis() {
        super("Frame Rekam Medis", "rekam_medis", "id_rm", "Id Rekam Medis", false,
            new Kolom("id_pemesanan", "Id Pemesanan", true),
            new Kolom("keluhan", "Keluhan", false),
            new Kolom("riwayat_keluhan", "Riwayat Keluhan", false),
            new Kolom("riwayat_penyakit", "Riwayat Penyakit", false),
            new Kolom("terapi", "Terapi", false),
            new Kolom("data_pendukung", "Data Pendukung", false),
            new Kolom("lokasi_luka", "Lokasi Luka", false),
            new Kolom("ukuran_luka", "Ukuran Luka (1-5)", false, "1", "2", "3", "4", "5"),
            new Kolom("kedalaman", "Kedalaman (1-5)", false, "1", "2", "3", "4", "5"),
            new Kolom("tepi_luka", "Tepi Luka (1-5)", false, "1", "2", "3", "4", "5"),
            new Kolom("goa", "Goa (1-5)", false, "1", "2", "3", "4", "5"),
            new Kolom("tipe_eksudate", "Tipe Eksudate (1-5)", false, "1", "2", "3", "4", "5"),
            new Kolom("jumlah_eksudate", "Jumlah Eksudate (1-5)", false, "1", "2", "3", "4", "5"),
            new Kolom("warna_kulit_sekitar_luka", "Warna Kulit Sekitar Luka (1-5)", false, "1", "2", "3", "4", "5"),
            new Kolom("jaringan_yang_edema", "Jaringan Yang Edema (1-5)", false, "1", "2", "3", "4", "5"));
    }

    public static void main(String args[]) {
        tampilkan(FrameRekamMedis::new);
    }
}
