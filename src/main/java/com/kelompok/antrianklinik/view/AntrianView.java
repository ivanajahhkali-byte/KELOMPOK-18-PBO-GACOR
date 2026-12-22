// Menentukan lokasi folder/paket view tempat file ini berada
package com.kelompok.antrianklinik.view;

// Memanggil model Antrian untuk tipe data input dan daftar yang ditampilkan
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil model Pasien untuk fitur input/perbarui data pasien saat dipanggil
import com.kelompok.antrianklinik.model.Pasien;
// Memanggil interface List untuk menampung daftar antrian yang akan ditampilkan ke layar
import java.util.List;

// Interface View: kontrak/aturan method tampilan apa saja yang wajib dimiliki oleh KonsolAntrianView (maupun FakeAntrianView saat testing)
public interface AntrianView {
    // Aturan untuk menampilkan menu utama dan mengambil angka pilihan pengguna
    int tampilkanMenuDanPilih();
    // Aturan untuk meminta pengguna mengisi data antrian baru lalu mengembalikannya sebagai objek Antrian
    Antrian inputAntrianBaru();
    // Aturan untuk meminta pengguna mengetik ID antrian (misalnya "ANT-001")
    String inputIdAntrian();
    // Aturan untuk menampilkan seluruh daftar antrian ke layar
    void tampilkanDaftarAntrian(List<Antrian> daftar);
    // Aturan untuk menampilkan pesan informasi/sukses ke pengguna
    void tampilkanPesan(String pesan);
    // Aturan untuk menampilkan pesan kesalahan/error ke pengguna
    void tampilkanError(String pesan);
    // Aturan untuk mengajukan pertanyaan ya/tidak ke pengguna (true = ya, false = tidak)
    boolean tanya(String pertanyaan);
    // Aturan untuk meminta pengguna mengisi atau memperbarui data pasien (menampilkan data lama sebagai acuan)
    Pasien inputDataPasien(Pasien pasienLama);
}