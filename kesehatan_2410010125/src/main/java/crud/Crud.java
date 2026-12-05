package crud;

import java.sql.*;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class Crud {
    private String username = "sherifl";
    private String password = "asdf";
    private String urlDatabase = "jdbc:mysql://localhost:3306/klinik_gocare";
    public Connection koneksidb;

    public Crud() {
        try {
            Driver driverku = new com.mysql.cj.jdbc.Driver();
            DriverManager.registerDriver(driverku);
            this.koneksidb = DriverManager.getConnection(urlDatabase, username, password);
            System.out.println("database terkoneksi");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    // isian kosong disimpan sebagai NULL
    private void isiParameter(PreparedStatement perintah, String[] nilai) throws SQLException {
        for (int i = 0; i < nilai.length; i++) {
            if (nilai[i] == null || nilai[i].isBlank()) {
                perintah.setNull(i + 1, Types.VARCHAR);
            } else {
                perintah.setString(i + 1, nilai[i].trim());
            }
        }
    }

    private void tampilKesalahan(Exception e) {
        int kode = e instanceof SQLException sql ? sql.getErrorCode() : 0;
        if (kode == 1062) {
            JOptionPane.showMessageDialog(null, "Data sudah ada (nilai harus unik).\n\n" + e.getMessage());
        } else if (kode == 1452) {
            JOptionPane.showMessageDialog(null, "ID yang diisi tidak ada di tabel lain.\n\n" + e.getMessage());
        } else if (kode == 1451) {
            JOptionPane.showMessageDialog(null, "Data tidak bisa dihapus karena masih dipakai tabel lain.\n\n" + e.getMessage());
        } else if (kode == 1265) {
            JOptionPane.showMessageDialog(null, "Nilai tidak sesuai pilihan (lihat petunjuk di label, misalnya 0/1 atau 1-5).\n\n" + e.getMessage());
        } else if (kode == 1292) {
            JOptionPane.showMessageDialog(null, "Format tanggal atau jam salah (tanggal yyyy-mm-dd, jam hh:mm:ss).\n\n" + e.getMessage());
        } else if (kode == 1366) {
            JOptionPane.showMessageDialog(null, "Isian harus berupa angka.\n\n" + e.getMessage());
        } else {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    public boolean adaData(String tabel, String kolomId, String id) {
        try {
            PreparedStatement cek = this.koneksidb.prepareStatement(
                    "SELECT * FROM " + tabel + " WHERE " + kolomId + "=?");
            cek.setString(1, id);
            return cek.executeQuery().next();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }

    // id kosong = id dibuat otomatis oleh database (auto_increment)
    public boolean simpanData(String tabel, String kolomId, String id, String[] kolom, String[] nilai) {
        try {
            boolean pakaiId = id != null && !id.isBlank();
            if (pakaiId && adaData(tabel, kolomId, id)) {
                JOptionPane.showMessageDialog(null, "data yang dimasukan sudah ada");
                return false;
            }

            StringBuilder daftarKolom = new StringBuilder();
            StringBuilder tanda = new StringBuilder();
            String[] semuaNilai = new String[nilai.length + (pakaiId ? 1 : 0)];
            int posisi = 0;
            if (pakaiId) {
                daftarKolom.append(kolomId);
                tanda.append("?");
                semuaNilai[posisi++] = id;
            }
            for (int i = 0; i < kolom.length; i++) {
                if (posisi > 0) {
                    daftarKolom.append(", ");
                    tanda.append(", ");
                }
                daftarKolom.append(kolom[i]);
                tanda.append("?");
                semuaNilai[posisi++] = nilai[i];
            }

            String sqlSimpan = "INSERT INTO " + tabel + " (" + daftarKolom + ") VALUES (" + tanda + ")";
            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlSimpan);
            isiParameter(perintah, semuaNilai);
            perintah.executeUpdate();
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
            return true;
        } catch (Exception e) {
            tampilKesalahan(e);
            return false;
        }
    }

    public boolean ubahData(String tabel, String kolomId, String id, String[] kolom, String[] nilai) {
        try {
            String set = String.join("=?, ", kolom) + "=?";

            String sqlUbah = "UPDATE " + tabel + " SET " + set + " WHERE " + kolomId + "=?";
            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlUbah);
            String[] semuaNilai = new String[nilai.length + 1];
            System.arraycopy(nilai, 0, semuaNilai, 0, nilai.length);
            semuaNilai[nilai.length] = id;
            isiParameter(perintah, semuaNilai);

            if (perintah.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "data dengan id " + id + " tidak ditemukan");
                return false;
            }
            JOptionPane.showMessageDialog(null, "data berhasil diubah");
            return true;
        } catch (Exception e) {
            tampilKesalahan(e);
            return false;
        }
    }

    public boolean hapusData(String tabel, String kolomId, String id) {
        try {
            String sqlHapus = "DELETE FROM " + tabel + " WHERE " + kolomId + "=?";
            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            perintah.setString(1, id);

            if (perintah.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(null, "data dengan id " + id + " tidak ditemukan");
                return false;
            }
            JOptionPane.showMessageDialog(null, "data berhasil hapus");
            return true;
        } catch (Exception e) {
            tampilKesalahan(e);
            return false;
        }
    }

    // mengembalikan isi kolom untuk satu id, atau null kalau tidak ada
    public String[] cariData(String tabel, String kolomId, String id, String[] kolom) {
        try {
            PreparedStatement cari = this.koneksidb.prepareStatement(
                    "SELECT * FROM " + tabel + " WHERE " + kolomId + "=?");
            cari.setString(1, id);
            ResultSet data = cari.executeQuery();
            if (!data.next()) {
                return null;
            }
            String[] hasil = new String[kolom.length];
            for (int i = 0; i < kolom.length; i++) {
                hasil[i] = data.getString(kolom[i]);
            }
            return hasil;
        } catch (Exception e) {
            return null;
        }
    }

    public DefaultTableModel tampilData(String tabel, String kolomId, String judulId,
            String[] kolom, String[] judul, String kolomRahasia) {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        model.addColumn(judulId);
        for (String j : judul) {
            model.addColumn(j);
        }

        try {
            Statement tampil = this.koneksidb.createStatement();
            ResultSet barisData = tampil.executeQuery(
                    "SELECT * FROM " + tabel + " ORDER BY " + kolomId);
            while (barisData.next()) {
                Object[] isiBaris = new Object[kolom.length + 1];
                isiBaris[0] = barisData.getString(kolomId);
                for (int i = 0; i < kolom.length; i++) {
                    String nilai = barisData.getString(kolom[i]);
                    isiBaris[i + 1] = kolom[i].equals(kolomRahasia) && nilai != null ? "****" : nilai;
                }
                model.addRow(isiBaris);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return model;
    }
}
