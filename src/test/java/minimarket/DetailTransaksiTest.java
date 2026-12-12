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

    // 1. Menguji pembuatan detail transaksi
    @Test
    public void testBuatDetailTransaksi()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 2);

        assertEquals(2, detail.getJumlah());
        assertEquals(produk, detail.getProduk());
    }

    // 2. Menguji produk kosong
    @Test
    public void testProdukKosong() {

        assertThrows(IllegalArgumentException.class, () -> {
            new DetailTransaksi(null, 2);
        });
    }

    // 3. Menguji jumlah pembelian nol
    @Test
    public void testJumlahNol() {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new DetailTransaksi(produk, 0);
        });
    }

    // 4. Menguji jumlah pembelian negatif
    @Test
    public void testJumlahNegatif() {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new DetailTransaksi(produk, -2);
        });
    }

    // 5. Menguji jumlah pembelian melebihi stok
    @Test
    public void testJumlahMelebihiStok() {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(StokTidakCukupException.class, () -> {
            new DetailTransaksi(produk, 11);
        });
    }

    // 6. Menguji pembelian dengan jumlah sama seperti stok
    @Test
    public void testJumlahSamaDenganStok()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 10);

        assertEquals(10, detail.getJumlah());
    }

    // 7. Menguji perhitungan subtotal
    @Test
    public void testHitungSubtotal()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 3);

        assertEquals(9000.0, detail.hitungSubtotal(), 0.001);
    }

    // 8. Menguji penambahan jumlah barang
    @Test
    public void testTambahJumlah()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 2);

        detail.tambahJumlah(3);

        assertEquals(5, detail.getJumlah());
    }

    // 9. Menguji penambahan jumlah dengan nilai nol
    @Test
    public void testTambahJumlahNol()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 2);

        assertThrows(IllegalArgumentException.class, () -> {
            detail.tambahJumlah(0);
        });

        assertEquals(2, detail.getJumlah());
    }

    // 10. Menguji penambahan jumlah negatif
    @Test
    public void testTambahJumlahNegatif()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 2);

        assertThrows(IllegalArgumentException.class, () -> {
            detail.tambahJumlah(-3);
        });

        assertEquals(2, detail.getJumlah());
    }

    // 11. Menguji penambahan jumlah melebihi stok
    @Test
    public void testTambahJumlahMelebihiStok()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(produk, 8);

        assertThrows(StokTidakCukupException.class, () -> {
            detail.tambahJumlah(5);
        });

        assertEquals(8, detail.getJumlah());
    }
}
