package frame;

/**
 * Form CRUD untuk tabel keluarga.
 */
public class FrameKeluarga extends FrameTabel {

    public FrameKeluarga() {
        super("Frame Keluarga", "keluarga", "id_keluarga", "Id Keluarga", false,
            new Kolom("nama_keluarga", "Nama Keluarga", false),
            new Kolom("hubungan", "Hubungan", false),
            new Kolom("alamat", "Alamat", false),
            new Kolom("no_telp", "No Telepon", false));
    }

    public static void main(String args[]) {
        tampilkan(FrameKeluarga::new);
    }
}
