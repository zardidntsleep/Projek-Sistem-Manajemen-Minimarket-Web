
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package minimarket.controller;

/**
 *
 * @author ThinkPad T14 G2
 */

import java.io.PrintWriter;
import java.io.StringWriter;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import minimarket.app.AppData;
import minimarket.model.Produk;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProdukServletTest {

    private ProdukServlet servlet;
    private AppData app;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter responseBody;

    @BeforeEach
    void setUp() throws Exception {
        app = new AppData();

        servlet = new ProdukServlet();

        ServletConfig config = mock(ServletConfig.class);
        ServletContext context = mock(ServletContext.class);

        when(config.getServletContext()).thenReturn(context);
        when(context.getAttribute("appData")).thenReturn(app);

        servlet.init(config);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);

        responseBody = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(responseBody));
    }

    private void siapkanRequestTambah(
            String kode, String nama, String kategori,
            String harga, String stok) {

        when(request.getParameter("aksi")).thenReturn("tambah");
        when(request.getParameter("kode")).thenReturn(kode);
        when(request.getParameter("nama")).thenReturn(nama);
        when(request.getParameter("kategori")).thenReturn(kategori);
        when(request.getParameter("harga")).thenReturn(harga);
        when(request.getParameter("stok")).thenReturn(stok);
    }

    @Test
    void testTambahProdukBerhasil() throws Exception {
        siapkanRequestTambah(
                "P003", "Susu UHT", "Minuman", "7000", "20"
        );

        servlet.doPost(request, response);

        Produk hasil = app.getManajemenProduk().cariProduk("P003");

        assertNotNull(hasil);
        assertEquals("Susu UHT", hasil.getNamaProduk());
        assertEquals("Minuman", hasil.getKategori());
        assertTrue(responseBody.toString().contains("\"success\":true"));
        verify(response, never()).setStatus(400);
    }

    @Test
    void testTambahProdukDenganKodeDuplikat() throws Exception {
        siapkanRequestTambah(
                "P001", "Produk Baru", "Makanan", "5000", "10"
        );

        servlet.doPost(request, response);

        assertNull(app.getManajemenProduk().cariProduk("P003"));
        verify(response).setStatus(400);
        assertTrue(responseBody.toString().contains("\"success\":false"));
        assertTrue(responseBody.toString().contains("Kode produk sudah digunakan"));
    }

    @Test
    void testTambahProdukDenganNamaDanKategoriDuplikat() throws Exception {
        siapkanRequestTambah(
                "P003", "Indomie Goreng", "Makanan", "3000", "10"
        );

        servlet.doPost(request, response);

        assertNull(app.getManajemenProduk().cariProduk("P003"));
        verify(response).setStatus(400);
        assertTrue(responseBody.toString().contains("nama dan kategori tersebut sudah terdaftar"));
    }

    @Test
    void testNamaSamaDenganKategoriBerbedaBerhasil() throws Exception {
        siapkanRequestTambah(
                "P003", "Indomie Goreng", "Snack", "3000", "10"
        );

        servlet.doPost(request, response);

        Produk hasil = app.getManajemenProduk().cariProduk("P003");

        assertNotNull(hasil);
        assertEquals("Indomie Goreng", hasil.getNamaProduk());
        assertEquals("Snack", hasil.getKategori());
        assertTrue(responseBody.toString().contains("\"success\":true"));
    }
}
