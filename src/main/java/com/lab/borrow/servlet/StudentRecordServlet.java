package com.lab.borrow.servlet;

import com.lab.borrow.dao.BorrowRecordDAO;
import com.lab.borrow.entity.BorrowRecord;
import com.lab.borrow.entity.UserAccount;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 学生端 - 我的申请 /student/records。
 * 每次访问先把已过期的 PASSED 记录批量置为 LATE，再查询本人记录。
 */
@WebServlet("/student/records")
public class StudentRecordServlet extends HttpServlet {

    private final BorrowRecordDAO recordDAO = new BorrowRecordDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        UserAccount current = (UserAccount) session.getAttribute("currentUser");

        recordDAO.markLate();

        List<BorrowRecord> records = recordDAO.findByApplicant(current.getId());
        req.setAttribute("records", records);
        req.setAttribute("pageTitle", "我的申请");
        req.getRequestDispatcher("/WEB-INF/views/student/records.jsp").forward(req, resp);
    }
}
