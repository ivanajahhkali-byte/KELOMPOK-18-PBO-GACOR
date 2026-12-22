// Menentukan lokasi folder/paket dao tempat file ini berada
package com.kelompok.antrianklinik.dao;

// Memanggil class Connection sebagai wadah sambungan ke database PostgreSQL
import java.sql.Connection;
// Memanggil DriverManager untuk membuka koneksi ke database berdasarkan URL, user, dan password
import java.sql.DriverManager;
// Memanggil SQLException untuk menangani error jika koneksi ke database gagal
import java.sql.SQLException;

// Class utilitas koneksi database (final artinya tidak bisa diwariskan/diubah oleh class lain)
public final class KoneksiDatabase {

    // Alamat database PostgreSQL lokal (localhost port 5432, nama database: SQL)
    private static final String URL = "jdbc:postgresql://localhost:5432/SQL";
    // Username untuk login ke PostgreSQL
    private static final String USER = "postgres";
    // Password untuk login ke PostgreSQL
    private static final String PASSWORD = "ivan281007";

    // Konstruktor private agar class ini tidak bisa dibuat objeknya dengan 'new KoneksiDatabase()'
    private KoneksiDatabase() {
    }

    // Method static untuk membuka dan mengembalikan koneksi baru ke PostgreSQL (bisa langsung dipanggil tanpa buat objek)
    public static Connection getConnection() throws SQLException {
        // Meminta DriverManager menyambungkan aplikasi ke PostgreSQL memakai URL, USER, dan PASSWORD di atas
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
