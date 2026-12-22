// Menentukan lokasi folder/paket service tempat file ini berada
package com.kelompok.antrianklinik.service;

// Memanggil interface DAO sebagai jembatan untuk menyimpan/mengambil data
import com.kelompok.antrianklinik.dao.AntrianDao;
// Memanggil model Antrian untuk data transaksi antrian
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil model Pasien untuk data identitas pasien
import com.kelompok.antrianklinik.model.Pasien;
// Memanggil tipe data LocalDate untuk pengolahan tanggal
import java.time.LocalDate;
// Memanggil tipe data LocalTime untuk pengolahan jam
import java.time.LocalTime;
// Memanggil tipe data List untuk menampung daftar antrian
import java.util.List;
// Memanggil helper Objects untuk mengecek apakah suatu objek bernilai null
import java.util.Objects;

// Class Service yang menjadi "otak" aplikasi: menyimpan seluruh aturan bisnis dan validasi data
public class AntrianService {
    // Menyimpan objek DAO sebagai private final agar jalurnya tidak bisa diubah sembarangan
    private final AntrianDao dao;

    // Konstruktor untuk memasukkan objek DAO (bisa PostgreSQL atau Memori saat testing)
    public AntrianService(AntrianDao dao) {
        // Memastikan objek DAO tidak null; kalau null langsung lempar error dengan pesan jelas
        this.dao = Objects.requireNonNull(dao, "AntrianDao tidak boleh null");
    }

    // Method untuk memvalidasi semua aturan bisnis sebelum menyimpan antrian baru
    public void tambahAntrian(Antrian antrian) {
        // Memastikan objek antrian yang dikirim tidak kosong (null)
        Objects.requireNonNull(antrian, "Data antrian tidak boleh null");

        // Mengecek ID antrian tidak boleh null atau hanya spasi kosong
        if (antrian.getIdAntrian() == null || antrian.getIdAntrian().isBlank()) {
            throw new IllegalArgumentException("ID antrian wajib diisi.");
        }
        // Mengecek ID klinik tidak boleh kosong
        if (antrian.getIdKlinik() == null || antrian.getIdKlinik().isBlank()) {
            throw new IllegalArgumentException("ID klinik wajib diisi.");
        }
        // Mengecek ID dokter tidak boleh kosong
        if (antrian.getIdDokter() == null || antrian.getIdDokter().isBlank()) {
            throw new IllegalArgumentException("ID dokter wajib diisi.");
        }
        // Mengecek ID pasien tidak boleh kosong
        if (antrian.getIdPasien() == null || antrian.getIdPasien().isBlank()) {
            throw new IllegalArgumentException("ID pasien wajib diisi.");
        }
        // Memastikan nomor antrian berupa angka positif (lebih dari 0)
        if (antrian.getNomorAntrian() <= 0) {
            throw new IllegalArgumentException("Nomor antrian harus lebih dari 0.");
        }

        // Mengambil angka dari dalam ID antrian (misal "ANT-006" -> 6)
        int angkaIdAntrian = ekstrakAngkaIdAntrian(antrian.getIdAntrian());
        // Aturan bisnis: angka di dalam ID antrian wajib sama persis dengan nomor antrian
        if (angkaIdAntrian != antrian.getNomorAntrian()) {
            throw new IllegalArgumentException(
                    "Angka pada ID antrian (" + antrian.getIdAntrian()
                    + ") harus sama dengan nomor antrian (" + antrian.getNomorAntrian() + ").");
        }

        // Jika tanggal antrian kosong, otomatis pakai tanggal hari ini
        LocalDate tanggal = antrian.getTanggalAntrian() != null ? antrian.getTanggalAntrian() : LocalDate.now();
        // Melarang pembuatan antrian di tanggal yang sudah lewat (kemarin dan sebelumnya)
        if (tanggal.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal antrian tidak boleh lebih awal dari hari ini.");
        }
        // Memasang tanggal yang sudah divalidasi ke objek antrian
        antrian.setTanggalAntrian(tanggal);

        // Jika waktu daftar belum diisi, otomatis isi dengan jam sekarang
        if (antrian.getWaktuDaftar() == null) {
            antrian.setWaktuDaftar(LocalTime.now());
        }

        // Mengecek ke database/memori apakah ID antrian tersebut sudah pernah terdaftar
        if (dao.cariById(antrian.getIdAntrian()).isPresent()) {
            throw new IllegalStateException("ID antrian sudah terdaftar: " + antrian.getIdAntrian());
        }

        // Mengecek apakah nomor antrian sudah dipakai oleh antrian aktif (selain BATAL) pada dokter dan tanggal yang sama
        boolean nomorTerpakai = dao.cariByDokterDanTanggal(antrian.getIdDokter(), tanggal).stream()
                .anyMatch(a -> a.getNomorAntrian() == antrian.getNomorAntrian()
                        && !"BATAL".equals(a.getStatusAntrian()));
        // Jika nomor tersebut masih aktif terpakai, tolak pendaftaran
        if (nomorTerpakai) {
            throw new IllegalStateException("Nomor antrian sudah digunakan untuk dokter dan tanggal tersebut.");
        }

        // Menetapkan status awal setiap antrian baru wajib "MENUNGGU"
        antrian.setStatusAntrian("MENUNGGU");
        // Jika semua validasi lolos, simpan antrian lewat DAO
        dao.simpan(antrian);
    }

    // Method pembantu (private) untuk memotong dan mengambil angka dari teks ID antrian
    private int ekstrakAngkaIdAntrian(String idAntrian) {
        // Menghapus spasi di ujung dan mengubah huruf jadi kapital agar seragam
        String normalized = idAntrian.trim().toUpperCase();
        // Mengecek format wajib diawali "ANT-" lalu diikuti satu atau lebih angka
        if (!normalized.matches("ANT-\\d+")) {
            throw new IllegalArgumentException("Format ID antrian harus ANT-<angka>, contoh: ANT-006.");
        }
        // Mengambil karakter mulai indeks ke-4 (setelah teks "ANT-")
        String bagianAngka = normalized.substring(4);
        // Mengubah teks angka tersebut menjadi tipe data int
        return Integer.parseInt(bagianAngka);
    }

    // Method untuk mengambil semua daftar antrian dari DAO
    public List<Antrian> lihatSemuaAntrian() {
        return dao.cariSemua();
    }

    // Method untuk memanggil antrian
    public void panggilAntrian(String idAntrian) {
        // Mencari antrian; kalau tidak ada otomatis lempar error
        Antrian antrian = ambilAntrianWajibAda(idAntrian);
        // Aturan alur status: hanya antrian berstatus MENUNGGU yang boleh dipanggil
        if (!"MENUNGGU".equals(antrian.getStatusAntrian())) {
            throw new IllegalStateException("Hanya antrian berstatus MENUNGGU yang dapat dipanggil.");
        }
        // Mengubah status di penyimpanan menjadi DIPANGGIL
        dao.perbaruiStatus(idAntrian, "DIPANGGIL");
    }

    // Method untuk menyelesaikan antrian
    public void selesaikanAntrian(String idAntrian) {
        // Mencari antrian; kalau tidak ada otomatis lempar error
        Antrian antrian = ambilAntrianWajibAda(idAntrian);
        // Aturan alur status: hanya antrian berstatus DIPANGGIL yang boleh diselesaikan
        if (!"DIPANGGIL".equals(antrian.getStatusAntrian())) {
            throw new IllegalStateException("Hanya antrian berstatus DIPANGGIL yang dapat diselesaikan.");
        }
        // Mengubah status di penyimpanan menjadi SELESAI
        dao.perbaruiStatus(idAntrian, "SELESAI");
    }

    // Method untuk membatalkan antrian
    public void batalkanAntrian(String idAntrian) {
        // Mencari antrian; kalau tidak ada otomatis lempar error
        Antrian antrian = ambilAntrianWajibAda(idAntrian);
        // Aturan alur status: hanya antrian berstatus MENUNGGU yang boleh dibatalkan
        if (!"MENUNGGU".equals(antrian.getStatusAntrian())) {
            throw new IllegalStateException("Hanya antrian berstatus MENUNGGU yang dapat dibatalkan.");
        }
        // Mengubah status di penyimpanan menjadi BATAL
        dao.perbaruiStatus(idAntrian, "BATAL");
    }

    // Method pembantu (private) untuk mencari antrian dan langsung melempar error jika tidak ditemukan
    private Antrian ambilAntrianWajibAda(String idAntrian) {
        return dao.cariById(idAntrian)
                .orElseThrow(() -> new IllegalArgumentException("Antrian tidak ditemukan: " + idAntrian));
    }

    // ------------------------------------------------------------------
    // Data pasien (diisi manual saat antrian dipanggil)
    // ------------------------------------------------------------------

    /** Mengambil data pasien milik sebuah antrian. */
    public Pasien ambilPasienDariAntrian(String idAntrian) {
        // Pastikan antriannya ada terlebih dahulu
        Antrian antrian = ambilAntrianWajibAda(idAntrian);
        // Cari data pasien berdasarkan idPasien yang tercatat di antrian tersebut
        return dao.cariPasienById(antrian.getIdPasien())
                .orElseThrow(() -> new IllegalStateException(
                        "Data pasien " + antrian.getIdPasien() + " tidak ditemukan."));
    }

    /** Memvalidasi lalu menyimpan nama, NIK, jenis kelamin, tanggal lahir, dan no. telepon pasien. */
    public void simpanDataPasien(Pasien pasien) {
        // Pastikan objek pasien tidak null
        Objects.requireNonNull(pasien, "Data pasien tidak boleh null");

        // Pastikan nama pasien tidak kosong
        if (pasien.getNamaPasien() == null || pasien.getNamaPasien().isBlank()) {
            throw new IllegalArgumentException("Nama pasien wajib diisi.");
        }
        // Pastikan NIK hanya berisi angka sebanyak 10 sampai 20 digit
        if (pasien.getNik() == null || !pasien.getNik().matches("\\d{10,20}")) {
            throw new IllegalArgumentException("NIK harus berupa angka (10-20 digit).");
        }
        // Pastikan jenis kelamin tepat "Laki-laki" atau "Perempuan"
        if (!"Laki-laki".equals(pasien.getJenisKelamin()) && !"Perempuan".equals(pasien.getJenisKelamin())) {
            throw new IllegalArgumentException("Jenis kelamin harus Laki-laki atau Perempuan.");
        }
        // Pastikan tanggal lahir diisi dan tidak di masa depan
        if (pasien.getTanggalLahir() == null || pasien.getTanggalLahir().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal lahir tidak valid.");
        }
        // Pastikan nomor telepon hanya berisi angka sebanyak 8 sampai 20 digit
        if (pasien.getNoTelepon() == null || !pasien.getNoTelepon().matches("\\d{8,20}")) {
            throw new IllegalArgumentException("No. telepon harus berupa angka (8-20 digit).");
        }
        // Merapikan spasi di awal dan akhir nama pasien sebelum disimpan
        pasien.setNamaPasien(pasien.getNamaPasien().trim());
        // Menyimpan pembaruan data pasien ke database lewat DAO
        dao.perbaruiPasien(pasien);
    }
}