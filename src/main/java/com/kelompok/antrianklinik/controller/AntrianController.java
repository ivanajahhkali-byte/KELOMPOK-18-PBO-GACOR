// Menentukan lokasi folder/paket controller tempat file ini berada
package com.kelompok.antrianklinik.controller;

// Memanggil model Antrian untuk mengolah data antrian
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil model Pasien untuk mengolah data pasien
import com.kelompok.antrianklinik.model.Pasien;
// Memanggil class Service yang berisi aturan bisnis dan validasi aplikasi
import com.kelompok.antrianklinik.service.AntrianService;
// Memanggil interface View untuk berkomunikasi dengan tampilan (konsol / view palsu)
import com.kelompok.antrianklinik.view.AntrianView;
// Memanggil tipe data List untuk menampung daftar antrian
import java.util.List;

// Class Controller yang menjadi jembatan penghubung antara View (layar) dan Service (logika)
public class AntrianController {
    // Menyimpan objek Service sebagai private final agar tidak bisa diubah sembarangan dari luar
    private final AntrianService service;
    // Menyimpan objek View sebagai private final agar tidak bisa diubah sembarangan dari luar
    private final AntrianView view;

    // Konstruktor untuk memasukkan Service dan View dari luar saat Controller dibuat
    public AntrianController(AntrianService service, AntrianView view) {
        // Menghubungkan parameter service ke variabel milik class ini
        this.service = service;
        // Menghubungkan parameter view ke variabel milik class ini
        this.view = view;
    }

    // Method untuk menangani proses tambah antrian baru
    public void tambahAntrian(Antrian antrian) {
        // Mencoba menjalankan proses simpan antrian
        try {
            // Menyerahkan data antrian ke Service untuk divalidasi lalu disimpan ke database
            service.tambahAntrian(antrian);
            // Menampilkan pesan sukses lengkap dengan ID, nomor, dan status awal antrian
            view.tampilkanPesan(
                    "Antrian " + antrian.getIdAntrian()
                    + " (No. " + antrian.getNomorAntrian() + ") berhasil disimpan. Status awal: "
                    + antrian.getStatusAntrian() + "."
            );
        // Jika terjadi error dari Service/database (misalnya duplikat atau nomor tidak valid)
        } catch (RuntimeException e) {
            // Menampilkan pesan error ke layar tanpa membuat program crash
            view.tampilkanError(e.getMessage());
        }
    }

    // Method untuk menampilkan seluruh daftar antrian
    public void lihatAntrian() {
        // Meminta daftar semua antrian dari Service
        List<Antrian> daftar = service.lihatSemuaAntrian();
        // Mengirim daftar antrian tersebut ke View untuk ditampilkan ke pengguna
        view.tampilkanDaftarAntrian(daftar);
    }

    // Method untuk memanggil antrian berdasarkan ID antrian
    public void panggilAntrian(String idAntrian) {
        // Mencoba mengubah status antrian menjadi DIPANGGIL
        try {
            // Menyuruh Service mengubah status antrian tersebut menjadi DIPANGGIL
            service.panggilAntrian(idAntrian);
            // Menampilkan pesan sukses bahwa status antrian sudah berubah
            view.tampilkanPesan("Status antrian " + idAntrian + " diubah menjadi DIPANGGIL.");
        // Jika terjadi error (misalnya ID tidak ditemukan atau status tidak bisa dipanggil)
        } catch (RuntimeException e) {
            // Menampilkan pesan error ke layar
            view.tampilkanError(e.getMessage());
            // Menghentikan proses di sini supaya tidak lanjut ke pengisian data pasien
            return;
        }
        // Jika berhasil dipanggil, lanjut ke proses pengisian/pembaruan data pasien
        isiDataPasienSaatDipanggil(idAntrian);
    }

    // Method pembantu (private) untuk mengambil data pasien dari antrian yang sedang dipanggil
    private void isiDataPasienSaatDipanggil(String idAntrian) {
        // Mencoba mengambil data pasien terkait antrian tersebut
        try {
            // Meminta objek Pasien dari Service berdasarkan ID antrian
            Pasien pasien = service.ambilPasienDariAntrian(idAntrian);
            // Melanjutkan ke proses input/simpan data pasien
            isiDataPasien(pasien);
        // Jika terjadi error saat mengambil data pasien
        } catch (RuntimeException e) {
            // Menampilkan pesan error ke layar
            view.tampilkanError(e.getMessage());
        }
    }

    // Method pembantu (private) untuk meminta input ulang jika penyimpanan data pasien gagal
    private void isiDataPasien(Pasien pasienLama) {
        // Mengulang terus sampai data berhasil disimpan atau pengguna memilih berhenti
        while (true) {
            // Meminta pengguna mengisi/memperbarui data pasien lewat View
            Pasien baru = view.inputDataPasien(pasienLama);
            // Mencoba menyimpan data pasien yang baru diisi
            try {
                // Menyuruh Service memvalidasi dan menyimpan data pasien ke database
                service.simpanDataPasien(baru);
                // Menampilkan pesan sukses jika data pasien berhasil disimpan
                view.tampilkanPesan("Data pasien " + baru.getIdPasien() + " berhasil disimpan.");
                // Keluar dari perulangan dan method karena proses sudah selesai
                return;
            // Jika terjadi error (misalnya NIK duplikat atau format salah)
            } catch (RuntimeException e) {
                // Menampilkan pesan error ke layar
                view.tampilkanError(e.getMessage());
                // Menanyakan ke pengguna apakah ingin mencoba mengisi ulang; jika tidak, keluar
                if (!view.tanya("Coba isi ulang?")) {
                    return;
                }
            }
        }
    }

    // Method untuk menyelesaikan antrian berdasarkan ID antrian
    public void selesaikanAntrian(String idAntrian) {
        // Mencoba mengubah status antrian menjadi SELESAI
        try {
            // Menyuruh Service mengubah status antrian tersebut menjadi SELESAI
            service.selesaikanAntrian(idAntrian);
            // Menampilkan pesan sukses ke layar
            view.tampilkanPesan("Status antrian " + idAntrian + " diubah menjadi SELESAI.");
        // Jika terjadi error saat menyelesaikan antrian
        } catch (RuntimeException e) {
            // Menampilkan pesan error ke layar
            view.tampilkanError(e.getMessage());
        }
    }

    // Method untuk membatalkan antrian berdasarkan ID antrian
    public void batalkanAntrian(String idAntrian) {
        // Mencoba mengubah status antrian menjadi BATAL
        try {
            // Menyuruh Service mengubah status antrian tersebut menjadi BATAL
            service.batalkanAntrian(idAntrian);
            // Menampilkan pesan sukses ke layar
            view.tampilkanPesan("Status antrian " + idAntrian + " diubah menjadi BATAL.");
        // Jika terjadi error saat membatalkan antrian
        } catch (RuntimeException e) {
            // Menampilkan pesan error ke layar
            view.tampilkanError(e.getMessage());
        }
    }
}