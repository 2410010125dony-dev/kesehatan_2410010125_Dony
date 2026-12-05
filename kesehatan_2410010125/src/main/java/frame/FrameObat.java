package frame;

/**
 * Form CRUD untuk tabel obat.
 */
public class FrameObat extends FrameTabel {

    public FrameObat() {
        super("Frame Obat", "obat", "id_obat", "Id Obat", false,
            new Kolom("nama_obat", "Nama Obat", true),
            new Kolom("ket_obat", "Keterangan Obat", false));
    }

    public static void main(String args[]) {
        tampilkan(FrameObat::new);
    }
}
