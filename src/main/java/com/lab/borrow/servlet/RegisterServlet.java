package com.lab.borrow.servlet;

import com.lab.borrow.dao.UserAccountDAO;
import com.lab.borrow.entity.UserAccount;
import com.lab.borrow.util.SecurityUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 注册控制器 /auth/register。
 * 自注册账号固定为学生角色；密码摘要后入库，不落明文。
 */
@WebServlet("/auth/register")
public class RegisterServlet extends HttpServlet {

    private final UserAccountDAO userDAO = new UserAccountDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String username = trim(req.getParameter("username"));
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");
        String realName = trim(req.getParameter("realName"));

        // 1. 非空校验
        if (username.isEmpty() || password == null || password.isEmpty() || realName.isEmpty()) {
            reject(req, resp, "所有字段均为必填");
            return;
        }
        // 2. 账号格式：3~30 位字母数字下划线
        if (!username.matches("\\w{3,30}")) {
            reject(req, resp, "账号须为 3-30 位字母、数字或下划线");
            return;
        }
        // 3. 密码长度
        if (password.length() < 6) {
            reject(req, resp, "密码长度至少 6 位");
            return;
        }
        // 4. 两次输入一致
        if (!password.equals(confirm)) {
            reject(req, resp, "两次输入的密码不一致");
            return;
        }
        // 5. 账号唯一
        if (userDAO.findByUsername(username) != null) {
            reject(req, resp, "该账号已被注册");
            return;
        }

        UserAccount account = new UserAccount();
        account.setUsername(username);
        account.setPasswordHash(SecurityUtil.sha256Hex(password));
        account.setRealName(realName);

        if (userDAO.insert(account) > 0) {
            req.setAttribute("success", "注册成功，请使用新账号登录");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        } else {
            reject(req, resp, "注册失败，请稍后重试");
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private void reject(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("error", message);
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }
}
