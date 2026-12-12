/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket;

/**
 *
 * @author ThinkPad T14 G2
 */
import minimarket.pembayaran.Tunai;
import minimarket.exception.PembayaranException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TunaiTest {

    // 1. Menguji pembayaran berhasil dan mendapat kembalian
    @Test
    public void testPembayaranBerhasil()
            throws PembayaranException {

        Tunai tunai = new Tunai(50000);

        boolean hasil = tunai.bayar(30000);

        assertTrue(hasil);
        assertEquals(20000.0, tunai.getKembalian(), 0.001);
    }

    // 2. Menguji pembayaran dengan uang kurang
    @Test
    public void testUangPembayaranKurang() {

        Tunai tunai = new Tunai(20000);

        assertThrows(PembayaranException.class, () -> {
            tunai.bayar(30000);
        });
    }

    // 3. Menguji pembayaran dengan uang pas
    @Test
    public void testPembayaranUangPas()
            throws PembayaranException {

        Tunai tunai = new Tunai(30000);

        boolean hasil = tunai.bayar(30000);

        assertTrue(hasil);
        assertEquals(0.0, tunai.getKembalian(), 0.001);
    }

    // 4. Menguji total pembayaran nol
    @Test
    public void testTotalPembayaranNol() {

        Tunai tunai = new Tunai(50000);

        assertThrows(PembayaranException.class, () -> {
            tunai.bayar(0);
        });
    }

    // 5. Menguji total pembayaran negatif
    @Test
    public void testTotalPembayaranNegatif() {

        Tunai tunai = new Tunai(50000);

        assertThrows(PembayaranException.class, () -> {
            tunai.bayar(-10000);
        });
    }

    // 6. Menguji uang pembayaran negatif
    @Test
    public void testUangPembayaranNegatif() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Tunai(-5000);
        });
    }

    // 7. Menguji uang pembayaran NaN
    @Test
    public void testUangPembayaranNaN() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Tunai(Double.NaN);
        });
    }

    // 8. Menguji nama metode pembayaran
    @Test
    public void testMetodePembayaran() {

        Tunai tunai = new Tunai(50000);

        assertEquals("Tunai", tunai.getMetodePembayaran());
    }
}
