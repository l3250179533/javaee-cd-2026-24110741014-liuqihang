package com.lab.borrow.filter;

import com.lab.borrow.entity.UserAccount;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 认证与授权过滤器。
 * 拦截 /student/* 与 /admin/*：
 * 1. 未登录 -> 重定向登录页；
 * 2. 已登录但角色不匹配 -> 重定向到本人对应的首页，防止横向越权。
 */
@WebFilter({"/student/*", "/admin/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        UserAccount current = (session == null) ? null
                : (UserAccount) session.getAttribute("currentUser");

        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String uri = req.getRequestURI();
        if (uri.contains("/admin/") && !current.isAdmin()) {
            // 学生访问管理端 -> 回学生首页
            resp.sendRedirect(req.getContextPath() + "/student/items");
            return;
        }
        if (uri.contains("/student/") && current.isAdmin()) {
            // 管理员访问学生端 -> 回管理端首页
            resp.sendRedirect(req.getContextPath() + "/admin/items");
            return;
        }

        chain.doFilter(request, response);
    }
}
