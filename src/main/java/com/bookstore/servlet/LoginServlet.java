package com.bookstore.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static boolean isValidCredentials(String user, String pass) {
        return user != null && !user.isBlank() && pass != null && !pass.isBlank();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession existing = req.getSession(false);
        if (existing != null && existing.getAttribute("user") != null) {
            resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/catalog"));
            return;
        }
        renderLoginForm(req, resp, readSavedUsername(req));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String user = req.getParameter("username");
        String pass = req.getParameter("password");
        String trimmedUser = user != null ? user.trim() : "";

        if (isValidCredentials(trimmedUser, pass)) {
            HttpSession session = req.getSession();
            req.changeSessionId();
            session.setAttribute("user", trimmedUser);
            session.setAttribute("cart", new LinkedHashMap<Integer, Integer>());
            session.setAttribute("visitCount", 0);

            boolean remember = req.getParameter("remember") != null;
            String encodedUser = remember ? URLEncoder.encode(trimmedUser, StandardCharsets.UTF_8) : "";
            Cookie cookie = new Cookie("savedUser", encodedUser);
            cookie.setMaxAge(remember ? 7 * 24 * 60 * 60 : 0);
            cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
            cookie.setHttpOnly(true);
            resp.addCookie(cookie);

            resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/catalog"));
            return;
        }

        req.setAttribute("error", "Please enter both a username and a password.");
        renderLoginForm(req, resp, trimmedUser.isEmpty() ? readSavedUsername(req) : trimmedUser);
    }

    private String readSavedUsername(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return "";
        }
        for (Cookie c : cookies) {
            if ("savedUser".equals(c.getName()) && c.getValue() != null) {
                return URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    private void renderLoginForm(HttpServletRequest req, HttpServletResponse resp, String prefillUser)
            throws IOException {
        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String storeName = getServletContext().getInitParameter("storeName");
        if (storeName == null || storeName.isBlank()) {
            storeName = "Online Book Store";
        }

        String error = (String) req.getAttribute("error");
        String savedCookie = readSavedUsername(req);
        boolean rememberChecked = !savedCookie.isEmpty() || req.getParameter("remember") != null;
        String actionUrl = resp.encodeURL(req.getContextPath() + "/login");
        String homeUrl = resp.encodeURL(req.getContextPath() + "/index.html");

        HeaderServlet.writePageHead(out, req, resp, "Login");
        out.println("<main class=\"container auth-wrapper\">");
        out.println("  <section class=\"card auth-card\">");
        out.println("    <p class=\"eyebrow\">" + HeaderServlet.escapeHtml(storeName) + "</p>");
        out.println("    <h1>Sign In</h1>");
        out.println("    <p class=\"subtitle\">Log in to browse the catalogue and manage your shopping cart.</p>");

        if (error != null && !error.isBlank()) {
            out.println("    <div class=\"alert alert-error\">" + HeaderServlet.escapeHtml(error) + "</div>");
        }

        out.println("    <form action=\"" + actionUrl + "\" method=\"post\" class=\"form-stack\">");
        out.println("      <label for=\"username\">Username</label>");
        out.println("      <input type=\"text\" id=\"username\" name=\"username\" value=\""
                + HeaderServlet.escapeHtml(prefillUser) + "\" placeholder=\"Enter username\" required autofocus>");

        out.println("      <label for=\"password\">Password</label>");
        out.println("      <input type=\"password\" id=\"password\" name=\"password\" placeholder=\"Enter password\" required>");

        out.println("      <label class=\"checkbox-row\">");
        out.println("        <input type=\"checkbox\" name=\"remember\" value=\"yes\""
                + (rememberChecked ? " checked" : "") + ">");
        out.println("        <span>Remember my username</span>");
        out.println("      </label>");

        out.println("      <button type=\"submit\" class=\"btn btn-primary btn-block\">Sign In</button>");
        out.println("    </form>");

        out.println("    <div class=\"hint-box\">");
        out.println("      <strong>Tip:</strong> Enter any username and password to sign in.");
        out.println("    </div>");
        out.println("    <p class=\"text-center mt-sm\"><a href=\"" + homeUrl + "\">&larr; Back to Welcome Page</a></p>");
        out.println("  </section>");
        out.println("</main>");
        HeaderServlet.writePageFoot(out, storeName);
    }
}
