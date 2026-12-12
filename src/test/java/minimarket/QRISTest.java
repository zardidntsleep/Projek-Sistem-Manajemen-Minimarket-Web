/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket;

/**
 *
 * @author ThinkPad T14 G2
 */

import minimarket.pembayaran.QRIS;
import minimarket.exception.PembayaranException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class QRISTest {

    @Test
    public void testBayarBerhasil() throws PembayaranException {
        QRIS qris = new QRIS("QR123");

        boolean hasil = qris.bayar(50000);

        assertTrue(hasil);
    }

    @Test
    public void testNomorReferensiNull() {
        QRIS qris = new QRIS(null);

        assertThrows(PembayaranException.class, () -> {
            qris.bayar(50000);
        });
    }

    @Test
    public void testNomorReferensiKosong() {
        QRIS qris = new QRIS("");

        assertThrows(PembayaranException.class, () -> {
            qris.bayar(50000);
        });
    }

    @Test
    public void testNomorReferensiHanyaSpasi() {
        QRIS qris = new QRIS("   ");

        assertThrows(PembayaranException.class, () -> {
            qris.bayar(50000);
        });
    }

    @Test
    public void testTotalNol() {
        QRIS qris = new QRIS("QR123");

        assertThrows(PembayaranException.class, () -> {
            qris.bayar(0);
        });
    }

    @Test
    public void testTotalNegatif() {
        QRIS qris = new QRIS("QR123");

        assertThrows(PembayaranException.class, () -> {
            qris.bayar(-50000);
        });
    }

    @Test
    public void testTotalNaN() {
        QRIS qris = new QRIS("QR123");

        assertThrows(PembayaranException.class, () -> {
            qris.bayar(Double.NaN);
        });
    }

    @Test
    public void testGetMetodePembayaran() {
        QRIS qris = new QRIS("QR123");

        assertEquals("QRIS", qris.getMetodePembayaran());
    }
}
