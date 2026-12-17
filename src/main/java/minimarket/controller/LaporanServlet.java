
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package minimarket.controller;

import java.io.IOException;
import java.time.YearMonth;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import minimarket.app.AppData;
import minimarket.model.*;
import minimarket.manajemen.LaporanPenjualan;

@WebServlet("/laporan")

public class LaporanServlet extends HttpServlet {
    private AppData app;

    @Override
    public void init() throws ServletException {
        app = (AppData) getServletContext().getAttribute("appData");
        if (app == null) throw new ServletException("AppData belum tersedia.");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int bulan, tahun;
        try {
            YearMonth now = YearMonth.now();
            bulan = Integer.parseInt(req.getParameter("bulan") == null ? String.valueOf(now.getMonthValue()) : req.getParameter("bulan"));
            tahun = Integer.parseInt(req.getParameter("tahun") == null ? String.valueOf(now.getYear()) : req.getParameter("tahun"));

            if (bulan < 1 || bulan > 12) throw new NumberFormatException();
        }
        catch (NumberFormatException e) {
            JsonUtil.error(resp, 400, "Bulan atau tahun tidak valid.");
            return;
        }

        double pendapatan = 0, pajak = 0, tunai = 0, qris = 0;
        int jumlah = 0;
        String periode = String.format("%04d-%02d", tahun, bulan);
        StringBuilder rows = new StringBuilder("[");

        synchronized (app) {
            for (Transaksi t : app.getPenyimpananTransaksi().getDaftarTransaksi()) {
                if (t.getTanggal() != null && t.getTanggal().startsWith(periode) && StatusTransaksi.BERHASIL.equals(t.getStatus())) {
                    if (jumlah++ > 0) rows.append(',');

                    rows.append("{\"id\":").append(JsonUtil.quote(t.getIdTransaksi()))
                        .append(",\"tanggal\":").append(JsonUtil.quote(t.getTanggal()))
                        .append(",\"total\":").append(t.getTotal())
                        .append(",\"metode\":").append(JsonUtil.quote(t.getPembayaran().getMetodePembayaran())).append('}');

                    pendapatan += t.getTotal();
                    pajak += t.getPajak();

                    if ("Tunai".equalsIgnoreCase(t.getPembayaran().getMetodePembayaran())) tunai += t.getTotal();
                    else qris += t.getTotal();
                }
            }
        }

        double rata = jumlah == 0 ? 0 : pendapatan / jumlah;
        String json = "{\"bulan\":" + bulan + ",\"tahun\":" + tahun +
        ",\"jumlahTransaksi\":" + jumlah +
        ",\"pendapatan\":" + pendapatan + ",\"pajak\":" + pajak + ",\"tunai\":" + tunai +
        ",\"qris\":" + qris + ",\"rataRata\":" + rata + ",\"transaksi\":" + rows + "]}";

        JsonUtil.json(resp, json);
    }
}
