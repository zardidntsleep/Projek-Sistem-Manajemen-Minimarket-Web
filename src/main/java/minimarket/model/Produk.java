
package minimarket.model;

public class Produk {

    private String kodeProduk;
    private String namaProduk;
    private String kategori;
    private double harga;
    private int stok;

    public Produk(String kode, String nama,
                  String kategori, double harga) {
        this(kode, nama, kategori, harga, 0);
    }

    public Produk(String kode, String nama,
                  String kategori, double harga, int stok) {

        setKodeProduk(kode);
        setNamaProduk(nama);
        setKategori(kategori);
        setHarga(harga);
        setStok(stok);
    }

    public String getKodeProduk() {
        return kodeProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public String getKategori() {
        return kategori;
    }

    public double getHarga() {
        return harga;
    }

    public int getStok() {
        return stok;
    }

    public void setKodeProduk(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException(
                    "Kode produk tidak boleh kosong.");
        }
        this.kodeProduk = kode.trim();
    }

    public void setNamaProduk(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException(
                    "Nama produk tidak boleh kosong.");
        }
        this.namaProduk = nama.trim();
    }

    public void setKategori(String kategori) {
        if (kategori == null || kategori.isBlank()) {
            throw new IllegalArgumentException(
                    "Kategori tidak boleh kosong.");
        }
        this.kategori = kategori.trim();
    }

    public void setHarga(double harga) {
        if (!Double.isFinite(harga) || harga <= 0) {
            throw new IllegalArgumentException(
                    "Harga harus lebih dari nol.");
        }
        this.harga = harga;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException(
                    "Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah stok harus lebih dari nol.");
        }
        stok += jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah pengurangan harus lebih dari nol.");
        }

        if (jumlah > stok) {
            throw new IllegalArgumentException(
                    "Stok produk tidak mencukupi.");
        }

        stok -= jumlah;
    }

    public void tampilkanInfo() {
        System.out.println(
                kodeProduk + " | " + namaProduk
                + " | " + kategori
                + " | Rp" + harga
                + " | Stok: " + stok);
    }
}
