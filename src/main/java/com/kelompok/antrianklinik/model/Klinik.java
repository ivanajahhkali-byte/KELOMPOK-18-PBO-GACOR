// Menentukan lokasi folder/paket model tempat file ini berada
package com.kelompok.antrianklinik.model;

// Class Model yang merepresentasikan satu data klinik/poli (menerapkan enkapsulasi)
public class Klinik {
    // ID unik klinik, misalnya "KLN-01"
    private String idKlinik;
    // Nama klinik atau poli, misalnya "Poli Umum"
    private String namaKlinik;
    // Alamat lokasi klinik
    private String alamat;
    // Nomor telepon klinik yang bisa dihubungi
    private String noTelepon;

    // Konstruktor kosong: berguna kalau ingin membuat objek Klinik dulu lalu mengisi datanya lewat setter
    public Klinik() {
    }

    // Konstruktor lengkap: untuk langsung membuat objek Klinik dengan semua data terisi sekaligus
    public Klinik(String idKlinik, String namaKlinik, String alamat, String noTelepon) {
        // Mengisi variabel idKlinik milik objek ini dengan nilai dari parameter
        this.idKlinik = idKlinik;
        // Mengisi variabel namaKlinik milik objek ini
        this.namaKlinik = namaKlinik;
        // Mengisi variabel alamat milik objek ini
        this.alamat = alamat;
        // Mengisi variabel noTelepon milik objek ini
        this.noTelepon = noTelepon;
    }

    // Getter: mengambil nilai ID klinik
    public String getIdKlinik() {
        return idKlinik;
    }

    // Setter: mengubah nilai ID klinik
    public void setIdKlinik(String idKlinik) {
        this.idKlinik = idKlinik;
    }

    // Getter: mengambil nama klinik
    public String getNamaKlinik() {
        return namaKlinik;
    }

    // Setter: mengubah nama klinik
    public void setNamaKlinik(String namaKlinik) {
        this.namaKlinik = namaKlinik;
    }

    // Getter: mengambil alamat klinik
    public String getAlamat() {
        return alamat;
    }

    // Setter: mengubah alamat klinik
    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    // Getter: mengambil nomor telepon klinik
    public String getNoTelepon() {
        return noTelepon;
    }

    // Setter: mengubah nomor telepon klinik
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }
}