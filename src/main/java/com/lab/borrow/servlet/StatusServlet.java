package com.lab.borrow.servlet;

import com.lab.borrow.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 运行状态自检端点 /status。
 * 部署后可用浏览器或 curl 直接验证应用与数据库连通性。
 */
@WebServlet("/status")
public class StatusServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("app: UP");
        out.println("time: " + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        try (Connection conn = DBUtil.getConnection()) {
            out.println("db: UP");
        } catch (Exception e) {
            resp.setStatus(500);
            out.println("db: DOWN - " + e.getMessage());
        }
    }
}
