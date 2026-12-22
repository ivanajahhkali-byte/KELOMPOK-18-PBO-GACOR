-- ============================================================================
-- SKEMA DATABASE FINAL PROYEK AKHIR PBO: ANTRIAN KLINIK (MINGGU 14 - 16)
-- DBMS: PostgreSQL
-- ============================================================================

DROP TABLE IF EXISTS antrian CASCADE;
DROP TABLE IF EXISTS pasien CASCADE;
DROP TABLE IF EXISTS dokter CASCADE;
DROP TABLE IF EXISTS klinik CASCADE;

CREATE TABLE klinik (
    id_klinik VARCHAR(20) PRIMARY KEY,
    nama_klinik VARCHAR(120) NOT NULL,
    alamat TEXT NOT NULL,
    no_telepon VARCHAR(20) NOT NULL
);

CREATE TABLE dokter (
    id_dokter VARCHAR(20) PRIMARY KEY,
    id_klinik VARCHAR(20) NOT NULL REFERENCES klinik(id_klinik) ON DELETE RESTRICT,
    nama_dokter VARCHAR(120) NOT NULL,
    spesialisasi VARCHAR(80) NOT NULL,
    jenis_kelamin VARCHAR(15) NOT NULL,
    no_telepon VARCHAR(20) NOT NULL
);

CREATE TABLE pasien (
    id_pasien VARCHAR(20) PRIMARY KEY,
    nik VARCHAR(20) NOT NULL UNIQUE,
    nama_pasien VARCHAR(120) NOT NULL,
    jenis_kelamin VARCHAR(15) NOT NULL,
    tanggal_lahir DATE NOT NULL,
    no_telepon VARCHAR(20) NOT NULL
);

CREATE TABLE antrian (
    id_antrian VARCHAR(20) PRIMARY KEY,
    id_klinik VARCHAR(20) NOT NULL REFERENCES klinik(id_klinik) ON DELETE RESTRICT,
    id_dokter VARCHAR(20) NOT NULL REFERENCES dokter(id_dokter) ON DELETE RESTRICT,
    id_pasien VARCHAR(20) NOT NULL REFERENCES pasien(id_pasien) ON DELETE RESTRICT,
    nomor_antrian INT NOT NULL CHECK (nomor_antrian > 0),
    tanggal_antrian DATE NOT NULL,
    waktu_daftar TIME NOT NULL,
    status_antrian VARCHAR(20) NOT NULL CHECK (status_antrian IN ('MENUNGGU', 'DIPANGGIL', 'SELESAI', 'BATAL')),
    CONSTRAINT uq_antrian_dokter_tanggal_nomor UNIQUE (id_dokter, tanggal_antrian, nomor_antrian)
);

CREATE INDEX idx_antrian_dokter_tanggal ON antrian(id_dokter, tanggal_antrian);



SELECT * FROM antrian;
SELECT * FROM dokter;
SELECT * FROM pasien;
SELECT * FROM klinik;
