/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket.app;

/**
 *
 * @author ThinkPad T14 G2
 */
import java.util.ArrayList;
import java.util.List;
import minimarket.manajemen.ManajemenProduk;
import minimarket.model.PelangganMember;
import minimarket.model.Produk;
import minimarket.repository.PenyimpananTransaksi;
/** Satu tempat penyimpanan bersama selama aplikasi berjalan. */

public class AppData {
    private final ManajemenProduk manajemenProduk = new ManajemenProduk();
    private final List<PelangganMember> pelanggan = new ArrayList<>();
    private final PenyimpananTransaksi penyimpananTransaksi = new PenyimpananTransaksi();
    private int nomorPelanggan = 1;
    private int nomorTransaksi = 1;
    public AppData() {
        manajemenProduk.tambahProduk(new Produk("P001", "Indomie Goreng", "Makanan", 8000, 110));
        manajemenProduk.tambahProduk(new Produk("P002", "Aqua 600 ml", "Minuman", 4000, 50));
    }

    public ManajemenProduk getManajemenProduk() {
        return manajemenProduk;
    }

    public List<PelangganMember> getPelanggan() {
        return pelanggan;
    }

    public PenyimpananTransaksi getPenyimpananTransaksi() {
        return penyimpananTransaksi;
    }

    public synchronized String idPelangganBaru() {
        return String.format("C%03d", nomorPelanggan++);
    }

    public synchronized String idTransaksiBaru() {
        return String.format("TRX%05d", nomorTransaksi++);
    }
}
