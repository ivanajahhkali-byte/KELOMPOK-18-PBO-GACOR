// Menentukan lokasi folder/paket view tempat file ini berada
package com.kelompok.antrianklinik.view;

// Memanggil model Antrian untuk membungkus data antrian baru dan daftar yang ditampilkan
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil model Pasien untuk membungkus data pasien yang dilengkapi saat dipanggil
import com.kelompok.antrianklinik.model.Pasien;
// Memanggil tipe data LocalDate untuk membaca dan menyimpan tanggal
import java.time.LocalDate;
// Memanggil tipe data LocalTime untuk mencatat jam pendaftaran
import java.time.LocalTime;
// Memanggil DateTimeParseException untuk menangkap error jika format tanggal salah
import java.time.format.DateTimeParseException;
// Memanggil interface List untuk menampung daftar antrian yang akan dicetak
import java.util.List;
// Memanggil Scanner untuk membaca teks yang diketik pengguna lewat keyboard di konsol
import java.util.Scanner;

// Class View versi konsol (teks) yang mengimplementasikan kontrak dari interface AntrianView
public class KonsolAntrianView implements AntrianView {
    // Membuat objek Scanner yang terhubung ke input keyboard (System.in)
    private final Scanner scanner = new Scanner(System.in);

    // Implementasi method untuk menampilkan menu utama dan mengambil angka pilihan pengguna
    @Override
    public int tampilkanMenuDanPilih() {
        // Mencetak baris kosong agar tampilan rapi
        System.out.println();
        // Mencetak judul menu
        System.out.println("=== MENU ANTRIAN KLINIK ===");
        // Mencetak pilihan menu 1 sampai 0
        System.out.println("1. Tambah Antrian");
        System.out.println("2. Lihat Semua Antrian");
        System.out.println("3. Panggil Antrian");
        System.out.println("4. Selesaikan Antrian");
        System.out.println("5. Batalkan Antrian");
        System.out.println("0. Keluar");
        // Mencetak ajakan input tanpa pindah baris
        System.out.print("Pilih menu: ");
        // Memaksa teks "Pilih menu: " langsung tampil di layar konsol sebelum menunggu input
        System.out.flush();
        // Membaca satu baris ketikan pengguna dan membuang spasi di awal/akhir
        String input = scanner.nextLine().trim();
        // Mencoba mengubah teks menjadi angka bulat (int)
        try {
            return Integer.parseInt(input);
        // Kalau pengguna mengetik huruf/simbol yang bukan angka
        } catch (NumberFormatException e) {
            // Kembalikan -1 agar nanti masuk ke pilihan default ("Pilihan menu tidak dikenal.")
            return -1;
        }
    }

    // Implementasi method untuk meminta pengguna mengisi data antrian baru
    @Override
    public Antrian inputAntrianBaru() {
        // Meminta input ID antrian
        System.out.print("ID Antrian (ANT-000): ");
        // Memastikan prompt langsung muncul di layar
        System.out.flush();
        // Membaca input, membuang spasi berlebih, lalu mengubahnya jadi huruf besar semua
        String idAntrian = scanner.nextLine().trim().toUpperCase();

        // Meminta input ID klinik
        System.out.print("ID Klinik (KLN-00): ");
        System.out.flush();
        String idKlinik = scanner.nextLine().trim().toUpperCase();

        // Meminta input ID dokter
        System.out.print("ID Dokter (DOK-00): ");
        System.out.flush();
        String idDokter = scanner.nextLine().trim().toUpperCase();

        // Meminta input ID pasien
        System.out.print("ID Pasien (PSN-00): ");
        System.out.flush();
        String idPasien = scanner.nextLine().trim().toUpperCase();

        // Meminta input nomor urut antrian
        System.out.print("Nomor Antrian (angka > 0): ");
        System.out.flush();
        // Menyiapkan variabel untuk menampung angka nomor antrian
        int nomorAntrian;
        try {
            // Mengubah ketikan pengguna menjadi angka bulat
            nomorAntrian = Integer.parseInt(scanner.nextLine().trim());
        // Kalau bukan angka, lempar error dengan pesan yang jelas
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nomor antrian harus berupa angka.");
        }

        // Meminta input tanggal antrian
        System.out.print("Tanggal Antrian (YYYY-MM-DD): ");
        System.out.flush();
        String inputTanggal = scanner.nextLine().trim();
        // Menyiapkan variabel untuk menampung objek tanggal
        LocalDate tanggal;
        // Kalau pengguna langsung tekan Enter (kosong), otomatis pakai tanggal hari ini
        if (inputTanggal.isEmpty()) {
            tanggal = LocalDate.now();
        } else {
            try {
                // Mengubah teks YYYY-MM-DD menjadi objek LocalDate
                tanggal = LocalDate.parse(inputTanggal);
            // Kalau format tanggalnya salah, lempar error dengan pesan yang jelas
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Format tanggal harus YYYY-MM-DD.");
            }
        }

        // Membuat dan mengembalikan objek Antrian baru dengan waktu sekarang dan status awal MENUNGGU
        return new Antrian(
                idAntrian,
                idKlinik,
                idDokter,
                idPasien,
                nomorAntrian,
                tanggal,
                LocalTime.now(),
                "MENUNGGU"
        );
    }

    // Implementasi method untuk meminta pengguna mengetik ID antrian (misalnya saat panggil/selesai/batal)
    @Override
    public String inputIdAntrian() {
        System.out.print("ID Antrian: ");
        System.out.flush();
        // Membaca ID, menghapus spasi di ujung, lalu mengubah ke huruf besar
        return scanner.nextLine().trim().toUpperCase();
    }

    // Implementasi method untuk mencetak seluruh daftar antrian ke layar konsol
    @Override
    public void tampilkanDaftarAntrian(List<Antrian> daftar) {
        System.out.println("=== DAFTAR ANTRIAN KLINIK ===");
        // Kalau daftarnya null atau belum ada isinya, tampilkan pesan kosong lalu keluar
        if (daftar == null || daftar.isEmpty()) {
            System.out.println("Belum ada data antrian.");
            return;
        }
        // Mengulang setiap objek Antrian di dalam daftar dan mencetaknya dengan format rapi satu baris per data
        for (Antrian a : daftar) {
            System.out.printf("ID: %s | No: %d | Klinik: %s | Dokter: %s | Pasien: %s | Tanggal: %s | Status: %s%n",
                    a.getIdAntrian(),
                    a.getNomorAntrian(),
                    a.getIdKlinik(),
                    a.getIdDokter(),
                    a.getIdPasien(),
                    a.getTanggalAntrian(),
                    a.getStatusAntrian());
        }
    }

    // Implementasi method untuk menampilkan pesan informasi/sukses biasa
    @Override
    public void tampilkanPesan(String pesan) {
        System.out.println(pesan);
    }

    // Implementasi method untuk menampilkan pesan error dengan awalan "Error: "
    @Override
    public void tampilkanError(String pesan) {
        System.out.println("Error: " + pesan);
    }

    // Implementasi method untuk menanyakan konfirmasi ya/tidak kepada pengguna
    @Override
    public boolean tanya(String pertanyaan) {
        System.out.print(pertanyaan + " (y/n): ");
        System.out.flush();
        // Membaca jawaban, membuang spasi, dan mengubah jadi huruf kecil
        String jawab = scanner.nextLine().trim().toLowerCase();
        // Mengembalikan true hanya jika pengguna mengetik "y" atau "ya"
        return jawab.equals("y") || jawab.equals("ya");
    }

    // Implementasi method untuk meminta pengguna melengkapi data pasien saat antrian dipanggil
    @Override
    public Pasien inputDataPasien(Pasien pasienLama) {
        System.out.println("--- Lengkapi Data Pasien " + pasienLama.getIdPasien() + " ---");

        // Mengulang input nama sampai tidak kosong
        String nama = "";
        while (nama.isBlank()) {
            System.out.print("Nama Pasien: ");
            System.out.flush();
            nama = scanner.nextLine().trim();
        }

        // Mengulang input NIK sampai hanya berisi angka 10–20 digit
        String nik = "";
        while (!nik.matches("\\d{10,20}")) {
            System.out.print("NIK (angka, 10-20 digit): ");
            System.out.flush();
            nik = scanner.nextLine().trim();
        }

        // Mengulang input jenis kelamin sampai pengguna memilih L atau P
        String jk = "";
        while (jk.isEmpty()) {
            System.out.print("Jenis Kelamin (L/P): ");
            System.out.flush();
            String in = scanner.nextLine().trim().toUpperCase();
            if (in.equals("L")) {
                jk = "Laki-laki";
            } else if (in.equals("P")) {
                jk = "Perempuan";
            }
        }

        // Mengulang input tanggal lahir sampai format YYYY-MM-DD benar
        LocalDate tanggalLahir = null;
        while (tanggalLahir == null) {
            System.out.print("Tanggal Lahir (YYYY-MM-DD): ");
            System.out.flush();
            try {
                tanggalLahir = LocalDate.parse(scanner.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Format tanggal harus YYYY-MM-DD.");
            }
        }

        // Mengulang input nomor telepon sampai hanya berisi angka 8–20 digit
        String telepon = "";
        while (!telepon.matches("\\d{8,20}")) {
            System.out.print("No. Telepon (angka): ");
            System.out.flush();
            telepon = scanner.nextLine().trim();
        }

        // Membuat dan mengembalikan objek Pasien baru dengan ID pasien yang sama seperti sebelumnya
        return new Pasien(pasienLama.getIdPasien(), nik, nama, jk, tanggalLahir, telepon);
    }
}