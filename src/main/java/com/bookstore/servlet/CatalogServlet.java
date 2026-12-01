package com.bookstore.servlet;

import com.bookstore.listener.AppListener;
import com.bookstore.model.Book;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;

@WebServlet(
        name = "CatalogServlet",
        urlPatterns = "/catalog",
        loadOnStartup = 1,
        initParams = @WebInitParam(name = "currency", value = "Rs.")
)
public class CatalogServlet extends HttpServlet {

    private String currency;

    @Override
    public void init() throws ServletException {
        String configuredCurrency = getServletConfig().getInitParameter("currency");
        this.currency = (configuredCurrency != null && !configuredCurrency.isBlank())
                ? configuredCurrency.trim()
                : "Rs.";

        ServletContext ctx = getServletContext();
        ctx.setAttribute("currency", this.currency);
        ctx.log("CatalogServlet initialized with currency = " + this.currency);
        System.out.println("[CatalogServlet] init() called; currency = " + this.currency);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServletContext ctx = getServletContext();
        HttpSession session = req.getSession(false);

        Integer visits = (Integer) session.getAttribute("visitCount");
        int visitCount = (visits == null ? 0 : visits) + 1;
        session.setAttribute("visitCount", visitCount);

        Integer activeUsersAttr = (Integer) ctx.getAttribute(AppListener.ATTR_ACTIVE_USERS);
        int activeUsers = activeUsersAttr != null ? activeUsersAttr : 1;

        List<Book> catalogue = AppListener.getCatalogue(ctx);
        String storeName = ctx.getInitParameter("storeName");
        String userAgent = req.getHeader("User-Agent");

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        HeaderServlet.writePageHead(out, req, resp, "Book Catalogue");
        req.getRequestDispatcher("/header").include(req, resp);

        out.println("<main class=\"container\">");
        out.println("  <section class=\"stats-grid\">");
        out.println("    <div class=\"stat-card\">");
        out.println("      <span class=\"stat-label\">Active Users (Sessions)</span>");
        out.println("      <strong class=\"stat-value\">" + activeUsers + "</strong>");
        out.println("    </div>");
        out.println("    <div class=\"stat-card\">");
        out.println("      <span class=\"stat-label\">Your Catalogue Visits</span>");
        out.println("      <strong class=\"stat-value\">" + visitCount + "</strong>");
        out.println("    </div>");
        out.println("    <div class=\"stat-card\">");
        out.println("      <span class=\"stat-label\">Books Available</span>");
        out.println("      <strong class=\"stat-value\">" + catalogue.size() + "</strong>");
        out.println("    </div>");
        out.println("  </section>");

        out.println("  <section class=\"card\">");
        out.println("    <div class=\"card-header\">");
        out.println("      <div>");
        out.println("        <h1>Book Catalogue</h1>");
        out.println("        <p class=\"subtitle\">Browse our collection and add books to your cart.</p>");
        out.println("      </div>");
        out.println("      <a class=\"btn btn-secondary\" href=\""
                + resp.encodeURL(req.getContextPath() + "/cart") + "\">View Cart</a>");
        out.println("    </div>");

        String cartActionUrl = resp.encodeURL(req.getContextPath() + "/cart");
        out.println("    <div class=\"table-wrap\">");
        out.println("      <table>");
        out.println("        <thead>");
        out.println("          <tr>");
        out.println("            <th>ID</th>");
        out.println("            <th>Title</th>");
        out.println("            <th>Author</th>");
        out.println("            <th>Price</th>");
        out.println("            <th class=\"col-action\">Action</th>");
        out.println("          </tr>");
        out.println("        </thead>");
        out.println("        <tbody>");

        for (Book book : catalogue) {
            String formattedPrice = String.format(Locale.US, "%s %.2f", currency, book.getPrice());
            out.println("          <tr>");
            out.println("            <td>#" + book.getId() + "</td>");
            out.println("            <td><strong>" + HeaderServlet.escapeHtml(book.getTitle()) + "</strong></td>");
            out.println("            <td>" + HeaderServlet.escapeHtml(book.getAuthor()) + "</td>");
            out.println("            <td class=\"price\">" + HeaderServlet.escapeHtml(formattedPrice) + "</td>");
            out.println("            <td class=\"col-action\">");
            out.println("              <form action=\"" + cartActionUrl + "\" method=\"post\" class=\"inline-form\">");
            out.println("                <input type=\"hidden\" name=\"action\" value=\"add\">");
            out.println("                <input type=\"hidden\" name=\"id\" value=\"" + book.getId() + "\">");
            out.println("                <button type=\"submit\" class=\"btn btn-primary btn-sm\">Add to Cart</button>");
            out.println("              </form>");
            out.println("            </td>");
            out.println("          </tr>");
        }

        out.println("        </tbody>");
        out.println("      </table>");
        out.println("    </div>");

        if (userAgent != null && !userAgent.isBlank()) {
            out.println("    <p class=\"meta-note\">Client browser: "
                    + HeaderServlet.escapeHtml(userAgent) + "</p>");
        }
        out.println("  </section>");
        out.println("</main>");

        HeaderServlet.writePageFoot(out, storeName);
    }

    @Override
    public void destroy() {
        System.out.println("[CatalogServlet] destroy() called");
    }
}
