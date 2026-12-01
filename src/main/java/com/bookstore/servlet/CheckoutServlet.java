package com.bookstore.servlet;

import com.bookstore.listener.AppListener;
import com.bookstore.model.Book;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        processCheckout(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        processCheckout(req, resp);
    }

    @SuppressWarnings("unchecked")
    private void processCheckout(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            req.setAttribute("cartMessage", "Your cart is empty. Add at least one book before checking out.");
            req.getRequestDispatcher("/cart").forward(req, resp);
            return;
        }

        ServletContext ctx = getServletContext();
        List<OrderLine> orderLines = new ArrayList<>();
        double grandTotal = 0.0;

        synchronized (cart) {
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                Book book = AppListener.findBookById(ctx, entry.getKey());
                int qty = entry.getValue() != null ? entry.getValue() : 0;
                if (book != null && qty > 0) {
                    double subtotal = book.getPrice() * qty;
                    grandTotal += subtotal;
                    orderLines.add(new OrderLine(book, qty, subtotal));
                }
            }
            cart.clear();
        }

        if (orderLines.isEmpty()) {
            req.setAttribute("cartMessage", "No valid books were found in your cart.");
            req.getRequestDispatcher("/cart").forward(req, resp);
            return;
        }

        String storeName = ctx.getInitParameter("storeName");
        String currency = (String) ctx.getAttribute("currency");
        if (currency == null || currency.isBlank()) {
            currency = "Rs.";
        }
        String user = (String) session.getAttribute("user");
        String orderId = "ORD-" + (10000 + (System.currentTimeMillis() % 90000));
        String catalogUrl = resp.encodeURL(req.getContextPath() + "/catalog");

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        HeaderServlet.writePageHead(out, req, resp, "Order Summary");
        req.getRequestDispatcher("/header").include(req, resp);

        out.println("<main class=\"container\">");
        out.println("  <section class=\"card\">");
        out.println("    <div class=\"alert alert-success\">");
        out.println("      <strong>Order confirmed!</strong> Thank you, "
                + HeaderServlet.escapeHtml(user) + ". Your cart has been cleared.");
        out.println("    </div>");

        out.println("    <div class=\"card-header\">");
        out.println("      <div>");
        out.println("        <h1>Order Summary</h1>");
        out.println("        <p class=\"subtitle\">Reference ID: <code>" + orderId + "</code></p>");
        out.println("      </div>");
        out.println("      <a class=\"btn btn-primary\" href=\"" + catalogUrl + "\">Back to Catalogue</a>");
        out.println("    </div>");

        out.println("    <div class=\"table-wrap\">");
        out.println("      <table>");
        out.println("        <thead>");
        out.println("          <tr>");
        out.println("            <th>Book</th>");
        out.println("            <th>Author</th>");
        out.println("            <th>Unit Price</th>");
        out.println("            <th>Qty</th>");
        out.println("            <th>Subtotal</th>");
        out.println("          </tr>");
        out.println("        </thead>");
        out.println("        <tbody>");

        for (OrderLine line : orderLines) {
            out.println("          <tr>");
            out.println("            <td><strong>" + HeaderServlet.escapeHtml(line.book.getTitle()) + "</strong></td>");
            out.println("            <td>" + HeaderServlet.escapeHtml(line.book.getAuthor()) + "</td>");
            out.println("            <td>" + HeaderServlet.escapeHtml(
                    String.format(Locale.US, "%s %.2f", currency, line.book.getPrice())) + "</td>");
            out.println("            <td>" + line.qty + "</td>");
            out.println("            <td class=\"price\">" + HeaderServlet.escapeHtml(
                    String.format(Locale.US, "%s %.2f", currency, line.subtotal)) + "</td>");
            out.println("          </tr>");
        }

        out.println("        </tbody>");
        out.println("        <tfoot>");
        out.println("          <tr class=\"total-row\">");
        out.println("            <td colspan=\"4\" class=\"text-right\"><strong>Total Paid</strong></td>");
        out.println("            <td class=\"price\"><strong>" + HeaderServlet.escapeHtml(
                String.format(Locale.US, "%s %.2f", currency, grandTotal)) + "</strong></td>");
        out.println("          </tr>");
        out.println("        </tfoot>");
        out.println("      </table>");
        out.println("    </div>");
        out.println("  </section>");
        out.println("</main>");

        HeaderServlet.writePageFoot(out, storeName);
    }

    private record OrderLine(Book book, int qty, double subtotal) {
    }
}
