// Menentukan lokasi folder/paket dao tempat file ini berada
package com.kelompok.antrianklinik.dao;

// Memanggil model Antrian untuk data yang disimpan sementara di memori
import com.kelompok.antrianklinik.model.Antrian;
// Memanggil tipe data LocalDate untuk filter pencarian berdasarkan tanggal
import java.time.LocalDate;
// Memanggil ArrayList untuk mengembalikan hasil pencarian dalam bentuk daftar
import java.util.ArrayList;
// Memanggil LinkedHashMap agar data tersimpan di RAM dengan urutan masuk yang rapi
import java.util.LinkedHashMap;
// Memanggil interface List sebagai tipe wadah daftar antrian
import java.util.List;
// Memanggil interface Map sebagai tempat pasangan kunci (ID) dan nilai (objek Antrian)
import java.util.Map;
// Memanggil Optional sebagai wadah hasil pencarian (aman jika data tidak ditemukan)
import java.util.Optional;

// Class DAO tiruan (tanpa database PostgreSQL), menyimpan data sementara di RAM untuk keperluan JUnit test
public class AntrianDaoMemori implements AntrianDao {
    // "Database mini" di memori: kuncinya idAntrian (String), isinya objek Antrian
    private final Map<String, Antrian> penyimpanan = new LinkedHashMap<>();

    // Implementasi method simpan: memasukkan data antrian ke dalam Map di memori
    @Override
    public void simpan(Antrian antrian) {
        // Menyimpan antrian dengan ID antrian sebagai kata kuncinya
        penyimpanan.put(antrian.getIdAntrian(), antrian);
    }

    // Implementasi method cariById: mencari satu antrian di memori berdasarkan ID
    @Override
    public Optional<Antrian> cariById(String idAntrian) {
        // Mengambil data dari Map; kalau tidak ada (null), otomatis dibungkus jadi Optional kosong
        return Optional.ofNullable(penyimpanan.get(idAntrian));
    }

    // Implementasi method cariSemua: mengambil seluruh daftar antrian yang ada di memori
    @Override
    public List<Antrian> cariSemua() {
        // Menyalin semua isi Map ke dalam ArrayList baru lalu mengembalikannya
        return new ArrayList<>(penyimpanan.values());
    }

    // Implementasi method cariByDokterDanTanggal: memfilter antrian di memori berdasarkan dokter dan tanggal
    @Override
    public List<Antrian> cariByDokterDanTanggal(String idDokter, LocalDate tanggalAntrian) {
        // Menyiapkan list kosong untuk menampung antrian yang cocok
        List<Antrian> hasil = new ArrayList<>();
        // Mengecek satu per satu semua antrian yang ada di memori
        for (Antrian a : penyimpanan.values()) {
            // Kalau ID dokter DAN tanggal antriannya sama persis dengan yang dicari
            if (a.getIdDokter().equals(idDokter) && a.getTanggalAntrian().equals(tanggalAntrian)) {
                // Masukkan antrian tersebut ke dalam daftar hasil
                hasil.add(a);
            }
        }
        // Mengembalikan daftar antrian yang sudah difilter
        return hasil;
    }

    // Implementasi method perbaruiStatus: mengubah status antrian yang tersimpan di memori
    @Override
    public void perbaruiStatus(String idAntrian, String statusBaru) {
        // Mencari objek antrian di Map berdasarkan ID-nya
        Antrian antrian = penyimpanan.get(idAntrian);
        // Kalau antriannya ditemukan (tidak null)
        if (antrian != null) {
            // Ubah status antrian tersebut ke status yang baru
            antrian.setStatusAntrian(statusBaru);
        }
    }
}