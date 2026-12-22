-- DATA AWAL (SEED DATA) KLINIK,dOKTER,PASIEN,ANTRIAN

INSERT INTO klinik (id_klinik, nama_klinik, alamat, no_telepon) VALUES
('KLN-01', 'Klinik Utama Sehat', 'Jl. Merdeka No. 10', '081234567801'),
('KLN-02', 'Klinik Harapan Bunda', 'Jl. Sudirman No. 25', '081234567802')
ON CONFLICT (id_klinik) DO NOTHING;

INSERT INTO dokter (id_dokter, id_klinik, nama_dokter, spesialisasi, jenis_kelamin, no_telepon) VALUES
('DOK-01', 'KLN-01', 'dr. Andi Wijaya', 'Umum', 'Laki-laki', '081298765401'),
('DOK-02', 'KLN-01', 'dr. Sari Melati, Sp.A', 'Anak', 'Perempuan', '081298765402'),
('DOK-03', 'KLN-01', 'dr. Budi Santoso, Sp.PD', 'Penyakit Dalam', 'Laki-laki', '081298765403')
ON CONFLICT (id_dokter) DO NOTHING;

INSERT INTO pasien (id_pasien, nik, nama_pasien, jenis_kelamin, tanggal_lahir, no_telepon) VALUES
('PSN-01', '12010120010001', 'Siti Rahma', 'Perempuan', '1999-05-14', '081355550001'),
('PSN-02', '12010120020002', 'Rizky Pratama', 'Laki-laki', '1997-11-22', '081355550002'),
('PSN-03', '12010120030003', 'Dewi Anggraini', 'Perempuan', '2001-08-09', '081355550003')
ON CONFLICT (id_pasien) DO NOTHING;

INSERT INTO antrian (
    id_antrian, id_klinik, id_dokter, id_pasien,
    nomor_antrian, tanggal_antrian, waktu_daftar, status_antrian
) VALUES
('ANT-001', 'KLN-01', 'DOK-01', 'PSN-01', 1, CURRENT_DATE, '08:15:00', 'SELESAI'),
('ANT-002', 'KLN-01', 'DOK-01', 'PSN-02', 2, CURRENT_DATE, '08:30:00', 'DIPANGGIL'),
('ANT-003', 'KLN-01', 'DOK-01', 'PSN-03', 3, CURRENT_DATE, '08:45:00', 'MENUNGGU')
ON CONFLICT (id_antrian) DO NOTHING;
