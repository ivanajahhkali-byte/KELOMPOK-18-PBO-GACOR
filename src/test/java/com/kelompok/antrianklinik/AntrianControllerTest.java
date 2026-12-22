// Menentukan lokasi folder/paket tempat file pengujian ini berada (di dalam Test Packages)
package com.kelompok.antrianklinik;

// Memanggil class Controller yang akan kita uji
import com.kelompok.antrianklinik.controller.AntrianController;
// Memanggil DAO versi memori agar pengujian tidak menyentuh database PostgreSQL asli
import com.kelompok.antrianklinik.dao.AntrianDaoMemori;
// Memanggil model Antrian untuk membuat data tiruan saat pengujian
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil model Pasien untuk memenuhi kontrak interface AntrianView
import com.kelompok.antrianklinik.model.Pasien;
// Memanggil class Service sebagai penghubung antara Controller dan DAO
import com.kelompok.antrianklinik.service.AntrianService;
// Memanggil interface View yang akan dibuat versi palsunya (Fake View)
import com.kelompok.antrianklinik.view.AntrianView;
// Memanggil anotasi @BeforeEach agar method setUp dijalankan ulang sebelum setiap test
import org.junit.jupiter.api.BeforeEach;
// Memanggil anotasi @Test untuk menandai method mana saja yang merupakan skenario uji JUnit
import org.junit.jupiter.api.Test;

// Memanggil tipe data LocalDate untuk mengisi tanggal antrian tiruan
import java.time.LocalDate;
// Memanggil tipe data LocalTime untuk mengisi jam daftar tiruan
import java.time.LocalTime;
// Memanggil ArrayList untuk membuat daftar penampung data yang ditampilkan View palsu
import java.util.ArrayList;
// Memanggil interface List untuk menampung daftar antrian
import java.util.List;

// Memanggil semua fungsi pengecekan JUnit (assertTrue, assertFalse, assertEquals, dll.)
import static org.junit.jupiter.api.Assertions.*;

// Class pengujian otomatis untuk memastikan AntrianController bekerja sesuai harapan
public class AntrianControllerTest {

    // Menyiapkan wadah untuk objek DAO memori
    private AntrianDaoMemori dao;
    // Menyiapkan wadah untuk objek Service
    private AntrianService service;
    // Menyiapkan wadah untuk objek View palsu (perekam output)
    private FakeAntrianView fakeView;
    // Menyiapkan wadah untuk objek Controller yang sedang diuji
    private AntrianController controller;

    /**
     * Fake View (View palsu) yang mengimplementasikan seluruh kontrak AntrianView
     * untuk merekam output dari Controller tanpa perlu interaksi konsol.
     */
    // Class dalam (inner class) tiruan yang meniru layar konsol tanpa perlu mengetik di keyboard
    static class FakeAntrianView implements AntrianView {
        // Menyimpan teks pesan sukses terakhir yang dikirim oleh Controller
        String pesanTerakhir = "";
        // Menyimpan teks pesan error terakhir yang dikirim oleh Controller
        String errorTerakhir = "";
        // Menyimpan daftar antrian yang terakhir kali disuruh tampil oleh Controller
        List<Antrian> daftarYangDitampilkan = new ArrayList<>();

        // Variabel input tiruan yang bisa diatur sendiri saat pengujian
        int pilihanMenu = 0;
        Antrian antrianInput = null;
        String idAntrianInput = "";
        boolean jawabanTanya = false;
        Pasien pasienInput = null;

        // Mengembalikan pilihan menu tiruan
        @Override
        public int tampilkanMenuDanPilih() {
            return pilihanMenu;
        }

        // Mengembalikan data antrian tiruan
        @Override
        public Antrian inputAntrianBaru() {
            return antrianInput;
        }

        // Mengembalikan ID antrian tiruan
        @Override
        public String inputIdAntrian() {
            return idAntrianInput;
        }

        // Merekam salinan daftar antrian yang dikirim Controller (bukan mencetaknya ke layar)
        @Override
        public void tampilkanDaftarAntrian(List<Antrian> daftar) {
            this.daftarYangDitampilkan = new ArrayList<>(daftar);
        }

        // Merekam pesan sukses yang dikirim Controller ke variabel pesanTerakhir
        @Override
        public void tampilkanPesan(String pesan) {
            this.pesanTerakhir = pesan;
        }

        // Merekam pesan error yang dikirim Controller ke variabel errorTerakhir
        @Override
        public void tampilkanError(String pesan) {
            this.errorTerakhir = pesan;
        }

        // Mengembalikan jawaban ya/tidak tiruan
        @Override
        public boolean tanya(String pertanyaan) {
            return jawabanTanya;
        }

        // Mengembalikan data pasien tiruan jika diisi; kalau kosong pakai data pasien lama
        @Override
        public Pasien inputDataPasien(Pasien pasienLama) {
            return pasienInput != null ? pasienInput : pasienLama;
        }
    }

    // Method yang otomatis dijalankan sebelum setiap @Test agar semua pengujian mulai dari kondisi bersih
    @BeforeEach
    void setUp() {
        // Membuat penyimpanan memori baru yang masih kosong
        dao = new AntrianDaoMemori();
        // Membuat Service baru yang terhubung ke penyimpanan memori
        service = new AntrianService(dao);
        // Membuat View palsu baru
        fakeView = new FakeAntrianView();
        // Merakit Controller dengan Service dan View palsu
        controller = new AntrianController(service, fakeView);
    }

    // Skenario uji 1: memastikan saat data masih kosong, daftar yang dikirim ke View juga kosong
    @Test
    void testLihatAntrian_Kosong() {
        // Meminta Controller menampilkan daftar antrian
        controller.lihatAntrian();
        // Mengecek bahwa daftar yang direkam oleh View palsu benar-benar kosong
        assertTrue(fakeView.daftarYangDitampilkan.isEmpty(),
                "Daftar antrian yang ditampilkan seharusnya masih kosong.");
    }

    // Skenario uji 2: memastikan tambah antrian berhasil disimpan dan muncul saat dilihat
    @Test
    void testTambahDanLihatAntrian() {
        // Menyiapkan satu data antrian tiruan yang valid (ID ANT-001 cocok dengan nomor 1)
        Antrian baru = new Antrian(
                "ANT-001",
                "KLN-01",
                "DOK-01",
                "PSN-01",
                1,
                LocalDate.of(2026, 12, 20),
                LocalTime.of(9, 0),
                "MENUNGGU"
        );

        // Menyuruh Controller menambahkan antrian tersebut
        controller.tambahAntrian(baru);
        // Menyuruh Controller mengambil dan mengirim daftar antrian ke View
        controller.lihatAntrian();

        // Mengecek jumlah data yang diterima View palsu harus tepat 1
        assertEquals(1, fakeView.daftarYangDitampilkan.size(),
                "Controller harus meneruskan 1 data antrian ke View.");
        // Mengecek ID antrian yang tampil benar-benar "ANT-001"
        assertEquals("ANT-001", fakeView.daftarYangDitampilkan.get(0).getIdAntrian());
        // Mengecek pesan sukses di View mengandung kata "berhasil disimpan"
        assertTrue(fakeView.pesanTerakhir.contains("berhasil disimpan"));
    }

    // Skenario uji 3: memastikan jika memanggil ID yang tidak ada, Controller mengirim pesan error ke View
    @Test
    void testPanggilAntrian_TidakDitemukan_MenampilkanError() {
        // Mencoba memanggil antrian palsu yang tidak pernah disimpan
        controller.panggilAntrian("ANT-999");

        // Mengecek bahwa variabel errorTerakhir di View palsu tidak kosong (artinya error terkirim)
        assertFalse(fakeView.errorTerakhir.isEmpty(),
                "View harus menerima pesan error jika ID antrian tidak ditemukan.");
    }

    // Skenario uji 4: memastikan pembatalan antrian berjalan lancar dan mengirim pesan konfirmasi BATAL
    @Test
    void testSelesaikanDanBatalkanAntrian() {
        // Menyiapkan satu data antrian tiruan (ID ANT-002 cocok dengan nomor 2)
        Antrian baru = new Antrian(
                "ANT-002",
                "KLN-01",
                "DOK-01",
                "PSN-02",
                2,
                LocalDate.of(2026, 12, 20),
                LocalTime.of(9, 15),
                "MENUNGGU"
        );
        // Menambahkan antrian terlebih dahulu supaya ada data yang bisa dibatalkan
        controller.tambahAntrian(baru);

        // Menyuruh Controller membatalkan antrian ANT-002
        controller.batalkanAntrian("ANT-002");
        // Mengecek pesan terakhir di View mengandung kata "BATAL"
        assertTrue(fakeView.pesanTerakhir.contains("BATAL"),
                "Pesan sukses seharusnya mengonfirmasi status diubah menjadi BATAL.");
    }
}