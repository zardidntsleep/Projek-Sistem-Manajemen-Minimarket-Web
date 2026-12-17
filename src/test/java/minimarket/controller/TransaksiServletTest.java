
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
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import minimarket.app.AppData;
import minimarket.model.Produk;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransaksiServletTest {
    private TransaksiServlet servlet;
    private AppData app;

    private HttpServletRequest req;
    private HttpServletResponse resp;
    private StringWriter body;
    private HttpSession session;

    @BeforeEach
    void setUp() throws Exception {
        app = new AppData();
        servlet = new TransaksiServlet();

        ServletConfig config = mock(ServletConfig.class);
        ServletContext context = mock(ServletContext.class);

        when(config.getServletContext()).thenReturn(context);
        when(context.getAttribute("appData")).thenReturn(app);

        servlet.init(config);

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);

        body = new StringWriter();
        when(resp.getWriter()).thenReturn(new PrintWriter(body));

        session = mock(HttpSession.class);
        when(req.getSession(false)).thenReturn(session);

        when(session.getAttribute("idPengguna")).thenReturn("K001");
        when(session.getAttribute("namaPengguna")).thenReturn("Sinta");
        when(session.getAttribute("username")).thenReturn("kasir");
    }

    private void produkSatu() {
        when(req.getParameterValues("kode")).thenReturn(new String[]{"P001"});
        when(req.getParameterValues("jumlah")).thenReturn(new String[]{"1"});
    }

    @Test
    void transaksiTunaiBerhasilDanStokBerkurang() throws Exception {
        produkSatu();

        when(req.getParameter("metode")).thenReturn("Tunai");
        when(req.getParameter("uangDibayar")).thenReturn("10000");

        int stok = app.getManajemenProduk().cariProduk("P001").getStok();

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"success\":true"));
        assertEquals(stok - 1, app.getManajemenProduk().cariProduk("P001").getStok());
        assertEquals(1, app.getPenyimpananTransaksi().getJumlahTransaksi());
    }

    @Test
    void transaksiQrisBerhasil() throws Exception {
        produkSatu();

        when(req.getParameter("metode")).thenReturn("QRIS");
        when(req.getParameter("referensi")).thenReturn("REF123");

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"success\":true"));
        assertTrue(body.toString().contains("QRIS"));
    }

    @Test
    void transaksiTanpaSessionDitolak() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        produkSatu();

        servlet.doPost(req, resp);

        verify(resp).setStatus(400);
        assertTrue(body.toString().contains("Sesi login berakhir"));
    }

    @Test
    void transaksiTanpaProdukDitolak() throws Exception {
        when(req.getParameterValues("kode")).thenReturn(null);
        when(req.getParameterValues("jumlah")).thenReturn(null);

        servlet.doPost(req, resp);

        verify(resp).setStatus(400);
        assertTrue(body.toString().contains("minimal satu produk"));
    }

    @Test
    void kodeProdukTidakDitemukanDitolak() throws Exception {
        when(req.getParameterValues("kode")).thenReturn(new String[]{"XXX"});
        when(req.getParameterValues("jumlah")).thenReturn(new String[]{"1"});

        when(req.getParameter("metode")).thenReturn("Tunai");
        when(req.getParameter("uangDibayar")).thenReturn("10000");

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("tidak ditemukan"));
    }

    @Test
    void pembayaranTunaiKurangDitolakDanStokTetap() throws Exception {
        produkSatu();

        when(req.getParameter("metode")).thenReturn("Tunai");
        when(req.getParameter("uangDibayar")).thenReturn("100");

        int stok = app.getManajemenProduk().cariProduk("P001").getStok();

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"success\":false"));
        assertEquals(stok, app.getManajemenProduk().cariProduk("P001").getStok());
        assertEquals(0, app.getPenyimpananTransaksi().getJumlahTransaksi());
    }

    @Test
    void stokTidakCukupDitolak() throws Exception {
        Produk p = app.getManajemenProduk().cariProduk("P001");
        p.setStok(0);

        produkSatu();

        when(req.getParameter("metode")).thenReturn("Tunai");
        when(req.getParameter("uangDibayar")).thenReturn("10000");

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"success\":false"));
    }

    @Test
    void metodePembayaranTidakValidDitolak() throws Exception {
        produkSatu();

        when(req.getParameter("metode")).thenReturn("Kartu");

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("Pilih metode pembayaran"));
    }

    @Test
    void getMengambilDaftarProduk() throws Exception {
        servlet.doGet(req, resp);

        assertTrue(body.toString().contains("Indomie Goreng"));
        assertTrue(body.toString().contains("\"produk\""));
    }
}
