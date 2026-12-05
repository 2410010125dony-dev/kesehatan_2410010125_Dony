package frame;

/**
 * Satu isian pada form: nama kolom di database, teks label, apakah wajib diisi,
 * dan (untuk kolom ENUM) daftar nilai yang boleh diisi.
 */
public record Kolom(String nama, String label, boolean wajib, String... pilihan) {

    // pilihan kosong = isian bebas
    public boolean bolehDiisi(String nilai) {
        return pilihan.length == 0 || nilai.isBlank() || java.util.List.of(pilihan).contains(nilai.trim());
    }
}
