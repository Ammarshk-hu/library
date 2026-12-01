package com.bookstore.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

public class HeaderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PrintWriter out = resp.getWriter();
        String ctx = req.getContextPath();

        String storeName = getServletContext().getInitParameter("storeName");
        if (storeName == null || storeName.isBlank()) {
            storeName = "Online Book Store";
        }

        HttpSession session = req.getSession(false);
        String user = session != null ? (String) session.getAttribute("user") : null;
        int cartCount = getCartItemCount(session);

        String catalogUrl = resp.encodeURL(ctx + "/catalog");
        String cartUrl = resp.encodeURL(ctx + "/cart");
        String logoutUrl = resp.encodeURL(ctx + "/logout");

        out.println("<header class=\"navbar\">");
        out.println("  <div class=\"navbar-inner\">");
        out.println("    <a class=\"brand\" href=\"" + catalogUrl + "\">" + escapeHtml(storeName) + "</a>");
        out.println("    <nav class=\"nav-links\">");
        out.println("      <a href=\"" + catalogUrl + "\">Catalogue</a>");
        out.println("      <a href=\"" + cartUrl + "\">Cart <span class=\"badge\">" + cartCount + "</span></a>");
        if (user != null) {
            out.println("      <span class=\"user-pill\">User: <strong>" + escapeHtml(user) + "</strong></span>");
            out.println("      <a class=\"btn btn-outline btn-sm\" href=\"" + logoutUrl + "\">Logout</a>");
        }
        out.println("    </nav>");
        out.println("  </div>");
        out.println("</header>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }

    @SuppressWarnings("unchecked")
    private int getCartItemCount(HttpSession session) {
        if (session == null) {
            return 0;
        }
        Object attr = session.getAttribute("cart");
        if (!(attr instanceof Map<?, ?>)) {
            return 0;
        }
        Map<Integer, Integer> cart = (Map<Integer, Integer>) attr;
        int total = 0;
        for (Integer qty : cart.values()) {
            if (qty != null && qty > 0) {
                total += qty;
            }
        }
        return total;
    }

    public static void writePageHead(PrintWriter out, HttpServletRequest req,
                                     HttpServletResponse resp, String title) {
        String cssUrl = resp.encodeURL(req.getContextPath() + "/css/style.css");
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("  <meta charset=\"UTF-8\">");
        out.println("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("  <title>" + escapeHtml(title) + " - Online Book Store</title>");
        out.println("  <link rel=\"stylesheet\" href=\"" + cssUrl + "\">");
        out.println("</head>");
        out.println("<body>");
    }

    public static void writePageFoot(PrintWriter out, String storeName) {
        String label = (storeName == null || storeName.isBlank()) ? "Online Book Store" : storeName;
        out.println("<footer class=\"footer\">");
        out.println("  <p>" + escapeHtml(label) + " &middot; Pure Jakarta Servlet 6.0 Application</p>");
        out.println("</footer>");
        out.println("</body>");
        out.println("</html>");
    }

    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
