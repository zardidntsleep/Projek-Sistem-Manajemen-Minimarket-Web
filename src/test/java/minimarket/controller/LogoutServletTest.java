
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package minimarket.controller;

/**
 *
 * @author ThinkPad T14 G2
 */

import jakarta.servlet.http.*;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class LogoutServletTest {

    @Test
    void logoutMengakhiriSession() throws Exception {
        LogoutServlet servlet = new LogoutServlet();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);

        when(req.getSession(false)).thenReturn(session);
        when(req.getContextPath()).thenReturn("/minimarket");

        servlet.doPost(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/minimarket/index.html?logout=berhasil");
    }

    @Test
    void logoutTanpaSessionTetapRedirect() throws Exception {
        LogoutServlet servlet = new LogoutServlet();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);

        when(req.getSession(false)).thenReturn(null);
        when(req.getContextPath()).thenReturn("");

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/index.html?logout=berhasil");
    }
}
