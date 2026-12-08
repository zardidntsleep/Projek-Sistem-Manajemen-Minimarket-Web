package minimarket.exception;

/**
 *
 * @author ThinkPad T14 G2
 */
public class StokTidakCukupException extends Exception {

    private final String kodeProduk;
    private final int jumlahDiminta;
    private final int stokTersedia;

    public StokTidakCukupException(
            String kodeProduk,
            int jumlahDiminta,
            int stokTersedia) {

        super("Stok produk " + kodeProduk
                + " tidak mencukupi. Diminta: "
                + jumlahDiminta
                + ", tersedia: " + stokTersedia + ".");

        this.kodeProduk = kodeProduk;
        this.jumlahDiminta = jumlahDiminta;
        this.stokTersedia = stokTersedia;
    }

    public String getKodeProduk() {
        return kodeProduk;
    }

    public int getJumlahDiminta() {
        return jumlahDiminta;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }
}