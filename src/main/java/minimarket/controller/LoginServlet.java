
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package minimarket.controller;

import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import minimarket.model.Admin;
import minimarket.model.Kasir;
import minimarket.model.Pengguna;

@WebServlet("/login")

public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/index.html");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");

        String username = req.getParameter("username"), password = req.getParameter("password");

        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/index.html?error=kosong");
            return;
        }

        Pengguna user = null;
        Admin admin = new Admin("A001", "Admin Utama", "admin", "123");
        Kasir kasir = new Kasir("K001", "Sinta", "kasir", "123");

        if (admin.login(username.trim(), password)) user = admin;
        else if (kasir.login(username.trim(), password)) user = kasir;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/index.html?error=gagal");
            return;
        }

        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();

        HttpSession s = req.getSession(true);
        s.setAttribute("idPengguna", user.getIdPengguna());
        s.setAttribute("namaPengguna", user.getNama());
        s.setAttribute("username", user.getUsername());

        if (user instanceof Admin) {
            s.setAttribute("role", "ADMIN");
            resp.sendRedirect(req.getContextPath() + "/dashboard-admin.html");
        }
        else {
            s.setAttribute("role", "KASIR");
            resp.sendRedirect(req.getContextPath() + "/dashboard-kasir.html");
        }
    }
}
