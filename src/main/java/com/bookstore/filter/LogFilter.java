package com.bookstore.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

public class LogFilter implements Filter {

    private ServletContext servletContext;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        this.servletContext = filterConfig.getServletContext();
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        if (req.getCharacterEncoding() == null) {
            req.setCharacterEncoding("UTF-8");
        }

        HttpServletRequest request = (HttpServletRequest) req;
        long start = System.currentTimeMillis();
        String query = request.getQueryString();
        String target = request.getRequestURI() + (query != null ? "?" + query : "");
        String msg = "[LogFilter] " + request.getMethod() + " " + target + " from " + request.getRemoteAddr();
        System.out.println(msg);

        chain.doFilter(req, resp);

        long elapsed = System.currentTimeMillis() - start;
        String doneMsg = "[LogFilter] Completed " + request.getMethod() + " " + request.getRequestURI()
                + " in " + elapsed + " ms";
        System.out.println(doneMsg);
        if (servletContext != null) {
            servletContext.log(doneMsg);
        }
    }

    @Override
    public void destroy() {
        System.out.println("[LogFilter] Destroyed");
    }
}
