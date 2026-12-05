-- Dummy data untuk database klinik_gocare (proyek kesehatan_2410010125)
-- Semua id dummy memakai nomor 101 ke atas (JDW101, PSN101, RM101, OBT101, KLG101, rm_obat.id 101)
-- supaya tidak bentrok dengan data yang sudah ada.
--
-- File ini bisa diimpor berulang kali: data dummy lama dihapus dulu (hanya id dummy di bawah),
-- lalu diisi ulang. Data lain yang Anda masukkan sendiri tidak ikut terhapus.
--
-- Jalankan: mysql -u sherifl -p klinik_gocare < dummy_data.sql
--
-- Arti nilai:
--   jadwal_perawat.status      : 1 = aktif, 0 = tidak aktif
--   pemesanan.status_pemesanan : 1 = sudah dibayar, 0 = belum dibayar
--   penilaian luka (1-5)       : 1 = paling baik, 5 = paling parah

START TRANSACTION;

-- =========================================================
-- Hapus data dummy lama (urutan anak -> induk karena foreign key)
-- =========================================================

DELETE FROM rm_obat        WHERE id BETWEEN 101 AND 117;
DELETE FROM rekam_medis    WHERE id_rm IN ('RM101','RM102','RM103','RM104','RM105','RM106','RM107');
DELETE FROM pemesanan      WHERE id_pemesanan IN ('PSN101','PSN102','PSN103','PSN104','PSN105','PSN106','PSN107','PSN108','PSN109','PSN110');
DELETE FROM jadwal_perawat WHERE id_jadwal IN ('JDW101','JDW102','JDW103','JDW104','JDW105','JDW106','JDW107','JDW108');
DELETE FROM obat           WHERE id_obat IN ('OBT101','OBT102','OBT103','OBT104','OBT105','OBT106','OBT107','OBT108','OBT109');
DELETE FROM keluarga       WHERE id_keluarga IN ('KLG101','KLG102','KLG103','KLG104','KLG105','KLG106','KLG107','KLG108');

-- =========================================================
-- Jadwal perawat
-- =========================================================

INSERT INTO jadwal_perawat (id_jadwal, hari, jam, status) VALUES
('JDW101', 'Senin',  '08:00:00', '1'),
('JDW102', 'Senin',  '13:00:00', '1'),
('JDW103', 'Selasa', '09:00:00', '1'),
('JDW104', 'Rabu',   '08:00:00', '1'),
('JDW105', 'Kamis',  '10:00:00', '1'),
('JDW106', 'Jumat',  '14:00:00', '1'),
('JDW107', 'Sabtu',  '09:00:00', '1'),
('JDW108', 'Minggu', '10:00:00', '0');

-- =========================================================
-- Pemesanan (hari dan jam sesuai jadwal yang dipilih)
-- =========================================================

INSERT INTO pemesanan (id_pemesanan, id_jadwal, hari_pemesanan, jam_pemesanan, tgl_pemesanan, biaya_pemesanan, tgl_bayar, status_pemesanan) VALUES
('PSN101', 'JDW101', 'Senin',  '08:00', '2026-11-23', 150000, '2026-11-23', '1'),
('PSN102', 'JDW103', 'Selasa', '09:00', '2026-11-24', 175000, '2026-11-24', '1'),
('PSN103', 'JDW104', 'Rabu',   '08:00', '2026-11-25', 150000, '2026-11-25', '1'),
('PSN104', 'JDW105', 'Kamis',  '10:00', '2026-11-26', 200000, '2026-11-27', '1'),
('PSN105', 'JDW106', 'Jumat',  '14:00', '2026-11-27', 150000, '2026-11-27', '1'),
('PSN106', 'JDW102', 'Senin',  '13:00', '2026-11-30', 175000, '2026-11-30', '1'),
('PSN107', 'JDW107', 'Sabtu',  '09:00', '2026-12-05', 250000, '2026-12-05', '1'),
('PSN108', 'JDW101', 'Senin',  '08:00', '2026-12-07', 150000, NULL,         '0'),
('PSN109', 'JDW104', 'Rabu',   '08:00', '2026-12-09', 175000, NULL,         '0'),
('PSN110', 'JDW105', 'Kamis',  '10:00', '2026-12-10', 200000, NULL,         '0');

-- =========================================================
-- Rekam medis (hanya untuk pemesanan yang sudah dilayani)
-- =========================================================

INSERT INTO rekam_medis (id_rm, id_pemesanan, keluhan, riwayat_keluhan, riwayat_penyakit, terapi, data_pendukung, lokasi_luka,
                         ukuran_luka, kedalaman, tepi_luka, goa, tipe_eksudate, jumlah_eksudate, warna_kulit_sekitar_luka, jaringan_yang_edema) VALUES
('RM101', 'PSN101', 'Luka di telapak kaki kanan tidak kunjung sembuh', 'Luka muncul sejak 3 minggu lalu setelah tertusuk paku',
 'Diabetes melitus tipe 2', 'Perawatan luka modern (moist wound healing)', 'GDS 245 mg/dL', 'Telapak kaki kanan',
 '3', '3', '3', '2', '3', '3', '2', '2'),
('RM102', 'PSN102', 'Luka lecet bernanah di betis kiri', 'Luka akibat jatuh dari motor 1 minggu lalu',
 'Tidak ada', 'Debridement dan pembalutan luka', 'Suhu tubuh 37,8 C', 'Betis kiri',
 '2', '2', '2', '1', '3', '3', '2', '2'),
('RM103', 'PSN103', 'Luka tekan di punggung bawah', 'Pasien tirah baring 2 bulan setelah stroke',
 'Stroke, hipertensi', 'Perawatan luka dan alih baring tiap 2 jam', 'TD 150/90 mmHg', 'Sakrum',
 '4', '4', '3', '3', '4', '4', '3', '3'),
('RM104', 'PSN104', 'Luka bakar di lengan kanan', 'Terkena minyak panas 5 hari lalu',
 'Tidak ada', 'Perawatan luka bakar dengan krim dan kasa steril', 'Luas luka bakar sekitar 3%', 'Lengan bawah kanan',
 '2', '2', '1', '1', '2', '2', '3', '2'),
('RM105', 'PSN105', 'Luka jahitan operasi terasa nyeri dan basah', 'Operasi usus buntu 10 hari lalu',
 'Apendisitis', 'Perawatan luka pasca operasi dan angkat jahitan', 'Leukosit 11.000/uL', 'Perut kanan bawah',
 '2', '1', '2', '1', '2', '2', '2', '2'),
('RM106', 'PSN106', 'Luka di ibu jari kaki kiri menghitam', 'Luka kecil sejak 1 bulan lalu, makin melebar',
 'Diabetes melitus tipe 2, neuropati', 'Perawatan luka dan rujukan ke dokter bedah', 'HbA1c 9,2%', 'Ibu jari kaki kiri',
 '4', '4', '4', '3', '4', '3', '4', '3'),
('RM107', 'PSN107', 'Kontrol luka kaki diabetes', 'Lanjutan perawatan luka telapak kaki kanan',
 'Diabetes melitus tipe 2', 'Moist wound healing, ganti balutan 3 hari sekali', 'GDS 180 mg/dL', 'Telapak kaki kanan',
 '2', '2', '2', '1', '2', '2', '1', '1');

-- =========================================================
-- Obat
-- =========================================================

INSERT INTO obat (id_obat, nama_obat, ket_obat) VALUES
('OBT101', 'Metronidazole 500 mg',      'Antibiotik untuk infeksi bakteri anaerob, mengurangi bau luka'),
('OBT102', 'Amoxicillin 500 mg',        'Antibiotik spektrum luas'),
('OBT103', 'Paracetamol 500 mg',        'Pereda nyeri dan penurun demam'),
('OBT104', 'Asam Mefenamat 500 mg',     'Pereda nyeri'),
('OBT105', 'Salep Gentamicin 0,1%',     'Antibiotik oles untuk luka'),
('OBT106', 'Silver Sulfadiazine 1%',    'Krim untuk luka bakar'),
('OBT107', 'Povidone Iodine 10%',       'Antiseptik pembersih luka'),
('OBT108', 'NaCl 0,9%',                 'Cairan pencuci luka'),
('OBT109', 'Hydrogel',                  'Menjaga kelembapan luka');

-- =========================================================
-- Obat yang diberikan pada rekam medis
-- =========================================================

INSERT INTO rm_obat (id, id_rm, id_obat) VALUES
(101, 'RM101', 'OBT108'),
(102, 'RM101', 'OBT109'),
(103, 'RM101', 'OBT103'),
(104, 'RM102', 'OBT107'),
(105, 'RM102', 'OBT105'),
(106, 'RM102', 'OBT102'),
(107, 'RM103', 'OBT108'),
(108, 'RM103', 'OBT109'),
(109, 'RM104', 'OBT106'),
(110, 'RM104', 'OBT103'),
(111, 'RM105', 'OBT107'),
(112, 'RM105', 'OBT104'),
(113, 'RM106', 'OBT101'),
(114, 'RM106', 'OBT108'),
(115, 'RM106', 'OBT103'),
(116, 'RM107', 'OBT108'),
(117, 'RM107', 'OBT109');

-- =========================================================
-- Keluarga
-- =========================================================

INSERT INTO keluarga (id_keluarga, nama_keluarga, hubungan, alamat, no_telp) VALUES
('KLG101', 'Rahmat Hidayat',  'Anak',      'Jl. A. Yani Km 4, Banjarmasin',        '081251230101'),
('KLG102', 'Siti Aminah',     'Istri',     'Jl. Veteran No. 12, Banjarmasin',      '081251230102'),
('KLG103', 'Muhammad Rizki',  'Cucu',      'Kel. Sungai Miai, Banjarmasin Utara',  '081251230103'),
('KLG104', 'Nurul Hasanah',   'Anak',      'Jl. Pramuka Komp. Persada, Banjarmasin','081251230104'),
('KLG105', 'Abdul Gani',      'Suami',     'Kec. Gambut, Kabupaten Banjar',        '081251230105'),
('KLG106', 'Fitri Handayani', 'Menantu',   'Kel. Landasan Ulin, Banjarbaru',       '081251230106'),
('KLG107', 'Yusuf Mansur',    'Saudara',   'Kec. Martapura, Kabupaten Banjar',     '081251230107'),
('KLG108', 'Lina Marlina',    'Orang Tua', 'Jl. Sultan Adam No. 30, Banjarmasin',  '081251230108');

COMMIT;
