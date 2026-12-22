-- QUERY OPERASIONAL & LAPORAN ANTRIAN KLINIK 


-- 1. Tambah antrian baru
INSERT INTO antrian (
    id_antrian, id_klinik, id_dokter, id_pasien,
    nomor_antrian, tanggal_antrian, waktu_daftar, status_antrian
)
VALUES ('ANT-0099', 'KLN-01', 'DOK-03', 'PSN-01', 4, CURRENT_DATE, CURRENT_TIME, 'MENUNGGU');

-- 2. Ambil nomor antrian berikutnya otomatis per dokter & tanggal
SELECT COALESCE(MAX(nomor_antrian), 0) + 1 AS next_nomor
FROM antrian
WHERE id_dokter = 'DOK-01' AND tanggal_antrian = CURRENT_DATE;

-- 3. Lihat semua antrian
SELECT * FROM antrian ORDER BY tanggal_antrian, nomor_antrian;

-- 4. Lihat daftar antrian lengkap dengan JOIN (Pasien, Dokter, Klinik)
SELECT
    a.id_antrian,
    a.nomor_antrian,
    a.tanggal_antrian,
    a.waktu_daftar,
    a.status_antrian,
    p.nama_pasien,
    d.nama_dokter,
    d.spesialisasi,
    k.nama_klinik
FROM antrian a
JOIN pasien p ON a.id_pasien = p.id_pasien
JOIN dokter d ON a.id_dokter = d.id_dokter
JOIN klinik k ON a.id_klinik = k.id_klinik
ORDER BY a.tanggal_antrian, a.nomor_antrian;

-- 5. Perbarui status antrian
UPDATE antrian SET status_antrian = 'DIPANGGIL' WHERE id_antrian = 'ANT-003';
UPDATE antrian SET status_antrian = 'SELESAI' WHERE id_antrian = 'ANT-003';
UPDATE antrian SET status_antrian = 'BATAL' WHERE id_antrian = 'ANT-003';

-- 6. Rekap jumlah antrian per status pada hari ini
SELECT
    tanggal_antrian,
    status_antrian,
    COUNT(*) AS total_antrian
FROM antrian
WHERE tanggal_antrian = CURRENT_DATE
GROUP BY tanggal_antrian, status_antrian
ORDER BY status_antrian;
