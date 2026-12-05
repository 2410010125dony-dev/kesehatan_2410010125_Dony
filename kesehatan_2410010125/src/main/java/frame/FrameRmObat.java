package frame;

/**
 * Form CRUD untuk tabel rm_obat (obat yang diberikan pada satu rekam medis).
 */
public class FrameRmObat extends FrameTabel {

    public FrameRmObat() {
        super("Frame Rekam Medis Obat", "rm_obat", "id", "Id", true,
            new Kolom("id_rm", "Id Rekam Medis", true),
            new Kolom("id_obat", "Id Obat", true));
    }

    public static void main(String args[]) {
        tampilkan(FrameRmObat::new);
    }
}
