// Menentukan lokasi folder/paket model tempat file ini berada
package com.kelompok.antrianklinik.model;

// Memanggil tipe data LocalDate untuk menyimpan tanggal lahir pasien
import java.time.LocalDate;

// Class Model yang merepresentasikan satu data pasien (menerapkan enkapsulasi)
public class Pasien {
    // ID unik pasien, misalnya "PSN-01"
    private String idPasien;
    // Nomor Induk Kependudukan pasien (bersifat unik di database)
    private String nik;
    // Nama lengkap pasien
    private String namaPasien;
    // Jenis kelamin pasien
    private String jenisKelamin;
    // Tanggal lahir pasien
    private LocalDate tanggalLahir;
    // Nomor telepon pasien yang bisa dihubungi
    private String noTelepon;

    // Konstruktor kosong: berguna kalau ingin membuat objek Pasien dulu lalu mengisi datanya lewat setter
    public Pasien() {
    }

    // Konstruktor lengkap: untuk langsung membuat objek Pasien dengan semua data terisi sekaligus
    public Pasien(String idPasien, String nik, String namaPasien, String jenisKelamin,
                  LocalDate tanggalLahir, String noTelepon) {
        // Mengisi variabel idPasien milik objek ini dengan nilai dari parameter
        this.idPasien = idPasien;
        // Mengisi variabel nik milik objek ini
        this.nik = nik;
        // Mengisi variabel namaPasien milik objek ini
        this.namaPasien = namaPasien;
        // Mengisi variabel jenisKelamin milik objek ini
        this.jenisKelamin = jenisKelamin;
        // Mengisi variabel tanggalLahir milik objek ini
        this.tanggalLahir = tanggalLahir;
        // Mengisi variabel noTelepon milik objek ini
        this.noTelepon = noTelepon;
    }

    // Getter: mengambil nilai ID pasien
    public String getIdPasien() {
        return idPasien;
    }

    // Setter: mengubah nilai ID pasien
    public void setIdPasien(String idPasien) {
        this.idPasien = idPasien;
    }

    // Getter: mengambil nilai NIK pasien
    public String getNik() {
        return nik;
    }

    // Setter: mengubah nilai NIK pasien
    public void setNik(String nik) {
        this.nik = nik;
    }

    // Getter: mengambil nama lengkap pasien
    public String getNamaPasien() {
        return namaPasien;
    }

    // Setter: mengubah nama lengkap pasien
    public void setNamaPasien(String namaPasien) {
        this.namaPasien = namaPasien;
    }

    // Getter: mengambil jenis kelamin pasien
    public String getJenisKelamin() {
        return jenisKelamin;
    }

    // Setter: mengubah jenis kelamin pasien
    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    // Getter: mengambil tanggal lahir pasien
    public LocalDate getTanggalLahir() {
        return tanggalLahir;
    }

    // Setter: mengubah tanggal lahir pasien
    public void setTanggalLahir(LocalDate tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    // Getter: mengambil nomor telepon pasien
    public String getNoTelepon() {
        return noTelepon;
    }

    // Setter: mengubah nomor telepon pasien
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }
}