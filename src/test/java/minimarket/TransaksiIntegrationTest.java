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
import minimarket.model.Transaksi;
import minimarket.model.Kasir;
import minimarket.model.StatusTransaksi;
import minimarket.pembayaran.Tunai;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TransaksiIntegrationTest {

    @Test
    public void testIntegrasiPembayaranBerhasil() throws Exception {

        // 1. Membuat produk
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        // 2. Membuat kasir
        Kasir kasir = new Kasir(
                "K001", "Budi", "budi", "123"
        );

        // 3. Membuat transaksi
        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", kasir, null
        );

        // 4. Menambahkan detail transaksi
        DetailTransaksi detail = new DetailTransaksi(
                produk, 2
        );

        transaksi.tambahDetail(detail);

        // 5. Melakukan pembayaran tunai
        Tunai tunai = new Tunai(10000);

        boolean hasil = transaksi.prosesPembayaran(tunai);

        // 6. Memeriksa hasil transaksi
        assertTrue(hasil);
        assertEquals(
                StatusTransaksi.BERHASIL,
                transaksi.getStatus()
        );

        // 7. Memeriksa stok setelah pembayaran
        assertEquals(8, produk.getStok());

        // 8. Memeriksa kembalian
        assertEquals(3400.0, tunai.getKembalian(), 0.001);
    }

    @Test
    public void testIntegrasiPembayaranGagal() throws Exception {

        // 1. Membuat produk
        Produk produk = new Produk(
                "P002", "Teh Botol", "Minuman", 3000, 10
        );

        // 2. Membuat kasir
        Kasir kasir = new Kasir(
                "K001", "Budi", "budi", "123"
        );

        // 3. Membuat transaksi
        Transaksi transaksi = new Transaksi(
                "TR002", "07-12-2026", kasir, null
        );

        // 4. Menambahkan detail transaksi
        DetailTransaksi detail = new DetailTransaksi(
                produk, 2
        );

        transaksi.tambahDetail(detail);

        // 5. Uang pembayaran kurang
        Tunai tunai = new Tunai(5000);

        boolean hasil = transaksi.prosesPembayaran(tunai);

        // 6. Memeriksa kegagalan transaksi
        assertFalse(hasil);
        assertEquals(
                StatusTransaksi.GAGAL,
                transaksi.getStatus()
        );

        // 7. Memastikan stok tidak berkurang
        assertEquals(10, produk.getStok());

        // 8. Memastikan pembayaran belum tersimpan
        assertNull(transaksi.getPembayaran());
    }
}
