
package minimarket.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import minimarket.model.StatusTransaksi;
import minimarket.model.Transaksi;

public class PenyimpananTransaksi {

    private final ArrayList<Transaksi> daftarTransaksi;

    public PenyimpananTransaksi() {
        daftarTransaksi = new ArrayList<>();
    }

    public void simpanTransaksi(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException(
                    "Transaksi tidak boleh null.");
        }

        if (!StatusTransaksi.BERHASIL.equals(
                transaksi.getStatus())) {
            throw new IllegalArgumentException(
                    "Hanya transaksi berhasil yang dapat disimpan.");
        }

        for (Transaksi data : daftarTransaksi) {
            if (data.getIdTransaksi().equals(
                    transaksi.getIdTransaksi())) {
                throw new IllegalArgumentException(
                        "ID transaksi sudah tersimpan.");
            }
        }

        daftarTransaksi.add(transaksi);
        System.out.println("Transaksi berhasil disimpan.");
    }

    public List<Transaksi> getDaftarTransaksi() {
        return Collections.unmodifiableList(daftarTransaksi);
    }

    public int getJumlahTransaksi() {
        return daftarTransaksi.size();
    }
}
