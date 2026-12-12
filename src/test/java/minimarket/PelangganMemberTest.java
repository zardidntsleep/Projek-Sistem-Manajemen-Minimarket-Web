/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket;

/**
 *
 * @author ThinkPad T14 G2
 */

import minimarket.model.PelangganMember;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PelangganMemberTest {

    // 1. Menguji pembuatan objek pelanggan
    @Test
    public void testBuatPelanggan() {

        PelangganMember pelanggan = new PelangganMember(
                "M001", "Budi", "081234567890", true
        );

        assertNotNull(pelanggan);
    }

    // 2. Menguji pengambilan data pelanggan
    @Test
    public void testGetDataPelanggan() {

        PelangganMember pelanggan = new PelangganMember(
                "M001", "Budi", "081234567890", true
        );

        assertEquals("M001", pelanggan.getIdPelanggan());
        assertEquals("Budi", pelanggan.getNama());
        assertEquals("081234567890", pelanggan.getNoTelepon());
    }

    // 3. Menguji status pelanggan sebagai member
    @Test
    public void testStatusMember() {

        PelangganMember pelanggan = new PelangganMember(
                "M001", "Budi", "081234567890", true
        );

        assertTrue(pelanggan.isMember());
    }

    // 4. Menguji perubahan status member
    @Test
    public void testUbahStatusMember() {

        PelangganMember pelanggan = new PelangganMember(
                "M001", "Budi", "081234567890", true
        );

        pelanggan.setMember(false);

        assertFalse(pelanggan.isMember());
    }

    // 5. Menguji diskon member 5%
    @Test
    public void testDiskonMember5Persen() {

        PelangganMember pelanggan = new PelangganMember(
                "M001", "Budi", "081234567890", true
        );

        assertEquals(
                10000.0,
                pelanggan.hitungDiskon(200000),
                0.001
        );
    }

    // 6. Menguji diskon member 25%
    @Test
    public void testDiskonMember25Persen() {

        PelangganMember pelanggan = new PelangganMember(
                "M001", "Budi", "081234567890", true
        );

        assertEquals(
                250000.0,
                pelanggan.hitungDiskon(1000000),
                0.001
        );
    }

    // 7. Menguji pelanggan non-member tidak mendapat diskon
    @Test
    public void testNonMemberTanpaDiskon() {

        PelangganMember pelanggan = new PelangganMember(
                "M002", "Andi", "081234567891", false
        );

        assertEquals(
                0.0,
                pelanggan.hitungDiskon(1000000),
                0.001
        );
    }

    // 8. Menguji member dengan subtotal di bawah batas diskon
    @Test
    public void testSubtotalDiBawahBatasDiskon() {

        PelangganMember pelanggan = new PelangganMember(
                "M001", "Budi", "081234567890", true
        );

        assertEquals(
                0.0,
                pelanggan.hitungDiskon(100000),
                0.001
        );
    }
}

