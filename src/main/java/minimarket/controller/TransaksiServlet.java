
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package minimarket.controller;

import java.io.IOException;
import java.time.LocalDate;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import minimarket.app.AppData;
import minimarket.model.*;
import minimarket.pembayaran.*;

@WebServlet("/transaksi")

public class TransaksiServlet extends HttpServlet {
    private AppData app;

    @Override
    public void init() throws ServletException {
        app = (AppData) getServletContext().getAttribute("appData");

        if (app == null) throw new ServletException("AppData belum tersedia.");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Data pilihan untuk halaman kasir
        StringBuilder j = new StringBuilder("{\"produk\":[");

        synchronized (app) {
            int i = 0;

            for (Produk p : app.getManajemenProduk().getDaftarProduk()) {
                if (i++ > 0) j.append(',');

                j.append("{\"kode\":").append(JsonUtil.quote(p.getKodeProduk()))
                    .append(",\"nama\":").append(JsonUtil.quote(p.getNamaProduk()))
                    .append(",\"harga\":").append(p.getHarga())
                    .append(",\"stok\":").append(p.getStok()).append('}');
            }

            j.append("],\"pelanggan\":[");
            i = 0;

            for (PelangganMember p : app.getPelanggan()) {
                if (i++ > 0) j.append(',');

                j.append("{\"id\":").append(JsonUtil.quote(p.getIdPelanggan()))
                    .append(",\"nama\":").append(JsonUtil.quote(p.getNama()))
                    .append(",\"telepon\":").append(JsonUtil.quote(p.getNoTelepon()))
                    .append(",\"member\":").append(p.isMember()).append('}');
            }
        }

        JsonUtil.json(resp, j.append("]}").toString());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");

        try {
            HttpSession session = req.getSession(false);

            if (session == null) throw new IllegalArgumentException("Sesi login berakhir. Silakan login kembali.");

            String[] kode = req.getParameterValues("kode");
            String[] jumlah = req.getParameterValues("jumlah");

            if (kode == null || jumlah == null || kode.length == 0 || kode.length != jumlah.length)
                throw new IllegalArgumentException("Tambahkan minimal satu produk.");

            String pelangganId = req.getParameter("pelangganId");
            PelangganMember pelanggan = null;

            synchronized (app) {
                if (pelangganId != null && !pelangganId.isBlank())
                    for (PelangganMember p : app.getPelanggan())
                        if (p.getIdPelanggan().equals(pelangganId)) {
                            pelanggan = p;
                            break;
                        }

                Kasir kasir = new Kasir(
                    String.valueOf(session.getAttribute("idPengguna")),
                    String.valueOf(session.getAttribute("namaPengguna")),
                    String.valueOf(session.getAttribute("username")), ""
                );

                Transaksi t = new Transaksi(app.idTransaksiBaru(), LocalDate.now().toString(), kasir, pelanggan);

                for (int i = 0;
                     i < kode.length;
                     i++) {

                    Produk p = app.getManajemenProduk().cariProduk(kode[i]);

                    if (p == null) throw new IllegalArgumentException("Produk " + kode[i] + " tidak ditemukan.");

                    t.tambahDetail(new DetailTransaksi(p, Integer.parseInt(jumlah[i])));
                }

                String metode = req.getParameter("metode");
                Pembayaran bayar;
                double uang = 0;

                if ("Tunai".equalsIgnoreCase(metode)) {
                    uang = Double.parseDouble(req.getParameter("uangDibayar"));
                    bayar = new Tunai(uang);
                }
                else if ("QRIS".equalsIgnoreCase(metode)) {
                    bayar = new QRIS(req.getParameter("referensi"));
                }
                else throw new IllegalArgumentException("Pilih metode pembayaran Tunai atau QRIS.");

                if (!t.prosesPembayaran(bayar))
                    throw new IllegalArgumentException("Pembayaran gagal. Periksa stok dan nominal pembayaran.");

                app.getPenyimpananTransaksi().simpanTransaksi(t);

                double kembalian = (bayar instanceof Tunai) ? ((Tunai) bayar).getKembalian() : 0;

                StringBuilder j = new StringBuilder("{\"success\":true,\"id\":")
                    .append(JsonUtil.quote(t.getIdTransaksi()))
                    .append(",\"tanggal\":").append(JsonUtil.quote(t.getTanggal()))
                    .append(",\"subtotal\":").append(t.getSubtotal())
                    .append(",\"diskon\":").append(t.getDiskon())
                    .append(",\"pajak\":").append(t.getPajak())
                    .append(",\"total\":").append(t.getTotal())
                    .append(",\"metode\":").append(JsonUtil.quote(bayar.getMetodePembayaran()))
                    .append(",\"dibayar\":").append(uang)
                    .append(",\"kembalian\":").append(kembalian).append('}');

                JsonUtil.json(resp, j.toString());
            }
        }
        catch (Exception e) {
            JsonUtil.error(resp, 400, e.getMessage() == null ? "Transaksi gagal." : e.getMessage());
        }
    }
}
