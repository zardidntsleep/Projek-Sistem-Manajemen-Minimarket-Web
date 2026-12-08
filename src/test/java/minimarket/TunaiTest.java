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

    @Test
    public void testPembayaranTunaiBerhasil() throws PembayaranException {
        Tunai tunai = new Tunai(50000);

        boolean hasil = tunai.bayar(30000);

        assertTrue(hasil);
        assertEquals(20000.0, tunai.getKembalian(), 0.001);
    }

    @Test
    public void testPembayaranUangKurang() {
        Tunai tunai = new Tunai(20000);

        assertThrows(PembayaranException.class, () -> {
            tunai.bayar(30000);
        });

        assertEquals(0.0, tunai.getKembalian(), 0.001);
    }

    @Test
    public void testPembayaranTotalNol() {
        Tunai tunai = new Tunai(50000);

        assertThrows(PembayaranException.class, () -> {
            tunai.bayar(0);
        });
    }

    @Test
    public void testUangDibayarNegatif() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Tunai(-10000);
        });
    }
}

