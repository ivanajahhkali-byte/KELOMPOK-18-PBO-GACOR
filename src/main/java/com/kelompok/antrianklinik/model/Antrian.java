// Menentukan lokasi folder/paket model tempat file ini berada
package com.kelompok.antrianklinik.model;

// Memanggil tipe data LocalDate untuk menyimpan tanggal antrian
import java.time.LocalDate;
// Memanggil tipe data LocalTime untuk menyimpan jam pendaftaran
import java.time.LocalTime;

// Class Model yang merepresentasikan satu data antrian (menerapkan enkapsulasi)
public class Antrian {
    // ID unik antrian, misalnya "ANT-001"
    private String idAntrian;
    // ID klinik tempat pasien mengantri (Foreign Key ke tabel klinik)
    private String idKlinik;
    // ID dokter yang akan melayani (Foreign Key ke tabel dokter)
    private String idDokter;
    // ID pasien yang mendapatkan antrian (Foreign Key ke tabel pasien)
    private String idPasien;
    // Nomor urut antrian berupa angka (misalnya 1, 2, 3)
    private int nomorAntrian;
    // Tanggal pelaksanaan antrian
    private LocalDate tanggalAntrian;
    // Waktu/jam saat pasien didaftarkan ke antrian
    private LocalTime waktuDaftar;
    // Status antrian saat ini (MENUNGGU, DIPANGGIL, SELESAI, atau BATAL)
    private String statusAntrian;

    // Konstruktor kosong: berguna kalau ingin membuat objek Antrian dulu lalu mengisi datanya lewat setter
    public Antrian() {
    }

    // Konstruktor lengkap: untuk langsung membuat objek Antrian dengan semua data terisi sekaligus
    public Antrian(String idAntrian, String idKlinik, String idDokter, String idPasien,
                   int nomorAntrian, LocalDate tanggalAntrian, LocalTime waktuDaftar,
                   String statusAntrian) {
        // Mengisi variabel idAntrian milik objek ini dengan nilai dari parameter
        this.idAntrian = idAntrian;
        // Mengisi variabel idKlinik milik objek ini
        this.idKlinik = idKlinik;
        // Mengisi variabel idDokter milik objek ini
        this.idDokter = idDokter;
        // Mengisi variabel idPasien milik objek ini
        this.idPasien = idPasien;
        // Mengisi variabel nomorAntrian milik objek ini
        this.nomorAntrian = nomorAntrian;
        // Mengisi variabel tanggalAntrian milik objek ini
        this.tanggalAntrian = tanggalAntrian;
        // Mengisi variabel waktuDaftar milik objek ini
        this.waktuDaftar = waktuDaftar;
        // Mengisi variabel statusAntrian milik objek ini
        this.statusAntrian = statusAntrian;
    }

    // Getter: mengambil nilai ID antrian
    public String getIdAntrian() {
        return idAntrian;
    }

    // Setter: mengubah nilai ID antrian
    public void setIdAntrian(String idAntrian) {
        this.idAntrian = idAntrian;
    }

    // Getter: mengambil nilai ID klinik
    public String getIdKlinik() {
        return idKlinik;
    }

    // Setter: mengubah nilai ID klinik
    public void setIdKlinik(String idKlinik) {
        this.idKlinik = idKlinik;
    }

    // Getter: mengambil nilai ID dokter
    public String getIdDokter() {
        return idDokter;
    }

    // Setter: mengubah nilai ID dokter
    public void setIdDokter(String idDokter) {
        this.idDokter = idDokter;
    }

    // Getter: mengambil nilai ID pasien
    public String getIdPasien() {
        return idPasien;
    }

    // Setter: mengubah nilai ID pasien
    public void setIdPasien(String idPasien) {
        this.idPasien = idPasien;
    }

    // Getter: mengambil nomor urut antrian
    public int getNomorAntrian() {
        return nomorAntrian;
    }

    // Setter: mengubah nomor urut antrian
    public void setNomorAntrian(int nomorAntrian) {
        this.nomorAntrian = nomorAntrian;
    }

    // Getter: mengambil tanggal antrian
    public LocalDate getTanggalAntrian() {
        return tanggalAntrian;
    }

    // Setter: mengubah tanggal antrian
    public void setTanggalAntrian(LocalDate tanggalAntrian) {
        this.tanggalAntrian = tanggalAntrian;
    }

    // Getter: mengambil waktu/jam pendaftaran
    public LocalTime getWaktuDaftar() {
        return waktuDaftar;
    }

    // Setter: mengubah waktu/jam pendaftaran
    public void setWaktuDaftar(LocalTime waktuDaftar) {
        this.waktuDaftar = waktuDaftar;
    }

    // Getter: mengambil status antrian saat ini
    public String getStatusAntrian() {
        return statusAntrian;
    }

    // Setter: mengubah status antrian
    public void setStatusAntrian(String statusAntrian) {
        this.statusAntrian = statusAntrian;
    }
}