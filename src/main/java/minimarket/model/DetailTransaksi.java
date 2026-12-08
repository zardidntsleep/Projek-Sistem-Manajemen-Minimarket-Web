
package minimarket.model;

import minimarket.exception.StokTidakCukupException;

public class DetailTransaksi {

    private final Produk produk;
    private int jumlah;

    public DetailTransaksi(Produk produk, int jumlah)
            throws StokTidakCukupException {

        if (produk == null) {
            throw new IllegalArgumentException(
                    "Produk tidak boleh kosong.");
        }

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah produk harus lebih dari nol.");
        }

        if (jumlah > produk.getStok()) {
            throw new StokTidakCukupException(
                    produk.getKodeProduk(),
                    jumlah,
                    produk.getStok());
        }

        this.produk = produk;
        this.jumlah = jumlah;
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void tambahJumlah(int tambahan)
            throws StokTidakCukupException {

        if (tambahan <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah tambahan harus lebih dari nol.");
        }

        int jumlahBaru = jumlah + tambahan;

        if (jumlahBaru > produk.getStok()) {
            throw new StokTidakCukupException(
                    produk.getKodeProduk(),
                    jumlahBaru,
                    produk.getStok());
        }

        jumlah = jumlahBaru;
    }

    public double hitungSubtotal() {
        return produk.getHarga() * jumlah;
    }

    public void tampilkanDetail() {
        System.out.println(
                produk.getNamaProduk() + " | " + jumlah
                + " x Rp" + produk.getHarga()
                + " = Rp" + hitungSubtotal());
    }
}