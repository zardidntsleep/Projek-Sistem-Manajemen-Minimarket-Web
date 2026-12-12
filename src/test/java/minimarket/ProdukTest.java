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

    // 1. Menguji penambahan stok
    @Test
    public void testTambahStok() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        produk.tambahStok(5);

        assertEquals(15, produk.getStok());
    }

    // 2. Menguji penambahan stok dengan jumlah nol
    @Test
    public void testTambahStokNol() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            produk.tambahStok(0);
        });

        assertEquals(10, produk.getStok());
    }

    // 3. Menguji penambahan stok dengan jumlah negatif
    @Test
    public void testTambahStokNegatif() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            produk.tambahStok(-5);
        });

        assertEquals(10, produk.getStok());
    }

    // 4. Menguji pengurangan stok
    @Test
    public void testKurangiStok() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        produk.kurangiStok(3);

        assertEquals(7, produk.getStok());
    }

    // 5. Menguji pengurangan stok dengan jumlah nol
    @Test
    public void testKurangiStokNol() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            produk.kurangiStok(0);
        });
    }

    // 6. Menguji pengurangan stok dengan jumlah negatif
    @Test
    public void testKurangiStokNegatif() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000, 10
        );

        assertThrows(IllegalArgumentException.class, () -> {
            produk.kurangiStok(-1);
        });
    }

    // 7. Menguji pengurangan stok melebihi persediaan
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

    // 8. Menguji pengaturan stok negatif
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

    // 9. Menguji harga nol
    @Test
    public void testHargaNol() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Produk("P001", "Indomie", "Makanan", 0, 10);
        });
    }

    // 10. Menguji harga negatif
    @Test
    public void testHargaNegatif() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Produk("P001", "Indomie", "Makanan", -3000, 10);
        });
    }

    // 11. Menguji harga bukan angka yang valid
    @Test
    public void testHargaNaN() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Produk("P001", "Indomie", "Makanan", Double.NaN, 10);
        });
    }

    // 12. Menguji nama produk kosong
    @Test
    public void testNamaProdukKosong() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Produk("P001", "", "Makanan", 3000, 10);
        });
    }

    // 13. Menguji kode produk kosong
    @Test
    public void testKodeProdukKosong() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Produk("", "Indomie", "Makanan", 3000, 10);
        });
    }

    // 14. Menguji kategori kosong
    @Test
    public void testKategoriKosong() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Produk("P001", "Indomie", "", 3000, 10);
        });
    }

    // 15. Menguji constructor tanpa parameter stok
    @Test
    public void testConstructorTanpaStok() {
        Produk produk = new Produk(
                "P001", "Indomie", "Makanan", 3000
        );

        assertEquals(0, produk.getStok());
    }

    // 16. Menguji data produk berhasil disimpan
    @Test
    public void testDataProdukBerhasilDisimpan() {
        Produk produk = new Produk(
                " P001 ", " Indomie ", " Makanan ", 3000, 10
        );

        assertEquals("P001", produk.getKodeProduk());
        assertEquals("Indomie", produk.getNamaProduk());
        assertEquals("Makanan", produk.getKategori());
        assertEquals(3000, produk.getHarga());
        assertEquals(10, produk.getStok());
    }
}
