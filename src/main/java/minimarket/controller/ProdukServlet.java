/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package minimarket.controller;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import minimarket.app.AppData;
import minimarket.model.Produk;

@WebServlet("/produk")
public class ProdukServlet extends HttpServlet {

    private AppData app;

    @Override
    public void init() throws ServletException {
        app = (AppData) getServletContext().getAttribute("appData");

        if (app == null) {
            throw new ServletException(
                "AppData belum diinisialisasi."
            );
        }
    }

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp) throws IOException {

        synchronized (app) {

            List<Produk> list =
                    app.getManajemenProduk().getDaftarProduk();

            StringBuilder j = new StringBuilder("[");

            for (int i = 0; i < list.size(); i++) {

                Produk p = list.get(i);

                if (i > 0) {
                    j.append(',');
                }

                j.append("{\"kode\":")
                    .append(JsonUtil.quote(p.getKodeProduk()))
                    .append(",\"nama\":")
                    .append(JsonUtil.quote(p.getNamaProduk()))
                    .append(",\"kategori\":")
                    .append(JsonUtil.quote(p.getKategori()))
                    .append(",\"harga\":")
                    .append(p.getHarga())
                    .append(",\"stok\":")
                    .append(p.getStok())
                    .append('}');
            }

            JsonUtil.json(resp, j.append(']').toString());
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp) throws IOException {

        req.setCharacterEncoding("UTF-8");

        String aksi = req.getParameter("aksi");
        String kode = req.getParameter("kode");

        try {

            synchronized (app) {

                switch (aksi == null ? "" : aksi) {

                    case "tambah": {

                        String nama = req.getParameter("nama");
                        String kategori = req.getParameter("kategori");

                        // Memeriksa kode produk
                        if (app.getManajemenProduk()
                                .cariProduk(kode) != null) {

                            throw new IllegalArgumentException(
                                "Kode produk sudah digunakan. "
                                + "Gunakan kode lain."
                            );
                        }

                        // Memeriksa nama dan kategori produk
                        for (Produk produk :
                                app.getManajemenProduk()
                                        .getDaftarProduk()) {

                            if (produk.getNamaProduk()
                                    .trim().equalsIgnoreCase(nama.trim())
                                    && produk.getKategori()
                                    .trim().equalsIgnoreCase(kategori.trim())) {

                                throw new IllegalArgumentException(
                                    "Produk dengan nama dan kategori "
                                    + "tersebut sudah terdaftar."
                                );
                            }
                        }

                        // Menambahkan produk jika tidak duplikat
                        Produk produkBaru = new Produk(
                            kode,
                            nama,
                            kategori,
                            Double.parseDouble(
                                req.getParameter("harga")
                            ),
                            Integer.parseInt(
                                req.getParameter("stok")
                            )
                        );

                        app.getManajemenProduk()
                                .tambahProduk(produkBaru);

                        break;
                    }

                    case "ubahHarga": {

                        app.getManajemenProduk().ubahHarga(
                            kode,
                            Double.parseDouble(
                                req.getParameter("harga")
                            )
                        );

                        break;
                    }

                    case "tambahStok": {

                        Produk p = app.getManajemenProduk()
                                .cariProduk(kode);

                        if (p == null) {
                            throw new IllegalArgumentException(
                                "Produk tidak ditemukan."
                            );
                        }

                        p.tambahStok(
                            Integer.parseInt(
                                req.getParameter("jumlah")
                            )
                        );

                        break;
                    }

                    case "hapus": {

                        app.getManajemenProduk().hapusProduk(kode);

                        break;
                    }

                    default:

                        throw new IllegalArgumentException(
                            "Aksi tidak dikenali."
                        );
                }
            }

            JsonUtil.success(
                resp,
                "Aksi produk berhasil diproses."
            );

        } catch (NumberFormatException e) {

            JsonUtil.error(
                resp,
                400,
                "Harga, stok, atau jumlah harus berupa angka yang valid."
            );

        } catch (IllegalArgumentException e) {

            JsonUtil.error(
                resp,
                400,
                e.getMessage()
            );
        }
    }
}
