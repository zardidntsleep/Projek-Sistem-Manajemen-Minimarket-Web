/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket;

/**
 *
 * @author ThinkPad T14 G2
 */

import minimarket.manajemen.ManajemenProduk;
import minimarket.model.Produk;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ManajemenProdukTest {

    @Test
    public void testTambahProdukBerhasil() {
        ManajemenProduk manajemen = new ManajemenProduk();
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        manajemen.tambahProduk(produk);

        assertEquals(produk, manajemen.cariProduk("P001"));
    }

    @Test
    public void testTambahProdukNull() {
        ManajemenProduk manajemen = new ManajemenProduk();

        assertThrows(IllegalArgumentException.class, () -> {
            manajemen.tambahProduk(null);
        });
    }

    @Test
    public void testTambahProdukDenganKodeDuplikat() {
        ManajemenProduk manajemen = new ManajemenProduk();

        Produk produk1 = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        Produk produk2 = new Produk(
                "p001", "Aqua", "Minuman", 4000, 20
        );

        manajemen.tambahProduk(produk1);

        assertThrows(IllegalArgumentException.class, () -> {
            manajemen.tambahProduk(produk2);
        });
    }

    @Test
    public void testCariProdukTidakDitemukan() {
        ManajemenProduk manajemen = new ManajemenProduk();

        assertNull(manajemen.cariProduk("P999"));
        assertNull(manajemen.cariProduk(""));
        assertNull(manajemen.cariProduk(null));
    }

    @Test
    public void testUbahHargaProdukBerhasil() {
        ManajemenProduk manajemen = new ManajemenProduk();

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        manajemen.tambahProduk(produk);
        manajemen.ubahHarga("P001", 5000);

        assertEquals(5000.0, produk.getHarga(), 0.001);
    }

    @Test
    public void testUbahHargaProdukTidakDitemukan() {
        ManajemenProduk manajemen = new ManajemenProduk();

        assertThrows(IllegalArgumentException.class, () -> {
            manajemen.ubahHarga("P999", 5000);
        });
    }

    @Test
    public void testHapusProdukBerhasil() {
        ManajemenProduk manajemen = new ManajemenProduk();

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        manajemen.tambahProduk(produk);
        manajemen.hapusProduk("P001");

        assertNull(manajemen.cariProduk("P001"));
        assertTrue(manajemen.getDaftarProduk().isEmpty());
    }

    @Test
    public void testHapusProdukTidakDitemukan() {
        ManajemenProduk manajemen = new ManajemenProduk();

        assertThrows(IllegalArgumentException.class, () -> {
            manajemen.hapusProduk("P999");
        });
    }

    @Test
    public void testDaftarProdukTidakDapatDiubah() {
        ManajemenProduk manajemen = new ManajemenProduk();

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        manajemen.tambahProduk(produk);

        assertThrows(UnsupportedOperationException.class, () -> {
            manajemen.getDaftarProduk().add(
                    new Produk("P002", "Aqua", "Minuman", 4000, 20)
            );
        });
    }
}
