package com.kelompok.antrianklinik;

import com.kelompok.antrianklinik.dao.AntrianDaoJdbc;
import com.kelompok.antrianklinik.dao.KoneksiDatabase;
import com.kelompok.antrianklinik.model.Antrian;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class AntrianDaoJdbcTest {

    @BeforeEach
    void siapkanDataUji() throws Exception {
        try (Connection conn = KoneksiDatabase.getConnection();
             Statement stmt = conn.createStatement()) {

            // Pastikan data induk KLN-01, DOK-01, PSN-01 tersedia agar tidak kena Foreign Key error
            stmt.executeUpdate(
                "INSERT INTO klinik (id_klinik, nama_klinik, alamat, no_telepon) " +
                "VALUES ('KLN-01', 'Klinik Sehat', 'Jl. Contoh No. 1', '081234567890') " +
                "ON CONFLICT (id_klinik) DO NOTHING"
            );
            stmt.executeUpdate(
                "INSERT INTO dokter (id_dokter, id_klinik, nama_dokter, spesialisasi, jenis_kelamin, no_telepon) " +
                "VALUES ('DOK-01', 'KLN-01', 'Dr. Andi', 'Umum', 'Laki-laki', '081234567891') " +
                "ON CONFLICT (id_dokter) DO NOTHING"
            );
            stmt.executeUpdate(
                "INSERT INTO pasien (id_pasien, nik, nama_pasien, jenis_kelamin, tanggal_lahir, no_telepon) " +
                "VALUES ('PSN-01', '1234567890123456', 'Pasien Uji', 'Laki-laki', '2000-01-01', '081234567892') " +
                "ON CONFLICT (id_pasien) DO NOTHING"
            );

            // Hapus data uji ANT-999 lama supaya test aman dijalankan berulang kali
            stmt.executeUpdate("DELETE FROM antrian WHERE id_antrian = 'ANT-999'");
        }
    }

    @Test
    void testKoneksiDatabaseBerhasil() throws Exception {
        try (Connection conn = KoneksiDatabase.getConnection()) {
            assertNotNull(conn, "Objek Connection tidak boleh null.");
            assertFalse(conn.isClosed(), "Koneksi ke PostgreSQL harus dalam keadaan terbuka.");
        }
    }

    @Test
    void testCariSemua() {
        AntrianDaoJdbc dao = new AntrianDaoJdbc();
        List<Antrian> daftar = dao.cariSemua();

        assertNotNull(daftar, "List hasil cariSemua() tidak boleh null.");
    }

    @Test
    void testSimpanCariDanPerbaruiStatus() {
        AntrianDaoJdbc dao = new AntrianDaoJdbc();
        String idUji = "ANT-999";
        LocalDate tanggalUji = LocalDate.of(2026, 12, 31);
        LocalTime waktuUji = LocalTime.of(9, 0);

        Antrian antrianBaru = new Antrian(
                idUji,
                "KLN-01",
                "DOK-01",
                "PSN-01",
                999,
                tanggalUji,
                waktuUji,
                "MENUNGGU"
        );

        dao.simpan(antrianBaru);

        Optional<Antrian> hasil = dao.cariById(idUji);
        assertTrue(hasil.isPresent(), "Data antrian yang baru disimpan harus ditemukan di PostgreSQL.");
        assertEquals("MENUNGGU", hasil.get().getStatusAntrian());

        // Ubah status menjadi DIPANGGIL
        dao.perbaruiStatus(idUji, "DIPANGGIL");
        Optional<Antrian> setelahUpdate = dao.cariById(idUji);
        assertTrue(setelahUpdate.isPresent());
        assertEquals("DIPANGGIL", setelahUpdate.get().getStatusAntrian());
    }
}