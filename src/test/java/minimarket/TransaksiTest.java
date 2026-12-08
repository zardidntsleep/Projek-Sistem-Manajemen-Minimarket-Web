/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket;

/**
 *
 * @author ThinkPad T14 G2
 */

import minimarket.model.Transaksi;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TransaksiTest {

    @Test
    public void testIDTransaksiKosong() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Transaksi("", "07-12-2026", null, null);
        });
    }

    @Test
    public void testTambahDetailKosong() {

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        assertThrows(IllegalArgumentException.class, () -> {
            transaksi.tambahDetail(null);
        });
    }

    @Test
    public void testProsesPembayaranTanpaBarang() {

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        boolean hasil = transaksi.prosesPembayaran(null);

        assertFalse(hasil);
        assertEquals("GAGAL", transaksi.getStatus());
    }

    @Test
    public void testHitungTotalTransaksiKosong() {

        Transaksi transaksi = new Transaksi(
                "TR001", "07-12-2026", null, null
        );

        double hasil = transaksi.hitungTotal();

        assertEquals(0.0, hasil, 0.001);
    }
}
