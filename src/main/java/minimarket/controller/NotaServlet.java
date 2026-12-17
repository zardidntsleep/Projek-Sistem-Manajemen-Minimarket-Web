
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package minimarket.controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import minimarket.app.AppData;
import minimarket.model.*;

@WebServlet("/nota")

public class NotaServlet extends HttpServlet {
    private AppData app;

    @Override
    public void init() throws ServletException {
        app = (AppData) getServletContext().getAttribute("appData");

        if (app == null) throw new ServletException("AppData belum tersedia.");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = req.getParameter("id");

        synchronized (app) {
            Transaksi found = null;
            java.util.List<Transaksi> list = app.getPenyimpananTransaksi().getDaftarTransaksi();

            for (int i = list.size() - 1;
                 i >= 0;
                 i--) {

                Transaksi t = list.get(i);

                if (id == null || id.isBlank() || id.equals(t.getIdTransaksi())) {
                    found = t;
                    break;
                }
            }

            if (found == null) {
                JsonUtil.error(resp, 404, "Nota belum tersedia. Selesaikan transaksi terlebih dahulu.");
                return;
            }

            StringBuilder j = new StringBuilder("{\"id\":").append(JsonUtil.quote(found.getIdTransaksi()))
                .append(",\"tanggal\":").append(JsonUtil.quote(found.getTanggal()))
                .append(",\"kasir\":").append(JsonUtil.quote(found.getKasir().getNama()))
                .append(",\"pelanggan\":").append(JsonUtil.quote(found.getPelanggan() == null ? "Umum" : found.getPelanggan().getNama()))
                .append(",\"subtotal\":").append(found.getSubtotal()).append(",\"diskon\":").append(found.getDiskon())
                .append(",\"pajak\":").append(found.getPajak()).append(",\"total\":").append(found.getTotal())
                .append(",\"metode\":").append(JsonUtil.quote(found.getPembayaran().getMetodePembayaran()))
                .append(",\"detail\":[");

            int i = 0;

            for (DetailTransaksi d : found.getDaftarDetail()) {
                if (i++ > 0) j.append(',');

                j.append("{\"nama\":").append(JsonUtil.quote(d.getProduk().getNamaProduk()))
                    .append(",\"jumlah\":").append(d.getJumlah()).append(",\"harga\":").append(d.getProduk().getHarga())
                    .append(",\"subtotal\":").append(d.hitungSubtotal()).append('}');
            }

            JsonUtil.json(resp, j.append("]}").toString());
        }
    }
}
