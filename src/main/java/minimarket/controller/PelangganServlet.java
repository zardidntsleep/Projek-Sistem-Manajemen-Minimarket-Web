/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package minimarket.controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import minimarket.app.AppData;
import minimarket.model.PelangganMember;

@WebServlet("/pelanggan")

public class PelangganServlet extends HttpServlet {
    private AppData app;

    @Override public void init() throws ServletException {
        app=(AppData)getServletContext().getAttribute("appData");
        if(app==null) throw new ServletException("AppData belum tersedia.");
    }

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws IOException {
        synchronized(app) {
            StringBuilder j=new StringBuilder("[");
            int i=0;
            for(PelangganMember p:app.getPelanggan()) {
                if(i++>0)j.append(',');
                j.append("{\"id\":").append(JsonUtil.quote(p.getIdPelanggan()))
                .append(",\"nama\":").append(JsonUtil.quote(p.getNama()))
                .append(",\"telepon\":").append(JsonUtil.quote(p.getNoTelepon()))
                .append(",\"member\":").append(p.isMember()).append('}');
            }
            JsonUtil.json(resp,j.append(']').toString());
        }
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            String nama=req.getParameter("nama"), tel=req.getParameter("telepon");
            if(nama==null||nama.isBlank()||tel==null||tel.isBlank())
            throw new IllegalArgumentException("Nama dan nomor telepon wajib diisi.");
            boolean member=Boolean.parseBoolean(req.getParameter("member"));
            synchronized(app) {
                for(PelangganMember p:app.getPelanggan())
                if(p.getNoTelepon().equals(tel.trim()))
                throw new IllegalArgumentException("Nomor telepon sudah terdaftar.");
                String id=app.idPelangganBaru();
                app.getPelanggan().add(new PelangganMember(id,nama.trim(),tel.trim(),member));
            }
            JsonUtil.success(resp,"Pelanggan berhasil ditambahkan.");
        }
        catch(IllegalArgumentException e) {
            JsonUtil.error(resp,400,e.getMessage());
        }
    }
}
