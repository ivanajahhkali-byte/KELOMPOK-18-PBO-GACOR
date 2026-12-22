// Menentukan lokasi folder/paket utama tempat file ini berada
package com.kelompok.antrianklinik;

// Memanggil class Controller untuk mengatur alur antara tampilan dan logika
import com.kelompok.antrianklinik.controller.AntrianController;
// Memanggil interface DAO sebagai kontrak akses data
import com.kelompok.antrianklinik.dao.AntrianDao;
// Memanggil class DAO yang benar-benar terhubung ke database PostgreSQL
import com.kelompok.antrianklinik.dao.AntrianDaoJdbc;
// Memanggil class Service yang berisi aturan bisnis dan validasi aplikasi
import com.kelompok.antrianklinik.service.AntrianService;
// Memanggil interface View sebagai kontrak tampilan
import com.kelompok.antrianklinik.view.AntrianView;
// Memanggil class View versi konsol (teks di terminal/NetBeans)
import com.kelompok.antrianklinik.view.KonsolAntrianView;

// Class utama yang menjadi pintu masuk aplikasi AntrianKlinik
public class AntrianKlinik {

    // Method main yang pertama kali dijalankan saat tombol Run ditekan
    public static void main(String[] args) {
        // Menyiapkan jalur akses ke database PostgreSQL asli
        AntrianDao dao = new AntrianDaoJdbc();
        // Menyiapkan otak/aturan bisnis aplikasi dan menghubungkannya ke database
        AntrianService service = new AntrianService(dao);
        // Menyiapkan tampilan konsol untuk berinteraksi dengan pengguna
        AntrianView view = new KonsolAntrianView();
        // Merakit semua bagian (Service dan View) ke dalam Controller
        AntrianController controller = new AntrianController(service, view);

        // Penanda apakah aplikasi masih terus berjalan (true = jalan, false = berhenti)
        boolean jalan = true;
        // Mengulang menu terus-menerus selama pengguna belum memilih keluar
        while (jalan) {
            // Menampilkan menu di layar dan mengambil angka pilihan yang diketik pengguna
            int pilihan = view.tampilkanMenuDanPilih();
            // Mengecek angka menu mana yang dipilih pengguna
            switch (pilihan) {
                // Jika pengguna memilih angka 1 (Tambah Antrian)
                case 1 -> {
                    // Mencoba menjalankan proses input dan simpan antrian
                    try {
                        // Meminta input data antrian baru dari pengguna lalu menyerahkannya ke Controller
                        controller.tambahAntrian(view.inputAntrianBaru());
                    // Jika format input dari pengguna salah (misalnya huruf padahal harus angka)
                    } catch (IllegalArgumentException e) {
                        // Menampilkan pesan error ke layar tanpa membuat program crash/berhenti
                        view.tampilkanError(e.getMessage());
                    }
                }
                // Jika pengguna memilih angka 2: tampilkan semua daftar antrian
                case 2 -> controller.lihatAntrian();
                // Jika pengguna memilih angka 3: minta ID antrian lalu panggil antrian tersebut
                case 3 -> controller.panggilAntrian(view.inputIdAntrian());
                // Jika pengguna memilih angka 4: minta ID antrian lalu ubah statusnya menjadi selesai
                case 4 -> controller.selesaikanAntrian(view.inputIdAntrian());
                // Jika pengguna memilih angka 5: minta ID antrian lalu batalkan antrian tersebut
                case 5 -> controller.batalkanAntrian(view.inputIdAntrian());
                // Jika pengguna memilih angka 0 (Keluar dari program)
                case 0 -> {
                    // Menampilkan pesan perpisahan
                    view.tampilkanPesan("Program selesai.");
                    // Mengubah penanda menjadi false agar perulangan while berhenti
                    jalan = false;
                }
                // Jika pengguna mengetik angka selain 0 sampai 5
                default -> view.tampilkanError("Pilihan menu tidak dikenal.");
            }
        }
    }
}