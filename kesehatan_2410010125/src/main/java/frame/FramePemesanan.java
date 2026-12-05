package frame;

/**
 * Form CRUD untuk tabel pemesanan.
 */
public class FramePemesanan extends FrameTabel {

    public FramePemesanan() {
        super("Frame Pemesanan", "pemesanan", "id_pemesanan", "Id Pemesanan", false,
            new Kolom("id_jadwal", "Id Jadwal", true),
            new Kolom("hari_pemesanan", "Hari Pemesanan", false),
            new Kolom("jam_pemesanan", "Jam Pemesanan", false),
            new Kolom("tgl_pemesanan", "Tanggal Pemesanan (yyyy-mm-dd)", false),
            new Kolom("biaya_pemesanan", "Biaya Pemesanan", false),
            new Kolom("tgl_bayar", "Tanggal Bayar (yyyy-mm-dd)", false),
            new Kolom("status_pemesanan", "Status Pemesanan (0/1)", true, "0", "1"));
    }

    public static void main(String args[]) {
        tampilkan(FramePemesanan::new);
    }
}
