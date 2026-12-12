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
import minimarket.repository.PenyimpananTransaksi;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PenyimpananTransaksiTest {

    private Transaksi buatTransaksi(String id) throws Exception {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        Kasir kasir = new Kasir(
                "K001", "Budi", "budi", "123"
        );

        Transaksi transaksi = new Transaksi(
                id, "2026-12-11", kasir, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        transaksi.prosesPembayaran(new Tunai(10000));

        return transaksi;
    }

    @Test
    public void testSimpanTransaksiBerhasil() throws Exception {
        PenyimpananTransaksi penyimpanan =
                new PenyimpananTransaksi();

        Transaksi transaksi = buatTransaksi("TR001");

        penyimpanan.simpanTransaksi(transaksi);

        assertEquals(1, penyimpanan.getJumlahTransaksi());
        assertTrue(
                penyimpanan.getDaftarTransaksi().contains(transaksi)
        );
    }

    @Test
    public void testSimpanTransaksiNull() {
        PenyimpananTransaksi penyimpanan =
                new PenyimpananTransaksi();

        assertThrows(IllegalArgumentException.class, () -> {
            penyimpanan.simpanTransaksi(null);
        });
    }

    @Test
    public void testSimpanTransaksiGagal() throws Exception {
        PenyimpananTransaksi penyimpanan =
                new PenyimpananTransaksi();

        Produk produk = new Produk(
                "P002", "Aqua", "Minuman", 3000, 10
        );

        Kasir kasir = new Kasir(
                "K001", "Budi", "budi", "123"
        );

        Transaksi transaksi = new Transaksi(
                "TR002", "2026-12-11", kasir, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        // Pembayaran kurang sehingga transaksi gagal.
        transaksi.prosesPembayaran(new Tunai(1000));

        assertEquals(
                StatusTransaksi.GAGAL,
                transaksi.getStatus()
        );

        assertThrows(IllegalArgumentException.class, () -> {
            penyimpanan.simpanTransaksi(transaksi);
        });
    }

    @Test
    public void testSimpanIDTransaksiDuplikat() throws Exception {
        PenyimpananTransaksi penyimpanan =
                new PenyimpananTransaksi();

        Transaksi transaksi1 = buatTransaksi("TR003");
        Transaksi transaksi2 = buatTransaksi("TR003");

        penyimpanan.simpanTransaksi(transaksi1);

        assertThrows(IllegalArgumentException.class, () -> {
            penyimpanan.simpanTransaksi(transaksi2);
        });

        assertEquals(1, penyimpanan.getJumlahTransaksi());
    }

    @Test
    public void testGetJumlahTransaksi() throws Exception {
        PenyimpananTransaksi penyimpanan =
                new PenyimpananTransaksi();

        penyimpanan.simpanTransaksi(
                buatTransaksi("TR004")
        );

        penyimpanan.simpanTransaksi(
                buatTransaksi("TR005")
        );

        assertEquals(2, penyimpanan.getJumlahTransaksi());
    }

    @Test
    public void testDaftarTransaksiTidakDapatDiubah()
            throws Exception {

        PenyimpananTransaksi penyimpanan =
                new PenyimpananTransaksi();

        penyimpanan.simpanTransaksi(
                buatTransaksi("TR006")
        );

        assertThrows(UnsupportedOperationException.class, () -> {
            penyimpanan.getDaftarTransaksi().clear();
        });
    }
}
