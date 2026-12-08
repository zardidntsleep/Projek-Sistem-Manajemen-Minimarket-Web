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
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ProdukTest {

    @Test
    public void testTambahStok() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        produk.tambahStok(5);

        assertEquals(15, produk.getStok());
    }

    @Test
    public void testKurangiStok() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        produk.kurangiStok(3);

        assertEquals(7, produk.getStok());
    }

    @Test
    public void testKurangiStokNol() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            produk.kurangiStok(0);
        });
    }

    @Test
    public void testKurangiStokNegatif() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            produk.kurangiStok(-1);
        });
    }

    @Test
    public void testKurangiStokMelebihiPersediaan() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            produk.kurangiStok(11);
        });

        assertEquals(10, produk.getStok());
    }

    @Test
    public void testTambahStokNol() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            produk.tambahStok(0);
        });
    }

    @Test
    public void testSetStokNegatif() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            produk.setStok(-1);
        });

        assertEquals(10, produk.getStok());
    }
}

