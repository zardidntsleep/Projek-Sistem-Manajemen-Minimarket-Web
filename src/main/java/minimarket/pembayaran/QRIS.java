/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package minimarket.pembayaran;

/**
 *
 * @author ThinkPad T14 G2
 */
import minimarket.exception.PembayaranException;

public class QRIS implements Pembayaran {

    private String nomorReferensi;

    public QRIS(String nomorReferensi) {
        this.nomorReferensi = nomorReferensi;
    }

    @Override
    public boolean bayar(double total)
            throws PembayaranException {

        if (nomorReferensi == null
                || nomorReferensi.isBlank()) {
            throw new PembayaranException(
                    "Nomor referensi QRIS belum diisi.");
        }

        if (!Double.isFinite(total) || total <= 0) {
            throw new PembayaranException(
                    "Total pembayaran tidak valid.");
        }

        System.out.println(
                "Pembayaran QRIS berhasil disimulasikan.");
        System.out.println(
                "Nomor referensi: " + nomorReferensi);

        return true;
    }

    @Override
    public String getMetodePembayaran() {
        return "QRIS";
    }
}