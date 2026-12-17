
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
import minimarket.pembayaran.QRIS;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotaServletTest {
    private NotaServlet servlet;
    private AppData app;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        app = new AppData();
        servlet = new NotaServlet();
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

    private void simpanNota() throws Exception {
        Transaksi t = new Transaksi("TRXNOTA", LocalDate.now().toString(), new Kasir("K001", "Sinta", "kasir", ""), null);

        t.tambahDetail(new DetailTransaksi(app.getManajemenProduk().cariProduk("P001"), 2));

        assertTrue(t.prosesPembayaran(new QRIS("REF-001")));
        app.getPenyimpananTransaksi().simpanTransaksi(t);
    }

    @Test
    void notaDitemukanBerdasarkanId() throws Exception {
        simpanNota();

        when(req.getParameter("id")).thenReturn("TRXNOTA");

        servlet.doGet(req, resp);

        assertTrue(body.toString().contains("TRXNOTA"));
        assertTrue(body.toString().contains("Indomie Goreng"));
        assertTrue(body.toString().contains("\"jumlah\":2"));
        assertTrue(body.toString().contains("QRIS"));
    }

    @Test
    void notaTerakhirDitemukanJikaIdTidakDiisi() throws Exception {
        simpanNota();

        when(req.getParameter("id")).thenReturn(null);

        servlet.doGet(req, resp);

        assertTrue(body.toString().contains("TRXNOTA"));
    }

    @Test
    void notaTidakDitemukanMengembalikan404() throws Exception {
        when(req.getParameter("id")).thenReturn("TIDAK-ADA");

        servlet.doGet(req, resp);

        verify(resp).setStatus(404);
        assertTrue(body.toString().contains("Nota belum tersedia"));
    }
}
