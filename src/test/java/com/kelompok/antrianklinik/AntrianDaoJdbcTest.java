// Menentukan paket tempat file pengujian ini berada
package com.kelompok.antrianklinik;

// Memanggil DAO versi JDBC yang terhubung ke database PostgreSQL asli
import com.kelompok.antrianklinik.dao.AntrianDaoJdbc;
// Memanggil class untuk membuat koneksi ke database
import com.kelompok.antrianklinik.dao.KoneksiDatabase;
// Memanggil model Antrian untuk membuat data uji
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil anotasi @BeforeEach agar method dijalankan sebelum setiap test
import org.junit.jupiter.api.BeforeEach;
// Memanggil anotasi @Test untuk menandai method pengujian
import org.junit.jupiter.api.Test;

// Memanggil tipe Connection untuk menampung koneksi database
import java.sql.Connection;
// Memanggil tipe Statement untuk menjalankan perintah SQL
import java.sql.Statement;
// Memanggil tipe LocalDate untuk tanggal antrian
import java.time.LocalDate;
// Memanggil tipe LocalTime untuk jam daftar
import java.time.LocalTime;
// Memanggil interface List untuk menampung daftar antrian
import java.util.List;
// Memanggil Optional untuk hasil pencarian yang bisa ada atau kosong
import java.util.Optional;

// Memanggil semua fungsi pengecekan JUnit (assertEquals, assertTrue, dll.)
import static org.junit.jupiter.api.Assertions.*;

// Class untuk menguji apakah AntrianDaoJdbc bekerja dengan benar
public class AntrianDaoJdbcTest {

    // Method di bawah ini dijalankan ulang sebelum setiap test
    @BeforeEach
    // Menyiapkan data uji; throws Exception agar error database diteruskan ke JUnit
    void siapkanDataUji() throws Exception {
        // Membuka koneksi yang otomatis ditutup setelah blok try selesai
        try (Connection conn = KoneksiDatabase.getConnection();
             // Membuat Statement untuk mengirim perintah SQL
             Statement stmt = conn.createStatement()) {

            // Pastikan data induk KLN-01, DOK-01, PSN-01 tersedia agar tidak kena Foreign Key error
            stmt.executeUpdate(
                // Perintah menambahkan data ke tabel klinik
                "INSERT INTO klinik (id_klinik, nama_klinik, alamat, no_telepon) " +
                // Nilai data klinik uji
                "VALUES ('KLN-01', 'Klinik Sehat', 'Jl. Contoh No. 1', '081234567890') " +
                // Jika ID klinik sudah ada, lewati tanpa error
                "ON CONFLICT (id_klinik) DO NOTHING"
            );
            // Menjalankan perintah SQL untuk data dokter
            stmt.executeUpdate(
                // Perintah menambahkan data ke tabel dokter
                "INSERT INTO dokter (id_dokter, id_klinik, nama_dokter, spesialisasi, jenis_kelamin, no_telepon) " +
                // Nilai data dokter uji yang bertugas di KLN-01
                "VALUES ('DOK-01', 'KLN-01', 'Dr. Andi', 'Umum', 'Laki-laki', '081234567891') " +
                // Jika ID dokter sudah ada, lewati
                "ON CONFLICT (id_dokter) DO NOTHING"
            );
            // Menjalankan perintah SQL untuk data pasien
            stmt.executeUpdate(
                // Perintah menambahkan data ke tabel pasien
                "INSERT INTO pasien (id_pasien, nik, nama_pasien, jenis_kelamin, tanggal_lahir, no_telepon) " +
                // Nilai data pasien uji
                "VALUES ('PSN-01', '1234567890123456', 'Pasien Uji', 'Laki-laki', '2000-01-01', '081234567892') " +
                // Jika ID pasien sudah ada, lewati
                "ON CONFLICT (id_pasien) DO NOTHING"
            );

            // Hapus data uji ANT-999 lama supaya test aman dijalankan berulang kali
            stmt.executeUpdate("DELETE FROM antrian WHERE id_antrian = 'ANT-999'");
        }
    }

    // Skenario uji 1: memastikan koneksi ke database berhasil
    @Test
    // Method pengujian koneksi
    void testKoneksiDatabaseBerhasil() throws Exception {
        // Membuka koneksi yang otomatis ditutup setelah selesai
        try (Connection conn = KoneksiDatabase.getConnection()) {
            // Mengecek objek koneksi tidak kosong
            assertNotNull(conn, "Objek Connection tidak boleh null.");
            // Mengecek koneksi masih dalam keadaan terbuka
            assertFalse(conn.isClosed(), "Koneksi ke PostgreSQL harus dalam keadaan terbuka.");
        }
    }

    // Skenario uji 2: memastikan pengambilan semua data antrian berjalan
    @Test
    // Method pengujian cariSemua
    void testCariSemua() {
        // Membuat objek DAO JDBC
        AntrianDaoJdbc dao = new AntrianDaoJdbc();
        // Mengambil seluruh data antrian dari database
        List<Antrian> daftar = dao.cariSemua();

        // Mengecek list hasil tidak null (boleh kosong)
        assertNotNull(daftar, "List hasil cariSemua() tidak boleh null.");
    }

    // Skenario uji 3: menguji simpan, cari, dan ubah status antrian
    @Test
    // Method pengujian alur data antrian
    void testSimpanCariDanPerbaruiStatus() {
        // Membuat objek DAO JDBC
        AntrianDaoJdbc dao = new AntrianDaoJdbc();
        // ID khusus untuk data uji
        String idUji = "ANT-999";
        // Tanggal antrian uji
        LocalDate tanggalUji = LocalDate.of(2026, 12, 31);
        // Jam daftar uji, yaitu pukul 09.00
        LocalTime waktuUji = LocalTime.of(9, 0);

        // Membuat objek antrian baru
        Antrian antrianBaru = new Antrian(
                // ID antrian
                idUji,
                // ID klinik
                "KLN-01",
                // ID dokter
                "DOK-01",
                // ID pasien
                "PSN-01",
                // Nomor antrian
                999,
                // Tanggal antrian
                tanggalUji,
                // Waktu daftar
                waktuUji,
                // Status awal
                "MENUNGGU"
        );

        // Menyimpan antrian ke database
        dao.simpan(antrianBaru);

        // Mencari kembali antrian berdasarkan ID
        Optional<Antrian> hasil = dao.cariById(idUji);
        // Mengecek data yang disimpan berhasil ditemukan
        assertTrue(hasil.isPresent(), "Data antrian yang baru disimpan harus ditemukan di PostgreSQL.");
        // Mengecek status awalnya MENUNGGU
        assertEquals("MENUNGGU", hasil.get().getStatusAntrian());

        // Ubah status menjadi DIPANGGIL
        dao.perbaruiStatus(idUji, "DIPANGGIL");
        // Mengambil ulang data setelah diperbarui
        Optional<Antrian> setelahUpdate = dao.cariById(idUji);
        // Mengecek data masih ada
        assertTrue(setelahUpdate.isPresent());
        // Mengecek status sudah berubah menjadi DIPANGGIL
        assertEquals("DIPANGGIL", setelahUpdate.get().getStatusAntrian());
    }
}
