/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt
 * to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java
 * to edit this template
 */

package minimarket.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@WebFilter("/*")

public class AuthFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI()
                .substring(req.getContextPath().length());


        // Halaman dan file yang boleh diakses tanpa login
        if (uri.equals("/")
                || uri.equals("/index.html")
                || uri.equals("/login")
                || uri.startsWith("/css/")
                || uri.startsWith("/js/")
                || uri.startsWith("/images/")
                || uri.equals("/favicon.ico")) {

            chain.doFilter(request, response);
            return;
        }


        // Memeriksa session pengguna
        HttpSession session = req.getSession(false);

        String role = session == null
                ? null
                : (String) session.getAttribute("role");


        // Mengizinkan proses logout
        if (uri.equals("/logout")) {

            chain.doFilter(request, response);
            return;
        }


        // Jika belum login, arahkan ke halaman login
        if (role == null) {

            resp.sendRedirect(
                    req.getContextPath() + "/index.html?error=sesi"
            );

            return;
        }


        // Halaman dan fitur khusus Admin
        boolean adminOnly =
                uri.equals("/dashboard-admin.html")
                || uri.equals("/manajemen-produk.html")
                || uri.equals("/laporan-penjualan.html")
                || uri.equals("/laporan")
                || (uri.equals("/produk")
                && "POST".equalsIgnoreCase(req.getMethod()));


        // Halaman dan fitur khusus Kasir
        boolean cashierOnly =
                uri.equals("/dashboard-kasir.html")
                || uri.equals("/data-produk.html")
                || uri.equals("/data-pelanggan.html")
                || uri.equals("/transaksi.html")
                || uri.equals("/pelanggan")
                || uri.equals("/transaksi")
                || uri.equals("/nota");


        // Membatasi akses Admin
        if (adminOnly && !"ADMIN".equals(role)) {

            resp.sendError(403, "Halaman khusus Admin.");
            return;
        }


        // Membatasi akses Kasir
        if (cashierOnly && !"KASIR".equals(role)) {

            resp.sendError(403, "Halaman khusus Kasir.");
            return;
        }


        // Mencegah penggunaan cache pada halaman yang dilindungi
        resp.setHeader(
                "Cache-Control",
                "no-store, no-cache, must-revalidate"
        );

        chain.doFilter(request, response);
    }
}
