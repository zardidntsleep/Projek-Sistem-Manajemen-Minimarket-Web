
package minimarket.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import minimarket.exception.PembayaranException;
import minimarket.exception.StokTidakCukupException;
import minimarket.pembayaran.Pembayaran;

public class Transaksi {

    private String idTransaksi;
    private String tanggal;
    private Kasir kasir;
    private PelangganMember pelanggan;
    private ArrayList<DetailTransaksi> daftarDetail;
    private Pembayaran pembayaran;
    private String status;
    private double subtotal;
    private double diskon;
    private double pajak;
    private double total;

    public Transaksi(String id, String tanggal,
            Kasir kasir, PelangganMember pelanggan) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "ID transaksi tidak boleh kosong.");
        }

        this.idTransaksi = id;
        this.tanggal = tanggal;
        this.kasir = kasir;
        this.pelanggan = pelanggan;
        this.daftarDetail = new ArrayList<>();
        this.status = StatusTransaksi.GAGAL;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public String getTanggal() {
        return tanggal;
    }

    public Kasir getKasir() {
        return kasir;
    }

    public PelangganMember getPelanggan() {
        return pelanggan;
    }

    public String getStatus() {
        return status;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiskon() {
        return diskon;
    }

    public double getPajak() {
        return pajak;
    }

    public double getTotal() {
        return total;
    }

    public List<DetailTransaksi> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public void tambahDetail(DetailTransaksi detail)
            throws StokTidakCukupException {

        if (detail == null) {
            throw new IllegalArgumentException(
                    "Detail transaksi tidak boleh kosong.");
        }

        for (DetailTransaksi item : daftarDetail) {

            if (item.getProduk().getKodeProduk()
                    .equalsIgnoreCase(
                            detail.getProduk().getKodeProduk())) {

                item.tambahJumlah(detail.getJumlah());
                return;
            }
        }

        daftarDetail.add(detail);
    }

    public double hitungSubtotal() {

        subtotal = 0;

        for (DetailTransaksi detail : daftarDetail) {
            subtotal += detail.hitungSubtotal();
        }

        return subtotal;
    }

    public double hitungDiskon() {

        if (pelanggan != null) {
            diskon = pelanggan.hitungDiskon(subtotal);
        } else {
            diskon = 0;
        }

        return diskon;
    }

    public double hitungPajak() {
        pajak = (subtotal - diskon) * 0.10;
        return pajak;
    }

    public double hitungTotal() {

        hitungSubtotal();
        hitungDiskon();
        hitungPajak();

        total = subtotal - diskon + pajak;
        return total;
    }

    public boolean prosesPembayaran(Pembayaran pembayaran) {

        if (StatusTransaksi.BERHASIL.equals(status)) {
            System.out.println(
                    "Transaksi sudah berhasil dibayar.");
            return false;
        }

        if (daftarDetail.isEmpty()) {
            System.out.println(
                    "Transaksi belum memiliki barang.");
            return false;
        }

        if (pembayaran == null) {
            System.out.println(
                    "Metode pembayaran belum dipilih.");
            return false;
        }

        // Periksa kembali stok sebelum pembayaran.
        try {
            for (DetailTransaksi detail : daftarDetail) {

                if (detail.getJumlah()
                        > detail.getProduk().getStok()) {

                    throw new StokTidakCukupException(
                            detail.getProduk().getKodeProduk(),
                            detail.getJumlah(),
                            detail.getProduk().getStok());
                }
            }

            hitungTotal();

            if (!pembayaran.bayar(total)) {
                status = StatusTransaksi.GAGAL;
                return false;
            }

            // Stok dikurangi setelah pembayaran berhasil.
            for (DetailTransaksi detail : daftarDetail) {
                detail.getProduk().kurangiStok(
                        detail.getJumlah());
            }

            this.pembayaran = pembayaran;
            status = StatusTransaksi.BERHASIL;

            return true;

        } catch (PembayaranException
                | StokTidakCukupException e) {

            status = StatusTransaksi.GAGAL;

            System.out.println(
                    "Transaksi gagal: " + e.getMessage());

            return false;
        }
    }

    public void tampilkanTransaksi() {

        System.out.println("ID Transaksi: " + idTransaksi);
        System.out.println("Tanggal: " + tanggal);
        System.out.println("Kasir: " + kasir.getNama());

        if (pelanggan != null) {
            System.out.println(
                    "Pelanggan: " + pelanggan.getNama());
        } else {
            System.out.println("Pelanggan: Umum");
        }

        System.out.println("--------------------------------");

        for (DetailTransaksi detail : daftarDetail) {
            detail.tampilkanDetail();
        }

        System.out.println("--------------------------------");
        System.out.println("Subtotal: Rp" + subtotal);
        System.out.println("Diskon: Rp" + diskon);
        System.out.println("Pajak 10%: Rp" + pajak);
        System.out.println("Total: Rp" + total);

        if (pembayaran != null) {
            System.out.println(
                    "Metode pembayaran: "
                    + pembayaran.getMetodePembayaran());
        }

        System.out.println("Status: " + status);
    }
}

