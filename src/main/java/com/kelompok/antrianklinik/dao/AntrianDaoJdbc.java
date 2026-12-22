// Menentukan lokasi folder/paket dao tempat file ini berada
package com.kelompok.antrianklinik.dao;

// Memanggil model Antrian untuk membungkus data dari/ke tabel antrian
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil model Pasien untuk membungkus data dari/ke tabel pasien
import com.kelompok.antrianklinik.model.Pasien;
// Memanggil class Connection untuk membuka sambungan ke database PostgreSQL
import java.sql.Connection;
// Memanggil tipe Date khusus SQL untuk menyimpan/membaca tanggal di database
import java.sql.Date;
// Memanggil DriverManager untuk membuka koneksi manual jika URL diberikan dari luar
import java.sql.DriverManager;
// Memanggil PreparedStatement untuk menjalankan query SQL dengan aman (anti SQL Injection)
import java.sql.PreparedStatement;
// Memanggil ResultSet untuk menampung baris-baris hasil query SELECT
import java.sql.ResultSet;
// Memanggil SQLException untuk menangkap error yang berasal dari database
import java.sql.SQLException;
// Memanggil tipe Time khusus SQL untuk menyimpan/membaca jam di database
import java.sql.Time;
// Memanggil LocalDate milik Java untuk pengolahan tanggal
import java.time.LocalDate;
// Memanggil ArrayList untuk membuat daftar kosong yang bisa bertambah isinya
import java.util.ArrayList;
// Memanggil interface List sebagai tipe wadah daftar antrian
import java.util.List;
// Memanggil Optional sebagai wadah hasil pencarian (aman jika data tidak ada)
import java.util.Optional;

// Class implementasi DAO asli yang terhubung langsung ke PostgreSQL menggunakan JDBC
public class AntrianDaoJdbc implements AntrianDao {
    // Menyimpan alamat database (jika pakai koneksi kustom)
    private final String url;
    // Menyimpan username database (jika pakai koneksi kustom)
    private final String user;
    // Menyimpan password database (jika pakai koneksi kustom)
    private final String password;

    // Konstruktor kosong: memakai konfigurasi default dari KoneksiDatabase
    public AntrianDaoJdbc() {
        this.url = null;
        this.user = null;
        this.password = null;
    }

    // Konstruktor kustom: berguna kalau ingin mengarahkan DAO ke database lain (misalnya database testing)
    public AntrianDaoJdbc(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    // Method pembantu (private) untuk membuka koneksi ke PostgreSQL
    private Connection getConnection() throws SQLException {
        // Kalau url kosong, pakai koneksi standar dari class KoneksiDatabase
        if (url == null) {
            return KoneksiDatabase.getConnection();
        }
        // Kalau url diisi, buka koneksi pakai alamat, user, dan password tersebut
        return DriverManager.getConnection(url, user, password);
    }

    // Implementasi method simpan: memasukkan data antrian baru ke tabel antrian di PostgreSQL
    @Override
    public void simpan(Antrian antrian) {
        // Query SQL INSERT dengan tanda tanya (?) sebagai tempat nilai yang akan diisi
        String sql = "INSERT INTO antrian (id_antrian, id_klinik, id_dokter, id_pasien, "
                   + "nomor_antrian, tanggal_antrian, waktu_daftar, status_antrian) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        // Membuka koneksi (otomatis ditutup setelah blok try selesai)
        try (Connection conn = getConnection()) {
            // Mematikan simpan otomatis agar transaksi (cek pasien + simpan antrian) berjalan sepaket
            conn.setAutoCommit(false);
            try {
                // Memastikan ID pasien sudah ada di tabel pasien supaya tidak kena error foreign key
                ensurePasienAda(conn, antrian.getIdPasien());

                // Menyiapkan query INSERT antrian
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    // Mengisi tanda tanya ke-1 sampai ke-8 dengan data dari objek antrian
                    ps.setString(1, antrian.getIdAntrian());
                    ps.setString(2, antrian.getIdKlinik());
                    ps.setString(3, antrian.getIdDokter());
                    ps.setString(4, antrian.getIdPasien());
                    ps.setInt(5, antrian.getNomorAntrian());
                    ps.setDate(6, Date.valueOf(antrian.getTanggalAntrian()));
                    ps.setTime(7, Time.valueOf(antrian.getWaktuDaftar()));
                    ps.setString(8, antrian.getStatusAntrian());
                    // Menjalankan perintah INSERT ke database
                    ps.executeUpdate();
                }

                // Menyimpan permanen semua perubahan transaksi karena tidak ada error
                conn.commit();
            } catch (SQLException e) {
                // Membatalkan semua perubahan di transaksi ini kalau terjadi error di tengah jalan
                conn.rollback();
                // Melempar ulang error agar ditangkap di blok catch luar
                throw e;
            } finally {
                // Mengembalikan mode simpan otomatis ke kondisi semula
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            // Mengubah SQLException menjadi RuntimeException dengan pesan bahasa Indonesia yang jelas
            throw new RuntimeException("Gagal menyimpan antrian ke database: " + e.getMessage(), e);
        }
    }

    // Method pembantu (private) untuk mengecek dan otomatis membuat data pasien sementara jika belum terdaftar
    private void ensurePasienAda(Connection conn, String idPasien) throws SQLException {
        // Query untuk mengecek apakah id_pasien sudah ada di tabel pasien
        String cekSql = "SELECT 1 FROM pasien WHERE id_pasien = ?";
        try (PreparedStatement cekPs = conn.prepareStatement(cekSql)) {
            cekPs.setString(1, idPasien);
            try (ResultSet rs = cekPs.executeQuery()) {
                // Kalau barisnya ditemukan, berarti pasien sudah ada — langsung keluar
                if (rs.next()) {
                    return;
                }
            }
        }

        // Kalau belum ada, masukkan data pasien placeholder agar foreign key antrian tidak gagal
        String insertSql = "INSERT INTO pasien (id_pasien, nik, nama_pasien, jenis_kelamin, tanggal_lahir, no_telepon) "
                         + "VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT (id_pasien) DO NOTHING";
        try (PreparedStatement insPs = conn.prepareStatement(insertSql)) {
            insPs.setString(1, idPasien);
            insPs.setString(2, "NIK-" + idPasien);
            insPs.setString(3, "Pasien " + idPasien);
            insPs.setString(4, "Tidak diketahui");
            insPs.setDate(5, Date.valueOf("2000-01-01"));
            insPs.setString(6, "080000000000");
            // Menjalankan INSERT pasien sementara
            insPs.executeUpdate();
        }
    }

    // Implementasi method cariById: mencari satu antrian di database berdasarkan ID-nya
    @Override
    public Optional<Antrian> cariById(String idAntrian) {
        String sql = "SELECT * FROM antrian WHERE id_antrian = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idAntrian);
            try (ResultSet rs = ps.executeQuery()) {
                // Kalau ketemu, ubah baris database menjadi objek Antrian lalu bungkus dengan Optional
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                // Kalau tidak ketemu, kembalikan wadah kosong
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari antrian: " + e.getMessage(), e);
        }
    }

    // Implementasi method cariSemua: mengambil seluruh data antrian yang diurutkan per tanggal dan nomor
    @Override
    public List<Antrian> cariSemua() {
        String sql = "SELECT * FROM antrian ORDER BY tanggal_antrian, nomor_antrian";
        List<Antrian> hasil = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            // Mengulang setiap baris hasil query dan memasukkannya ke dalam list hasil
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar antrian: " + e.getMessage(), e);
        }
    }

    // Implementasi method cariByDokterDanTanggal: memfilter antrian khusus dokter dan tanggal tertentu
    @Override
    public List<Antrian> cariByDokterDanTanggal(String idDokter, LocalDate tanggalAntrian) {
        String sql = "SELECT * FROM antrian WHERE id_dokter = ? AND tanggal_antrian = ? ORDER BY nomor_antrian";
        List<Antrian> hasil = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idDokter);
            ps.setDate(2, Date.valueOf(tanggalAntrian));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memfilter antrian dokter/tanggal: " + e.getMessage(), e);
        }
    }

    // Implementasi method perbaruiStatus: mengubah kolom status_antrian di database
    @Override
    public void perbaruiStatus(String idAntrian, String statusBaru) {
        String sql = "UPDATE antrian SET status_antrian = ? WHERE id_antrian = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setString(2, idAntrian);
            // Menjalankan perintah UPDATE ke database
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status antrian: " + e.getMessage(), e);
        }
    }

    // Method pembantu (private) untuk menerjemahkan satu baris tabel database menjadi objek Java Antrian
    private Antrian mapRow(ResultSet rs) throws SQLException {
        return new Antrian(
                rs.getString("id_antrian"),
                rs.getString("id_klinik"),
                rs.getString("id_dokter"),
                rs.getString("id_pasien"),
                rs.getInt("nomor_antrian"),
                rs.getDate("tanggal_antrian").toLocalDate(),
                rs.getTime("waktu_daftar").toLocalTime(),
                rs.getString("status_antrian")
        );
    }

    // Implementasi method cariPasienById: mengambil data lengkap seorang pasien berdasarkan ID-nya
    @Override
    public Optional<Pasien> cariPasienById(String idPasien) {
        String sql = "SELECT id_pasien, nik, nama_pasien, jenis_kelamin, tanggal_lahir, no_telepon "
                   + "FROM pasien WHERE id_pasien = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPasien);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Pasien(
                            rs.getString("id_pasien"),
                            rs.getString("nik"),
                            rs.getString("nama_pasien"),
                            rs.getString("jenis_kelamin"),
                            rs.getDate("tanggal_lahir").toLocalDate(),
                            rs.getString("no_telepon")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data pasien: " + e.getMessage(), e);
        }
    }

    // Implementasi method perbaruiPasien: mengubah data identitas pasien di tabel pasien
    @Override
    public void perbaruiPasien(Pasien pasien) {
        String sql = "UPDATE pasien SET nik = ?, nama_pasien = ?, jenis_kelamin = ?, "
                   + "tanggal_lahir = ?, no_telepon = ? WHERE id_pasien = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pasien.getNik());
            ps.setString(2, pasien.getNamaPasien());
            ps.setString(3, pasien.getJenisKelamin());
            ps.setDate(4, Date.valueOf(pasien.getTanggalLahir()));
            ps.setString(5, pasien.getNoTelepon());
            ps.setString(6, pasien.getIdPasien());
            // Jika 0 baris berubah, berarti ID pasien tersebut tidak ada di database
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Pasien tidak ditemukan: " + pasien.getIdPasien());
            }
        } catch (SQLException e) {
            // Kode error PostgreSQL 23505 berarti melanggar aturan UNIQUE (misalnya NIK kembar)
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalStateException("NIK sudah dipakai pasien lain.", e);
            }
            throw new RuntimeException("Gagal memperbarui data pasien: " + e.getMessage(), e);
        }
    }
}