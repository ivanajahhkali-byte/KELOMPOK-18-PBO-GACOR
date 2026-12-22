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
// Memanggil interface View yang akan dibuat versi palsunya view palsu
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

    /*
- Fake View (View palsu) yang mengimplementasikan seluruh kontrak AntrianView
- untuk merekam output dari Controller tanpa perlu interaksi konsol.
     */
    static class FakeAntrianView implements AntrianView {
        String pesanTerakhir = "";
        String errorTerakhir = "";
        List<Antrian> daftarYangDitampilkan = new ArrayList<>();

        int pilihanMenu = 0;
        Antrian antrianInput = null;
        String idAntrianInput = "";
        boolean jawabanTanya = false;
        Pasien pasienInput = null;

        @Override
        public int tampilkanMenuDanPilih() {
            return pilihanMenu;
        }

        @Override
        public Antrian inputAntrianBaru() {
            return antrianInput;
        }

        @Override
        public String inputIdAntrian() {
            return idAntrianInput;
        }

        @Override
        public void tampilkanDaftarAntrian(List<Antrian> daftar) {
            this.daftarYangDitampilkan = new ArrayList<>(daftar);
        }

        @Override
        public void tampilkanPesan(String pesan) {
            this.pesanTerakhir = pesan;
        }

        @Override
        public void tampilkanError(String pesan) {
            this.errorTerakhir = pesan;
        }

        @Override
        public boolean tanya(String pertanyaan) {
            return jawabanTanya;
        }

        @Override
        public Pasien inputDataPasien(Pasien pasienLama) {
            return pasienInput != null ? pasienInput : pasienLama;
        }
    }

    @BeforeEach
    void setUp() {
        dao = new AntrianDaoMemori();
        service = new AntrianService(dao);
        fakeView = new FakeAntrianView();
        controller = new AntrianController(service, fakeView);
    }

    @Test
    void testLihatAntrian_Kosong() {
        controller.lihatAntrian();
        assertTrue(fakeView.daftarYangDitampilkan.isEmpty(),
                "Daftar antrian yang ditampilkan seharusnya masih kosong.");
    }

    @Test
    void testTambahDanLihatAntrian() {
        Antrian baru = new Antrian(
                "ANT-001",
                "KLN-01",
                "DOK-01",
                "PSN-01",
                1,
                LocalDate.now(),
                LocalTime.of(9, 0),
                "MENUNGGU"
        );

        controller.tambahAntrian(baru);
        controller.lihatAntrian();

        assertEquals(1, fakeView.daftarYangDitampilkan.size(),
                "Controller harus meneruskan 1 data antrian ke View. Error: " + fakeView.errorTerakhir);
        assertEquals("ANT-001", fakeView.daftarYangDitampilkan.get(0).getIdAntrian());
        assertTrue(fakeView.pesanTerakhir.contains("berhasil disimpan"),
                "Pesan sukses tidak sesuai. Pesan: " + fakeView.pesanTerakhir + " | Error: " + fakeView.errorTerakhir);
    }

    @Test
    void testPanggilAntrian_TidakDitemukan_MenampilkanError() {
        controller.panggilAntrian("ANT-999");

        assertFalse(fakeView.errorTerakhir.isEmpty(),
                "View harus menerima pesan error jika ID antrian tidak ditemukan.");
    }

    @Test
    void testSelesaikanDanBatalkanAntrian() {
        Antrian baru = new Antrian(
                "ANT-002",
                "KLN-01",
                "DOK-01",
                "PSN-02",
                2,
                LocalDate.now(),
                LocalTime.of(9, 15),
                "MENUNGGU"
        );
        controller.tambahAntrian(baru);

        controller.batalkanAntrian("ANT-002");
        assertTrue(fakeView.pesanTerakhir.contains("BATAL"),
                "Pesan sukses seharusnya mengonfirmasi status diubah menjadi BATAL. Pesan: "
                + fakeView.pesanTerakhir + " | Error: " + fakeView.errorTerakhir);
    }
}