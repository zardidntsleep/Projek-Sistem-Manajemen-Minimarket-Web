
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package minimarket.controller;

/**
 *
 * @author ThinkPad T14 G2
 */

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoginServletTest {
    private LoginServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;

    @BeforeEach
    void setUp() {
        servlet = new LoginServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);

        when(req.getContextPath()).thenReturn("/minimarket");
    }

    @Test
    void adminBerhasilLogin() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("123");

        HttpSession session = mock(HttpSession.class);

        when(req.getSession(false)).thenReturn(null);
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        verify(session).setAttribute("role", "ADMIN");
        verify(session).setAttribute("idPengguna", "A001");
        verify(resp).sendRedirect("/minimarket/dashboard-admin.html");
    }

    @Test
    void kasirBerhasilLogin() throws Exception {
        when(req.getParameter("username")).thenReturn("kasir");
        when(req.getParameter("password")).thenReturn("123");

        HttpSession session = mock(HttpSession.class);

        when(req.getSession(false)).thenReturn(null);
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        verify(session).setAttribute("role", "KASIR");
        verify(resp).sendRedirect("/minimarket/dashboard-kasir.html");
    }

    @Test
    void usernameAtauPasswordKosongDitolak() throws Exception {
        when(req.getParameter("username")).thenReturn("");
        when(req.getParameter("password")).thenReturn("123");

        servlet.doPost(req, resp);

        verify(resp).sendRedirect("/minimarket/index.html?error=kosong");
        verify(req, never()).getSession(true);
    }

    @Test
    void passwordSalahDitolak() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("salah");

        servlet.doPost(req, resp);

        verify(resp).sendRedirect("/minimarket/index.html?error=gagal");
        verify(req, never()).getSession(true);
    }

    @Test
    void sessionLamaDiakhiriSebelumLoginBaru() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("123");

        HttpSession oldSession = mock(HttpSession.class);
        HttpSession newSession = mock(HttpSession.class);

        when(req.getSession(false)).thenReturn(oldSession);
        when(req.getSession(true)).thenReturn(newSession);

        servlet.doPost(req, resp);

        verify(oldSession).invalidate();
        verify(newSession).setAttribute("role", "ADMIN");
    }
}
