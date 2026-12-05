package frame;

/**
 * Form CRUD untuk tabel jadwal_perawat.
 */
public class FrameJadwalPerawat extends FrameTabel {

    public FrameJadwalPerawat() {
        super("Frame Jadwal Perawat", "jadwal_perawat", "id_jadwal", "Id Jadwal", false,
            new Kolom("hari", "Hari", true),
            new Kolom("jam", "Jam (hh:mm:ss)", true),
            new Kolom("status", "Status (0/1)", true, "0", "1"));
    }

    public static void main(String args[]) {
        tampilkan(FrameJadwalPerawat::new);
    }
}
