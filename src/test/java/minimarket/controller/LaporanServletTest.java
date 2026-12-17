
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package minimarket.controller;

/**
 *
 * @author ThinkPad T14 G2
 */

import java.io.*;
import java.time.LocalDate;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import minimarket.app.AppData;
import minimarket.model.*;
import minimarket.pembayaran.Tunai;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LaporanServletTest {
    private LaporanServlet servlet;
    private AppData app;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        app = new AppData();
        servlet = new LaporanServlet();
        ServletConfig cfg = mock(ServletConfig.class);
        ServletContext ctx = mock(ServletContext.class);

        when(cfg.getServletContext()).thenReturn(ctx);
        when(ctx.getAttribute("appData")).thenReturn(app);
        servlet.init(cfg);

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        body = new StringWriter();

        when(resp.getWriter()).thenReturn(new PrintWriter(body));
    }

    private void simpanTransaksiBulanIni() throws Exception {
        Produk p = app.getManajemenProduk().cariProduk("P001");

        Transaksi t = new Transaksi("TRXTEST", LocalDate.now().toString(), new Kasir("K001", "Sinta", "kasir", ""), null);

        t.tambahDetail(new DetailTransaksi(p, 1));
        assertTrue(t.prosesPembayaran(new Tunai(100000)));

        app.getPenyimpananTransaksi().simpanTransaksi(t);
    }

    @Test
    void laporanBulanIniMemuatTransaksiDanPendapatan() throws Exception {
        simpanTransaksiBulanIni();

        when(req.getParameter("bulan")).thenReturn(String.valueOf(LocalDate.now().getMonthValue()));
        when(req.getParameter("tahun")).thenReturn(String.valueOf(LocalDate.now().getYear()));

        servlet.doGet(req, resp);

        assertTrue(body.toString().contains("\"jumlahTransaksi\":1"));
        assertTrue(body.toString().contains("\"pendapatan\":"));
        assertTrue(body.toString().contains("TRXTEST"));
    }

    @Test
    void laporanTanpaTransaksiMengembalikanNol() throws Exception {
        when(req.getParameter("bulan")).thenReturn("1");
        when(req.getParameter("tahun")).thenReturn("2026");

        servlet.doGet(req, resp);

        assertTrue(body.toString().contains("\"jumlahTransaksi\":0"));
        assertTrue(body.toString().contains("\"rataRata\":0.0"));
    }

    @Test
    void bulanDiLuarRentangDitolak() throws Exception {
        when(req.getParameter("bulan")).thenReturn("13");
        when(req.getParameter("tahun")).thenReturn("2026");

        servlet.doGet(req, resp);

        verify(resp).setStatus(400);
        assertTrue(body.toString().contains("tidak valid"));
    }

    @Test
    void bulanBukanAngkaDitolak() throws Exception {
        when(req.getParameter("bulan")).thenReturn("abc");

        servlet.doGet(req, resp);

        verify(resp).setStatus(400);
    }
}
