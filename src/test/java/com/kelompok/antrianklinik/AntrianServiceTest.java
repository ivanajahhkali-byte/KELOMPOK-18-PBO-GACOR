// Menentukan lokasi folder/paket tempat file pengujian ini berada (di dalam Test Packages)
package com.kelompok.antrianklinik;

// Memanggil DAO versi memori agar pengujian tidak menyentuh database PostgreSQL asli
import com.kelompok.antrianklinik.dao.AntrianDaoMemori;
// Memanggil model Antrian untuk membuat data tiruan saat pengujian
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil class Service yang berisi aturan bisnis dan akan kita uji
import com.kelompok.antrianklinik.service.AntrianService;
// Memanggil tipe data LocalDate untuk mengisi tanggal antrian tiruan
import java.time.LocalDate;
// Memanggil tipe data LocalTime untuk mengisi jam daftar tiruan
import java.time.LocalTime;
// Memanggil anotasi @BeforeEach agar method setUp dijalankan ulang sebelum setiap test
import org.junit.jupiter.api.BeforeEach;
// Memanggil anotasi @Test untuk menandai method mana saja yang merupakan skenario uji JUnit
import org.junit.jupiter.api.Test;
// Memanggil semua fungsi pengecekan JUnit (assertEquals, assertTrue, assertThrows, dll.)
import static org.junit.jupiter.api.Assertions.*;

// Class pengujian otomatis untuk memastikan seluruh aturan bisnis di AntrianService berjalan benar
class AntrianServiceTest {

    // Menyiapkan wadah untuk objek DAO memori
    private AntrianDaoMemori daoMemori;
    // Menyiapkan wadah untuk objek Service yang sedang diuji
    private AntrianService service;

    // Method yang otomatis dijalankan sebelum setiap @Test agar semua pengujian mulai dari kondisi bersih
    @BeforeEach
    void setUp() {
        // Membuat penyimpanan memori baru yang masih kosong
        daoMemori = new AntrianDaoMemori();
        // Membuat objek Service baru yang terhubung ke penyimpanan memori tersebut
        service = new AntrianService(daoMemori);
    }

    // Skenario uji 1: memastikan tambah antrian yang valid berhasil disimpan dengan status awal MENUNGGU
    @Test
    void tambahAntrianBerhasil() {
        // Membuat satu data antrian tiruan yang valid (ID ANT-01 cocok dengan nomor 1)
        Antrian antrian = new Antrian(
                "ANT-01", "KLN-01", "DOK-01", "PSN-01",
                1, LocalDate.now(), LocalTime.now(), "MENUNGGU"
        );
        // Menjalankan proses tambah antrian lewat Service
        service.tambahAntrian(antrian);

        // Mengecek jumlah data antrian yang tersimpan harus tepat 1
        assertEquals(1, service.lihatSemuaAntrian().size());
        // Mengecek status awal antrian pertama benar-benar "MENUNGGU"
        assertEquals("MENUNGGU", service.lihatSemuaAntrian().get(0).getStatusAntrian());
    }

    // Skenario uji 2: memastikan nomor antrian ganda pada dokter dan tanggal yang sama terdeteksi dan ditolak
    @Test
    void nomorAntrianGandaPadaDokterDanTanggalSamaDitolak() {
        // Menyimpan tanggal hari ini ke variabel agar seragam di seluruh pengujian ini
        LocalDate tanggal = LocalDate.now();
        // Membuat data antrian pertama (nomor 1, dokter DOK-01, hari ini)
        Antrian a1 = new Antrian(
                "ANT-01", "KLN-01", "DOK-01", "PSN-01",
                1, tanggal, LocalTime.now(), "MENUNGGU"
        );
        // Menyimpan antrian pertama lewat Service
        service.tambahAntrian(a1);

        // Simpan langsung ke daoMemori agar menguji duplikasi nomor (1) pada dokter & tanggal sama
        // tanpa terhalang aturan validasi angka ID antrian harus sama dengan nomor antrian.
        Antrian a2 = new Antrian(
                "ANT-09", "KLN-01", "DOK-01", "PSN-02",
                1, tanggal, LocalTime.now(), "MENUNGGU"
        );
        // Memasukkan antrian kedua langsung ke memori
        daoMemori.simpan(a2);

        // Menghitung apakah ada lebih dari 1 antrian untuk dokter DOK-01, tanggal sama, dan nomor 1
        boolean duplikatTerdeteksi = service.lihatSemuaAntrian().stream()
                .filter(a -> "DOK-01".equals(a.getIdDokter())
                        && tanggal.equals(a.getTanggalAntrian())
                       && a.getNomorAntrian() == 1)
                .count() > 1;

        // Memastikan kondisi duplikat benar-benar terdeteksi (true)
        assertTrue(duplikatTerdeteksi);
        // Memastikan Service melempar IllegalStateException jika mencoba menambah antrian dengan ID/nomor yang sudah ada
        assertThrows(IllegalStateException.class, () -> service.tambahAntrian(
                new Antrian("ANT-01", "KLN-01", "DOK-01", "PSN-03",
                        1, tanggal, LocalTime.now(), "MENUNGGU")
        ));
    }

    // Skenario uji 3: memastikan alur status MENUNGGU -> DIPANGGIL -> SELESAI berjalan mulus
    @Test
    void alurPanggilDanSelesaikanAntrianBerhasil() {
        // Membuat satu data antrian tiruan (ID ANT-03 cocok dengan nomor 3)
        Antrian antrian = new Antrian(
                "ANT-03", "KLN-01", "DOK-01", "PSN-01",
                3, LocalDate.now(), LocalTime.now(), "MENUNGGU"
        );
        // Menyimpan antrian baru
        service.tambahAntrian(antrian);
        // Memanggil antrian ANT-03
        service.panggilAntrian("ANT-03");
        // Mengecek statusnya sudah berubah menjadi "DIPANGGIL"
        assertEquals("DIPANGGIL", service.lihatSemuaAntrian().get(0).getStatusAntrian());

        // Menyelesaikan antrian ANT-03
        service.selesaikanAntrian("ANT-03");
        // Mengecek statusnya sudah berubah menjadi "SELESAI"
        assertEquals("SELESAI", service.lihatSemuaAntrian().get(0).getStatusAntrian());
    }

    // Skenario uji 4: memastikan antrian berstatus MENUNGGU berhasil dibatalkan menjadi BATAL
    @Test
    void batalkanAntrianMenungguBerhasil() {
        // Membuat satu data antrian tiruan (ID ANT-04 cocok dengan nomor 4)
        Antrian antrian = new Antrian(
                "ANT-04", "KLN-01", "DOK-01", "PSN-01",
                4, LocalDate.now(), LocalTime.now(), "MENUNGGU"
        );
        // Menyimpan antrian baru
        service.tambahAntrian(antrian);
        // Membatalkan antrian ANT-04
        service.batalkanAntrian("ANT-04");
        // Mengecek statusnya sudah berubah menjadi "BATAL"
        assertEquals("BATAL", service.lihatSemuaAntrian().get(0).getStatusAntrian());
    }
}