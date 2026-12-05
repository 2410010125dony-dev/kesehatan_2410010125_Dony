package frame;

import crud.Crud;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Tampilan dasar semua form CRUD: judul, baris label + isian, tombol
 * SIMPAN / UBAH / HAPUS, lalu tabel data di bawahnya.
 */
public abstract class FrameTabel extends javax.swing.JFrame {

    private static final java.awt.Font FONT_JUDUL = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18);
    private static final java.awt.Font FONT_LABEL = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 15);
    private static final java.awt.Font FONT_TOMBOL = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14);
    private static final java.awt.Font FONT_ISIAN = new java.awt.Font("Segoe UI", 0, 14);

    // lebar terbesar isian dan tombol, supaya tidak menempel ke tepi saat layar penuh
    private static final int LEBAR_MAKS_ISIAN = 750;
    private static final int LEBAR_MAKS_TOMBOL = 240;

    // form dengan isian lebih dari ini dibagi jadi dua kolom supaya tidak terlalu tinggi
    private static final int BATAS_SATU_KOLOM = 10;
    // tabel dengan kolom lebih dari ini bisa digeser ke samping, setiap kolom selebar LEBAR_KOLOM_TABEL
    private static final int BATAS_KOLOM_TABEL = 10;
    private static final int LEBAR_KOLOM_TABEL = 150;

    private final String tabel;
    private final String kolomId;
    private final String labelId;
    private final boolean idOtomatis;
    private final Kolom[] daftarKolom;
    private final String[] namaKolom;
    private final String[] judulKolom;

    private final Crud Perintah;
    private JTextField TxtId;
    private JTextField[] TxtIsian;
    private JTable TableData;

    /**
     * @param idOtomatis true kalau ID berupa angka AUTO_INCREMENT (boleh dikosongkan saat simpan),
     *                   false kalau ID berupa teks yang wajib diketik sendiri
     */
    protected FrameTabel(String judul, String tabel, String kolomId, String labelId,
            boolean idOtomatis, Kolom... daftarKolom) {
        this.tabel = tabel;
        this.kolomId = kolomId;
        this.labelId = labelId;
        this.idOtomatis = idOtomatis;
        this.daftarKolom = daftarKolom;
        this.namaKolom = new String[daftarKolom.length];
        this.judulKolom = new String[daftarKolom.length];
        for (int i = 0; i < daftarKolom.length; i++) {
            namaKolom[i] = daftarKolom[i].nama();
            judulKolom[i] = daftarKolom[i].label();
        }

        setTitle(judul);
        initComponents(judul);
        Perintah = new Crud();
        tampilData();
        this.setLocationRelativeTo(null);
    }

    private void tampilData() {
        TableData.setModel(Perintah.tampilData(tabel, kolomId, labelId, namaKolom, judulKolom, "password"));
        if (TableData.getColumnCount() > BATAS_KOLOM_TABEL) {
            TableData.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            for (int i = 0; i < TableData.getColumnCount(); i++) {
                TableData.getColumnModel().getColumn(i).setPreferredWidth(LEBAR_KOLOM_TABEL);
            }
        }
    }

    private void initComponents(String judul) {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        JLabel jLabelJudul = new JLabel(judul);
        jLabelJudul.setFont(FONT_JUDUL);

        JLabel[] jLabel = new JLabel[daftarKolom.length + 1];
        jLabel[0] = new JLabel(labelId + (idOtomatis ? " (kosongkan = otomatis)" : " *"));
        TxtId = new JTextField();
        TxtId.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                TxtIdKeyReleased();
            }
        });

        TxtIsian = new JTextField[daftarKolom.length];
        for (int i = 0; i < daftarKolom.length; i++) {
            Kolom k = daftarKolom[i];
            jLabel[i + 1] = new JLabel(k.label() + (k.wajib() ? " *" : ""));
            TxtIsian[i] = k.nama().equals("password") ? new JPasswordField() : new JTextField();
        }

        for (JLabel label : jLabel) {
            label.setFont(FONT_LABEL);
        }
        TxtId.setFont(FONT_ISIAN);
        for (JTextField isian : TxtIsian) {
            isian.setFont(FONT_ISIAN);
        }

        JButton jButtonSimpan = new JButton("SIMPAN");
        jButtonSimpan.addActionListener(evt -> jButtonSimpanActionPerformed());
        JButton jButtonUbah = new JButton("UBAH");
        jButtonUbah.addActionListener(evt -> jButtonUbahActionPerformed());
        JButton jButtonHapus = new JButton("HAPUS");
        jButtonHapus.addActionListener(evt -> jButtonHapusActionPerformed());
        jButtonSimpan.setFont(FONT_TOMBOL);
        jButtonUbah.setFont(FONT_TOMBOL);
        jButtonHapus.setFont(FONT_TOMBOL);

        TableData = new JTable();
        TableData.getTableHeader().setReorderingAllowed(false);
        TableData.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TableDataMouseClicked();
            }
        });
        JScrollPane jScrollPane1 = new JScrollPane(TableData);

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        JTextField[] semuaIsian = new JTextField[TxtIsian.length + 1];
        semuaIsian[0] = TxtId;
        System.arraycopy(TxtIsian, 0, semuaIsian, 1, TxtIsian.length);

        // isian diisi per kolom dari atas ke bawah: kolom kiri dulu, lalu kolom kanan
        int jumlahKolomForm = semuaIsian.length > BATAS_SATU_KOLOM ? 2 : 1;
        int barisPerKolom = (semuaIsian.length + jumlahKolomForm - 1) / jumlahKolomForm;
        int jarakBaris = jumlahKolomForm > 1 ? 12 : 18;

        GroupLayout.SequentialGroup kolomForm = layout.createSequentialGroup();
        for (int k = 0; k < jumlahKolomForm; k++) {
            GroupLayout.ParallelGroup kolomLabel = layout.createParallelGroup(GroupLayout.Alignment.LEADING);
            GroupLayout.ParallelGroup kolomIsian = layout.createParallelGroup(GroupLayout.Alignment.LEADING);
            int akhir = Math.min(semuaIsian.length, (k + 1) * barisPerKolom);
            for (int i = k * barisPerKolom; i < akhir; i++) {
                kolomLabel.addComponent(jLabel[i]);
                kolomIsian.addComponent(semuaIsian[i], 236, 236, LEBAR_MAKS_ISIAN);
            }
            if (k > 0) {
                kolomForm.addGap(50, 50, 50);
            }
            kolomForm.addGroup(kolomLabel)
                    .addGap(40, 40, 40)
                    .addGroup(kolomIsian);
        }

        GroupLayout.SequentialGroup barisForm = layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelJudul)
                .addGap(33, 33, 33);
        for (int b = 0; b < barisPerKolom; b++) {
            if (b > 0) {
                barisForm.addGap(jarakBaris, jarakBaris, jarakBaris);
            }
            GroupLayout.ParallelGroup baris = layout.createParallelGroup(GroupLayout.Alignment.BASELINE);
            for (int k = 0; k < jumlahKolomForm; k++) {
                int i = k * barisPerKolom + b;
                if (i < semuaIsian.length) {
                    baris.addComponent(jLabel[i])
                        .addComponent(semuaIsian[i], GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE);
                }
            }
            barisForm.addGroup(baris);
        }

        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(71, 71, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                    .addGroup(kolomForm)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButtonSimpan, 142, 142, LEBAR_MAKS_TOMBOL)
                        .addGap(30, 30, 30)
                        .addComponent(jButtonUbah, 142, 142, LEBAR_MAKS_TOMBOL)
                        .addGap(30, 30, 30)
                        .addComponent(jButtonHapus, 142, 142, LEBAR_MAKS_TOMBOL)))
                .addGap(68, 68, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabelJudul)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(barisForm
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                    .addComponent(jButtonSimpan)
                    .addComponent(jButtonUbah)
                    .addComponent(jButtonHapus))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, GroupLayout.DEFAULT_SIZE, 196, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        // ukuran awal jadi ukuran terkecil; jendela bisa diperbesar sampai layar penuh
        setMinimumSize(getSize());
        SkalaFont.pasang(this);
    }

    private String[] ambilIsian() {
        String[] nilai = new String[TxtIsian.length];
        for (int i = 0; i < TxtIsian.length; i++) {
            nilai[i] = TxtIsian[i].getText();
        }
        return nilai;
    }

    // mengembalikan false dan memberi tahu pengguna kalau ada isian wajib yang kosong
    // atau isian pilihan (ENUM) yang nilainya tidak ada di daftar
    private boolean cekIsianWajib() {
        for (int i = 0; i < daftarKolom.length; i++) {
            Kolom k = daftarKolom[i];
            String nilai = TxtIsian[i].getText();
            if (k.wajib() && nilai.isBlank()) {
                JOptionPane.showMessageDialog(null, k.label() + " Belum Diisi");
                TxtIsian[i].requestFocus();
                return false;
            }
            // MySQL menganggap angka di luar daftar ENUM sebagai nomor urut, jadi harus dicek di sini
            if (!k.bolehDiisi(nilai)) {
                JOptionPane.showMessageDialog(null, k.label() + " harus salah satu dari: "
                        + String.join(", ", k.pilihan()));
                TxtIsian[i].requestFocus();
                return false;
            }
        }
        return true;
    }

    // saatSimpan: ID otomatis boleh kosong saat simpan, ID teks harus selalu diisi
    private boolean cekId(boolean saatSimpan) {
        String id = TxtId.getText().trim();
        if (id.isEmpty()) {
            if (saatSimpan && idOtomatis) {
                return true;
            }
            JOptionPane.showMessageDialog(null, saatSimpan
                    ? labelId + " Belum Diisi"
                    : "Silahkan Pilih Data Terlebih Dahulu");
            TxtId.requestFocus();
            return false;
        }
        if (idOtomatis && !id.matches("\\d+")) {
            JOptionPane.showMessageDialog(null, labelId + " harus berupa angka");
            TxtId.requestFocus();
            return false;
        }
        return true;
    }

    private void kosongkanForm() {
        TxtId.setText(null);
        for (JTextField isian : TxtIsian) {
            isian.setText(null);
        }
        TableData.clearSelection();
        TxtId.requestFocus();
    }

    private void isiForm(String id) {
        String[] data = Perintah.cariData(tabel, kolomId, id, namaKolom);
        if (data != null) {
            TxtId.setText(id);
            for (int i = 0; i < TxtIsian.length; i++) {
                TxtIsian[i].setText(data[i]);
            }
        }
    }

    private void jButtonSimpanActionPerformed() {
        if (cekId(true) && cekIsianWajib()) {
            if (Perintah.simpanData(tabel, kolomId, TxtId.getText().trim(), namaKolom, ambilIsian())) {
                kosongkanForm();
                tampilData();
            }
        }
    }

    private void jButtonUbahActionPerformed() {
        if (cekId(false) && cekIsianWajib()) {
            if (Perintah.ubahData(tabel, kolomId, TxtId.getText().trim(), namaKolom, ambilIsian())) {
                tampilData();
            }
        }
    }

    private void jButtonHapusActionPerformed() {
        if (cekId(false)) {
            String id = TxtId.getText().trim();
            int jawab = JOptionPane.showConfirmDialog(null,
                    "Yakin hapus data dengan " + labelId + " " + id + "?", "Hapus Data",
                    JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION && Perintah.hapusData(tabel, kolomId, id)) {
                kosongkanForm();
                tampilData();
            }
        }
    }

    private void TxtIdKeyReleased() {
        String id = TxtId.getText().trim();
        if (idOtomatis ? id.matches("\\d+") : !id.isEmpty()) {
            isiForm(id);
        }
    }

    private void TableDataMouseClicked() {
        int baris = TableData.getSelectedRow();
        if (baris >= 0) {
            isiForm(TableData.getValueAt(baris, 0).toString());
        }
    }

    protected static void tampilkan(java.util.function.Supplier<? extends javax.swing.JFrame> buatFrame) {
        FrameUtama.pasangNimbus();
        java.awt.EventQueue.invokeLater(() -> buatFrame.get().setVisible(true));
    }
}
