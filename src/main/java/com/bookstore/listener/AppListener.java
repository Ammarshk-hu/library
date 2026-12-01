package com.bookstore.listener;

import com.bookstore.model.Book;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@WebListener
public class AppListener implements ServletContextListener, HttpSessionListener {

    public static final String ATTR_CATALOGUE = "catalogue";
    public static final String ATTR_ACTIVE_USERS = "activeUsers";
    public static final String ATTR_APP_STARTED = "appStarted";

    private static final AtomicInteger activeUsers = new AtomicInteger(0);

    @Override
    public void contextInitialized(ServletContextEvent e) {
        ServletContext ctx = e.getServletContext();

        List<Book> books = new ArrayList<>();
        books.add(new Book(1, "Head First Java", "Kathy Sierra", 650.00));
        books.add(new Book(2, "Effective Java", "Joshua Bloch", 720.00));
        books.add(new Book(3, "Clean Code", "Robert Martin", 590.00));
        books.add(new Book(4, "Java Concurrency in Practice", "Brian Goetz", 750.00));
        books.add(new Book(5, "Refactoring", "Martin Fowler", 680.00));
        books.add(new Book(6, "Designing Data-Intensive Applications", "Martin Kleppmann", 890.00));

        ctx.setAttribute(ATTR_CATALOGUE, Collections.unmodifiableList(books));
        ctx.setAttribute(ATTR_ACTIVE_USERS, 0);
        ctx.setAttribute(ATTR_APP_STARTED, new Date());

        ctx.log("BookStore started; loaded " + books.size() + " books into catalogue.");
        System.out.println("[AppListener] Application started; catalogue size = " + books.size());
    }

    @Override
    public void contextDestroyed(ServletContextEvent e) {
        e.getServletContext().log("BookStore application stopped.");
        System.out.println("[AppListener] Application stopped.");
    }

    @Override
    public void sessionCreated(HttpSessionEvent e) {
        int count = activeUsers.incrementAndGet();
        e.getSession().getServletContext().setAttribute(ATTR_ACTIVE_USERS, count);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent e) {
        int count = activeUsers.updateAndGet(current -> current > 0 ? current - 1 : 0);
        e.getSession().getServletContext().setAttribute(ATTR_ACTIVE_USERS, count);
    }

    @SuppressWarnings("unchecked")
    public static List<Book> getCatalogue(ServletContext ctx) {
        Object attr = ctx.getAttribute(ATTR_CATALOGUE);
        if (attr instanceof List<?>) {
            return (List<Book>) attr;
        }
        return Collections.emptyList();
    }

    public static Book findBookById(ServletContext ctx, int id) {
        for (Book book : getCatalogue(ctx)) {
            if (book.getId() == id) {
                return book;
            }
        }
        return null;
    }
}
