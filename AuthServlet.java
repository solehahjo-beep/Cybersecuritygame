package com.scamcatcher;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;

@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {

    UserDAO dao = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        if (path.equals("/login")) {
            handleLogin(req, res);
        } else if (path.equals("/register")) {
            handleRegister(req, res);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String[] result = dao.loginUser(username, password);

        if (result != null) {
            HttpSession session = req.getSession();
            session.setAttribute("fullName", result[0]);
            session.setAttribute("role", result[1]);
            if (result[1].equals("ADMIN")) {
                res.sendRedirect(req.getContextPath() + "/admin/dashboard.html");
            } else {
                res.sendRedirect(req.getContextPath() + "/player/dashboard.html");
            }
        } else {
            res.sendRedirect(req.getContextPath() + "/login.html?error=invalid");
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        String fullName = req.getParameter("fullName");
        String username = req.getParameter("username");
        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        if (dao.usernameExists(username)) {
            res.sendRedirect(req.getContextPath() + "/login.html?error=username");
            return;
        }
        if (dao.emailExists(email)) {
            res.sendRedirect(req.getContextPath() + "/login.html?error=email");
            return;
        }

        boolean ok = dao.registerUser(fullName, username, email, password);
        if (ok) {
            res.sendRedirect(req.getContextPath() + "/login.html?success=registered");
        } else {
            res.sendRedirect(req.getContextPath() + "/login.html?error=failed");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        if (req.getServletPath().equals("/logout")) {
            req.getSession().invalidate();
            res.sendRedirect(req.getContextPath() + "/login.html");
        }
    }
}