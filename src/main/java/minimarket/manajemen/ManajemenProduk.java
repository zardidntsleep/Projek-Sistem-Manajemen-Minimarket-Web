/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket.manajemen;

/**
 *
 * @author ThinkPad T14 G2
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import minimarket.model.Produk;

public class ManajemenProduk {

    private final ArrayList<Produk> daftarProduk;

    public ManajemenProduk() {
        daftarProduk = new ArrayList<>();
    }

    public void tambahProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException(
                    "Produk tidak boleh null.");
        }

        if (cariProduk(produk.getKodeProduk()) != null) {
            throw new IllegalArgumentException(
                    "Kode produk sudah digunakan: "
                    + produk.getKodeProduk());
        }

        daftarProduk.add(produk);
        System.out.println("Produk berhasil ditambahkan.");
    }

    public Produk cariProduk(String kode) {
        if (kode == null || kode.isBlank()) {
            return null;
        }

        for (Produk produk : daftarProduk) {
            if (produk.getKodeProduk()
                    .equalsIgnoreCase(kode.trim())) {
                return produk;
            }
        }

        return null;
    }

    public void ubahHarga(String kode, double hargaBaru) {
        Produk produk = cariProduk(kode);

        if (produk == null) {
            throw new IllegalArgumentException(
                    "Produk tidak ditemukan: " + kode);
        }

        produk.setHarga(hargaBaru);
        System.out.println("Harga produk berhasil diperbarui.");
    }

    public void hapusProduk(String kode) {
        Produk produk = cariProduk(kode);

        if (produk == null) {
            throw new IllegalArgumentException(
                    "Produk tidak ditemukan: " + kode);
        }

        daftarProduk.remove(produk);
        System.out.println("Produk berhasil dihapus.");
    }

    public void tampilkanSemuaProduk() {
        System.out.println("\nDAFTAR PRODUK");

        if (daftarProduk.isEmpty()) {
            System.out.println("Belum ada produk.");
            return;
        }

        for (Produk produk : daftarProduk) {
            produk.tampilkanInfo();
        }
    }

    public List<Produk> getDaftarProduk() {
        return Collections.unmodifiableList(daftarProduk);
    }
}
