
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
import minimarket.model.PelangganMember;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PelangganServletTest {
    private PelangganServlet servlet;
    private AppData app;

    private HttpServletRequest req;
    private HttpServletResponse resp;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        app = new AppData();
        servlet = new PelangganServlet();

        ServletConfig config = mock(ServletConfig.class);
        ServletContext context = mock(ServletContext.class);

        when(config.getServletContext()).thenReturn(context);
        when(context.getAttribute("appData")).thenReturn(app);

        servlet.init(config);

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);

        body = new StringWriter();

        when(resp.getWriter()).thenReturn(new PrintWriter(body));
    }

    private void input(String nama, String tel, String member) {
        when(req.getParameter("nama")).thenReturn(nama);
        when(req.getParameter("telepon")).thenReturn(tel);
        when(req.getParameter("member")).thenReturn(member);
    }

    @Test
    void tambahPelangganMemberBerhasil() throws Exception {
        input("Dian", "081234567890", "true");

        servlet.doPost(req, resp);

        assertEquals(1, app.getPelanggan().size());
        assertTrue(app.getPelanggan().get(0).isMember());
        assertTrue(body.toString().contains("\"success\":true"));
    }

    @Test
    void tambahPelangganNonMemberBerhasil() throws Exception {
        input("Rina", "081234567891", "false");

        servlet.doPost(req, resp);

        assertFalse(app.getPelanggan().get(0).isMember());
    }

    @Test
    void namaKosongDitolak() throws Exception {
        input(" ", "081234567890", "true");

        servlet.doPost(req, resp);

        verify(resp).setStatus(400);
        assertTrue(body.toString().contains("wajib diisi"));
    }

    @Test
    void teleponKosongDitolak() throws Exception {
        input("Dian", "", "true");

        servlet.doPost(req, resp);

        verify(resp).setStatus(400);
    }

    @Test
    void teleponMengandungHurufDitolak() throws Exception {
        input("Dian", "08123abc890", "true");

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("hanya boleh berisi angka"));
    }

    @Test
    void teleponKurangDariSepuluhDigitDitolak() throws Exception {
        input("Dian", "081234567", "true");

        servlet.doPost(req, resp);

        verify(resp).setStatus(400);
    }

    @Test
    void teleponLebihDariLimaBelasDigitDitolak() throws Exception {
        input("Dian", "081234567890123456", "true");

        servlet.doPost(req, resp);

        verify(resp).setStatus(400);
    }

    @Test
    void teleponDuplikatDitolak() throws Exception {
        app.getPelanggan().add(new PelangganMember("C001", "Awal", "081234567890", true));

        input("Dian", "081234567890", "true");

        servlet.doPost(req, resp);

        assertEquals(1, app.getPelanggan().size());
        assertTrue(body.toString().contains("sudah terdaftar"));
    }

    @Test
    void getMenampilkanDaftarPelanggan() throws Exception {
        app.getPelanggan().add(new PelangganMember("C001", "Dian", "081234567890", true));

        servlet.doGet(req, resp);

        assertTrue(body.toString().contains("Dian"));
        assertTrue(body.toString().contains("081234567890"));
    }
}
