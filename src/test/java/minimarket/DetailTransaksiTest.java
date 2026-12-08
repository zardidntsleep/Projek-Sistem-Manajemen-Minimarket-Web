/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket;

/**
 *
 * @author ThinkPad T14 G2
 */
import minimarket.model.Produk;
import minimarket.model.DetailTransaksi;
import minimarket.exception.StokTidakCukupException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DetailTransaksiTest {

    @Test
    public void testBuatDetailTransaksi() throws StokTidakCukupException {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 2);

        assertEquals(2, detail.getJumlah());
        assertEquals(produk, detail.getProduk());
    }

    @Test
    public void testProdukKosong() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DetailTransaksi(null, 2);
        });
    }

    @Test
    public void testJumlahNol() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new DetailTransaksi(produk, 0);
        });
    }

    @Test
    public void testJumlahMelebihiStok() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(StokTidakCukupException.class, () -> {
            new DetailTransaksi(produk, 11);
        });
    }

    @Test
    public void testHitungSubtotal() throws StokTidakCukupException {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 3);

        assertEquals(9000.0, detail.hitungSubtotal(), 0.001);
    }

    @Test
    public void testTambahJumlah() throws StokTidakCukupException {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 2);

        detail.tambahJumlah(3);

        assertEquals(5, detail.getJumlah());
    }
}
