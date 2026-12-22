// Menentukan lokasi folder/paket model tempat file ini berada
package com.kelompok.antrianklinik.model;

// Class Model yang merepresentasikan satu data dokter (menerapkan enkapsulasi)
public class Dokter {
    // ID unik dokter, misalnya "DOK-01"
    private String idDokter;
    // ID klinik tempat dokter tersebut bertugas (Foreign Key ke tabel klinik)
    private String idKlinik;
    // Nama lengkap dokter
    private String namaDokter;
    // Bidang keahlian atau spesialisasi dokter (misalnya Umum, Gigi, Anak)
    private String spesialisasi;
    // Jenis kelamin dokter
    private String jenisKelamin;
    // Nomor telepon dokter yang bisa dihubungi
    private String noTelepon;

    // Konstruktor kosong: berguna kalau ingin membuat objek Dokter dulu lalu mengisi datanya lewat setter
    public Dokter() {
    }

    // Konstruktor lengkap: untuk langsung membuat objek Dokter dengan semua data terisi sekaligus
    public Dokter(String idDokter, String idKlinik, String namaDokter, String spesialisasi,
                  String jenisKelamin, String noTelepon) {
        // Mengisi variabel idDokter milik objek ini dengan nilai dari parameter
        this.idDokter = idDokter;
        // Mengisi variabel idKlinik milik objek ini
        this.idKlinik = idKlinik;
        // Mengisi variabel namaDokter milik objek ini
        this.namaDokter = namaDokter;
        // Mengisi variabel spesialisasi milik objek ini
        this.spesialisasi = spesialisasi;
        // Mengisi variabel jenisKelamin milik objek ini
        this.jenisKelamin = jenisKelamin;
        // Mengisi variabel noTelepon milik objek ini
        this.noTelepon = noTelepon;
    }

    // Getter: mengambil nilai ID dokter
    public String getIdDokter() {
        return idDokter;
    }

    // Setter: mengubah nilai ID dokter
    public void setIdDokter(String idDokter) {
        this.idDokter = idDokter;
    }

    // Getter: mengambil nilai ID klinik tempat dokter bertugas
    public String getIdKlinik() {
        return idKlinik;
    }

    // Setter: mengubah nilai ID klinik tempat dokter bertugas
    public void setIdKlinik(String idKlinik) {
        this.idKlinik = idKlinik;
    }

    // Getter: mengambil nama lengkap dokter
    public String getNamaDokter() {
        return namaDokter;
    }

    // Setter: mengubah nama lengkap dokter
    public void setNamaDokter(String namaDokter) {
        this.namaDokter = namaDokter;
    }

    // Getter: mengambil spesialisasi dokter
    public String getSpesialisasi() {
        return spesialisasi;
    }

    // Setter: mengubah spesialisasi dokter
    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    // Getter: mengambil jenis kelamin dokter
    public String getJenisKelamin() {
        return jenisKelamin;
    }

    // Setter: mengubah jenis kelamin dokter
    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    // Getter: mengambil nomor telepon dokter
    public String getNoTelepon() {
        return noTelepon;
    }

    // Setter: mengubah nomor telepon dokter
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }
}