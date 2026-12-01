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
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        handleRequest(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        handleRequest(req, resp);
    }

    @SuppressWarnings("unchecked")
    private void handleRequest(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }

        String action = req.getParameter("action");
        if ("add".equals(action) || "remove".equals(action) || "dec".equals(action)) {
            String idParam = req.getParameter("id");
            int id;
            try {
                if (idParam == null || idParam.isBlank()) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Book ID is required.");
                    return;
                }
                id = Integer.parseInt(idParam.trim());
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid book ID format.");
                return;
            }

            Book book = AppListener.findBookById(getServletContext(), id);
            if (book == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Unknown book ID: " + id);
                return;
            }

            synchronized (cart) {
                if ("add".equals(action)) {
                    cart.merge(id, 1, Integer::sum);
                } else if ("dec".equals(action)) {
                    Integer current = cart.get(id);
                    if (current != null) {
                        if (current <= 1) {
                            cart.remove(id);
                        } else {
                            cart.put(id, current - 1);
                        }
                    }
                } else {
                    cart.remove(id);
                }
            }

            resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/cart"));
            return;
        }

        renderCart(req, resp, cart);
    }

    private void renderCart(HttpServletRequest req, HttpServletResponse resp, Map<Integer, Integer> cart)
            throws ServletException, IOException {
        ServletContext ctx = getServletContext();
        String storeName = ctx.getInitParameter("storeName");
        String currency = (String) ctx.getAttribute("currency");
        if (currency == null || currency.isBlank()) {
            currency = "Rs.";
        }

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        HeaderServlet.writePageHead(out, req, resp, "Shopping Cart");
        req.getRequestDispatcher("/header").include(req, resp);

        String catalogUrl = resp.encodeURL(req.getContextPath() + "/catalog");
        String cartUrl = resp.encodeURL(req.getContextPath() + "/cart");
        String checkoutUrl = resp.encodeURL(req.getContextPath() + "/checkout");
        String cartMessage = (String) req.getAttribute("cartMessage");

        out.println("<main class=\"container\">");
        out.println("  <section class=\"card\">");
        out.println("    <div class=\"card-header\">");
        out.println("      <div>");
        out.println("        <h1>Your Shopping Cart</h1>");
        out.println("        <p class=\"subtitle\">Review quantities, remove items, or proceed to checkout.</p>");
        out.println("      </div>");
        out.println("      <a class=\"btn btn-secondary\" href=\"" + catalogUrl + "\">&larr; Continue Shopping</a>");
        out.println("    </div>");

        if (cartMessage != null && !cartMessage.isBlank()) {
            out.println("    <div class=\"alert alert-warn\">" + HeaderServlet.escapeHtml(cartMessage) + "</div>");
        }

        if (cart.isEmpty()) {
            out.println("    <div class=\"empty-state\">");
            out.println("      <p>Your cart is currently empty.</p>");
            out.println("      <a class=\"btn btn-primary\" href=\"" + catalogUrl + "\">Browse Books</a>");
            out.println("    </div>");
        } else {
            double grandTotal = 0.0;
            out.println("    <div class=\"table-wrap\">");
            out.println("      <table>");
            out.println("        <thead>");
            out.println("          <tr>");
            out.println("            <th>Book</th>");
            out.println("            <th>Author</th>");
            out.println("            <th>Price</th>");
            out.println("            <th>Quantity</th>");
            out.println("            <th>Subtotal</th>");
            out.println("            <th class=\"col-action\">Action</th>");
            out.println("          </tr>");
            out.println("        </thead>");
            out.println("        <tbody>");

            synchronized (cart) {
                for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                    Book book = AppListener.findBookById(ctx, entry.getKey());
                    int qty = entry.getValue() != null ? entry.getValue() : 0;
                    if (book == null || qty <= 0) {
                        continue;
                    }
                    double subtotal = book.getPrice() * qty;
                    grandTotal += subtotal;

                    out.println("          <tr>");
                    out.println("            <td><strong>" + HeaderServlet.escapeHtml(book.getTitle()) + "</strong></td>");
                    out.println("            <td>" + HeaderServlet.escapeHtml(book.getAuthor()) + "</td>");
                    out.println("            <td>" + HeaderServlet.escapeHtml(
                            String.format(Locale.US, "%s %.2f", currency, book.getPrice())) + "</td>");
                    out.println("            <td>");
                    out.println("              <div class=\"qty-controls\">");
                    out.println("                <form action=\"" + cartUrl + "\" method=\"post\" class=\"inline-form\">");
                    out.println("                  <input type=\"hidden\" name=\"action\" value=\"dec\">");
                    out.println("                  <input type=\"hidden\" name=\"id\" value=\"" + book.getId() + "\">");
                    out.println("                  <button type=\"submit\" class=\"btn btn-outline btn-xs\" title=\"Decrease\">-</button>");
                    out.println("                </form>");
                    out.println("                <span class=\"qty-val\">" + qty + "</span>");
                    out.println("                <form action=\"" + cartUrl + "\" method=\"post\" class=\"inline-form\">");
                    out.println("                  <input type=\"hidden\" name=\"action\" value=\"add\">");
                    out.println("                  <input type=\"hidden\" name=\"id\" value=\"" + book.getId() + "\">");
                    out.println("                  <button type=\"submit\" class=\"btn btn-outline btn-xs\" title=\"Increase\">+</button>");
                    out.println("                </form>");
                    out.println("              </div>");
                    out.println("            </td>");
                    out.println("            <td class=\"price\">" + HeaderServlet.escapeHtml(
                            String.format(Locale.US, "%s %.2f", currency, subtotal)) + "</td>");
                    out.println("            <td class=\"col-action\">");
                    out.println("              <form action=\"" + cartUrl + "\" method=\"post\" class=\"inline-form\">");
                    out.println("                <input type=\"hidden\" name=\"action\" value=\"remove\">");
                    out.println("                <input type=\"hidden\" name=\"id\" value=\"" + book.getId() + "\">");
                    out.println("                <button type=\"submit\" class=\"btn btn-danger btn-sm\">Remove</button>");
                    out.println("              </form>");
                    out.println("            </td>");
                    out.println("          </tr>");
                }
            }

            out.println("        </tbody>");
            out.println("        <tfoot>");
            out.println("          <tr class=\"total-row\">");
            out.println("            <td colspan=\"4\" class=\"text-right\"><strong>Grand Total</strong></td>");
            out.println("            <td class=\"price\"><strong>" + HeaderServlet.escapeHtml(
                    String.format(Locale.US, "%s %.2f", currency, grandTotal)) + "</strong></td>");
            out.println("            <td></td>");
            out.println("          </tr>");
            out.println("        </tfoot>");
            out.println("      </table>");
            out.println("    </div>");

            out.println("    <div class=\"cart-actions\">");
            out.println("      <form action=\"" + checkoutUrl + "\" method=\"post\">");
            out.println("        <button type=\"submit\" class=\"btn btn-primary\">Checkout &amp; Place Order</button>");
            out.println("      </form>");
            out.println("    </div>");
        }

        out.println("  </section>");
        out.println("</main>");
        HeaderServlet.writePageFoot(out, storeName);
    }
}
