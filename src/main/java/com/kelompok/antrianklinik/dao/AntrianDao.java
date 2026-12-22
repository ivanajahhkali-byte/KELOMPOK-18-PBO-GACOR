// Menentukan lokasi folder/paket dao tempat file ini berada
package com.kelompok.antrianklinik.dao;

// Memanggil model Antrian untuk tipe data yang disimpan atau diambil
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil model Pasien untuk fitur cari dan perbarui data pasien
import com.kelompok.antrianklinik.model.Pasien;
// Memanggil tipe data LocalDate untuk filter pencarian berdasarkan tanggal
import java.time.LocalDate;
// Memanggil tipe data List untuk menampung banyak data antrian
import java.util.List;
// Memanggil Optional sebagai wadah hasil pencarian (supaya aman kalau data tidak ditemukan / null)
import java.util.Optional;

// Interface DAO: kontrak/aturan method apa saja yang wajib dimiliki oleh penyimpan data (PostgreSQL atau Memori)
public interface AntrianDao {
    // Aturan untuk menyimpan satu data antrian baru
    void simpan(Antrian antrian);
    // Aturan untuk mencari satu antrian berdasarkan ID-nya (hasilnya bisa ada atau kosong)
    Optional<Antrian> cariById(String idAntrian);
    // Aturan untuk mengambil seluruh daftar antrian yang tersimpan
    List<Antrian> cariSemua();
    // Aturan untuk mencari daftar antrian berdasarkan ID dokter dan tanggal tertentu
    List<Antrian> cariByDokterDanTanggal(String idDokter, LocalDate tanggalAntrian);
    // Aturan untuk mengubah status antrian (misalnya MENUNGGU -> DIPANGGIL / SELESAI / BATAL)
    void perbaruiStatus(String idAntrian, String statusBaru);

    // Method bawaan (default) untuk mencari data pasien berdasarkan ID; kalau tidak di-override, otomatis mengembalikan kosong
    default Optional<Pasien> cariPasienById(String idPasien) {
        // Mengembalikan wadah kosong sebagai nilai bawaan
        return Optional.empty();
    }

    // Method bawaan (default) untuk memperbarui data pasien; kalau DAO tidak mendukung fitur ini, akan melempar pesan error
    default void perbaruiPasien(Pasien pasien) {
        // Memberi tahu bahwa penyimpanan ini (misalnya AntrianDaoMemori) belum mendukung update data pasien
        throw new UnsupportedOperationException("Penyimpanan ini tidak mendukung pembaruan data pasien.");
    }
}