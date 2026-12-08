/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package minimarket.controller;

public final class JsonUtil {
    private JsonUtil() {
    }

    public static String quote(String value) {
        if (value == null) return "null";
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"")
        .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t") + "\"";
    }

    public static void json(jakarta.servlet.http.HttpServletResponse response, String value)
    throws java.io.IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(value);
    }

    public static void error(jakarta.servlet.http.HttpServletResponse response, int status, String message)
    throws java.io.IOException {
        response.setStatus(status);
        json(response, "{\"success\":false,\"message\":" + quote(message) + "}");
    }

    public static void success(jakarta.servlet.http.HttpServletResponse response, String message)
    throws java.io.IOException {
        json(response, "{\"success\":true,\"message\":" + quote(message) + "}");
    }
}
