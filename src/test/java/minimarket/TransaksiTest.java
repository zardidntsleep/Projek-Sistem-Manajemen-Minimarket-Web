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
import minimarket.model.PelangganMember;
import minimarket.pembayaran.Tunai;
import minimarket.exception.StokTidakCukupException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TransaksiTest {

    // 1. Menguji ID transaksi kosong
    @Test
    public void testIDTransaksiKosong() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Transaksi("", "07-12-2026", null, null);
        });
    }

    // 2. Menguji penambahan detail kosong
    @Test
    public void testTambahDetailKosong() {

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        assertThrows(IllegalArgumentException.class, () -> {
            transaksi.tambahDetail(null);
        });
    }

    // 3. Menguji transaksi tanpa barang
    @Test
    public void testProsesPembayaranTanpaBarang() {

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        boolean hasil = transaksi.prosesPembayaran(
                new Tunai(10000)
        );

        assertFalse(hasil);
        assertEquals("GAGAL", transaksi.getStatus());
    }

    // 4. Menguji perhitungan total transaksi kosong
    @Test
    public void testHitungTotalTransaksiKosong() {

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        assertEquals(0.0, transaksi.hitungTotal(), 0.001);
    }

    // 5. Menguji penambahan detail transaksi
    @Test
    public void testTambahDetailBerhasil()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail = new DetailTransaksi(
                produk, 2
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        transaksi.tambahDetail(detail);

        assertEquals(1, transaksi.getDaftarDetail().size());
        assertEquals(2, transaksi.getDaftarDetail().get(0).getJumlah());
    }

    // 6. Menguji penggabungan produk dengan kode sama
    @Test
    public void testTambahDetailProdukSama()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        DetailTransaksi detail1 = new DetailTransaksi(
                produk, 2
        );

        DetailTransaksi detail2 = new DetailTransaksi(
                produk, 3
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        transaksi.tambahDetail(detail1);
        transaksi.tambahDetail(detail2);

        assertEquals(1, transaksi.getDaftarDetail().size());
        assertEquals(5, transaksi.getDaftarDetail().get(0).getJumlah());
    }

    // 7. Menguji perhitungan subtotal
    @Test
    public void testHitungSubtotal()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        assertEquals(6000.0, transaksi.hitungSubtotal(), 0.001);
    }

    // 8. Menguji perhitungan diskon pelanggan member
    @Test
    public void testHitungDiskonMember()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Produk", "Makanan", 100000, 5
        );

        PelangganMember pelanggan = new PelangganMember(
                "M001", "Budi", "081234567890", true
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, pelanggan
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        transaksi.hitungSubtotal();

        assertEquals(10000.0, transaksi.hitungDiskon(), 0.001);
    }

    // 9. Menguji perhitungan diskon pelanggan umum
    @Test
    public void testHitungDiskonPelangganUmum()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Produk", "Makanan", 100000, 5
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        transaksi.hitungSubtotal();

        assertEquals(0.0, transaksi.hitungDiskon(), 0.001);
    }

    // 10. Menguji perhitungan pajak
    @Test
    public void testHitungPajak()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        transaksi.hitungTotal();

        assertEquals(600.0, transaksi.getPajak(), 0.001);
    }

    // 11. Menguji perhitungan total transaksi
    @Test
    public void testHitungTotal()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        assertEquals(6600.0, transaksi.hitungTotal(), 0.001);
    }

    // 12. Menguji pembayaran berhasil
    @Test
    public void testProsesPembayaranBerhasil()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        Kasir kasir = new Kasir(
                "K001", "Budi", "budi", "123"
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", kasir, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        boolean hasil = transaksi.prosesPembayaran(
                new Tunai(10000)
        );

        assertTrue(hasil);
        assertEquals("BERHASIL", transaksi.getStatus());
        assertEquals(8, produk.getStok());
    }

    // 13. Menguji pembayaran dengan uang kurang
    @Test
    public void testPembayaranUangKurang()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        boolean hasil = transaksi.prosesPembayaran(
                new Tunai(5000)
        );

        assertFalse(hasil);
        assertEquals("GAGAL", transaksi.getStatus());
        assertEquals(10, produk.getStok());
    }

    // 14. Menguji pembayaran tanpa metode pembayaran
    @Test
    public void testPembayaranTanpaMetode()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        boolean hasil = transaksi.prosesPembayaran(null);

        assertFalse(hasil);
        assertEquals("GAGAL", transaksi.getStatus());
        assertEquals(10, produk.getStok());
    }

    // 15. Menguji transaksi yang sudah berhasil dibayar
    @Test
    public void testPembayaranDuaKali()
            throws StokTidakCukupException {

        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        transaksi.tambahDetail(
                new DetailTransaksi(produk, 2)
        );

        boolean pembayaranPertama = transaksi.prosesPembayaran(
                new Tunai(10000)
        );

        boolean pembayaranKedua = transaksi.prosesPembayaran(
                new Tunai(10000)
        );

        assertTrue(pembayaranPertama);
        assertFalse(pembayaranKedua);
        assertEquals("BERHASIL", transaksi.getStatus());
        assertEquals(8, produk.getStok());
    }
}
