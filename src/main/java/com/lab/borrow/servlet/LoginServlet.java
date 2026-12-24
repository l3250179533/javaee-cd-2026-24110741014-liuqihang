package com.lab.borrow.servlet;

import com.lab.borrow.dao.UserAccountDAO;
import com.lab.borrow.entity.UserAccount;
import com.lab.borrow.util.SecurityUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录控制器 /auth/login。
 * 校验：账号存在 且 SHA-256(输入密码) 与库中 password_hash 一致。
 */
@WebServlet("/auth/login")
public class LoginServlet extends HttpServlet {

    private final UserAccountDAO userDAO = new UserAccountDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "请输入账号和密码");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        UserAccount account = userDAO.findByUsername(username.trim());
        // 摘要比对：库中存的是 SHA-256 十六进制串，登录时对输入做同样摘要
        String inputHash = SecurityUtil.sha256Hex(password);
        if (account == null || !inputHash.equals(account.getPasswordHash())) {
            // 只记录账号，不记录密码
            System.out.println("[auth] 登录失败: " + username);
            req.setAttribute("error", "账号或密码不正确");
            // 回填账号，避免用户重新输入
            req.setAttribute("username", username.trim());
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession();
        session.setAttribute("currentUser", account);

        resp.sendRedirect(req.getContextPath()
                + (account.isAdmin() ? "/admin/items" : "/student/items"));
    }
}
