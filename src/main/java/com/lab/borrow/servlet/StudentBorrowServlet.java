package com.lab.borrow.servlet;

import com.lab.borrow.dao.BorrowRecordDAO;
import com.lab.borrow.dao.EquipmentItemDAO;
import com.lab.borrow.entity.BorrowRecord;
import com.lab.borrow.entity.EquipmentItem;
import com.lab.borrow.entity.UserAccount;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 学生端 - 借用申请 /student/borrow。
 * GET：展示申请表单；POST：提交申请。
 * 业务规则：设备须在库有货、用途必填（<=200字）、归还时间在未来且不超过30天、
 * 同一设备存在未完结申请时禁止重复申请。
 */
@WebServlet("/student/borrow")
public class StudentBorrowServlet extends HttpServlet {

    /** 单次借用最长天数（业务规则）。 */
    private static final int MAX_BORROW_DAYS = 30;

    private final EquipmentItemDAO itemDAO = new EquipmentItemDAO();
    private final BorrowRecordDAO recordDAO = new BorrowRecordDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idStr = req.getParameter("itemId");
        if (idStr == null || !idStr.matches("\\d+")) {
            resp.sendRedirect(req.getContextPath() + "/student/items");
            return;
        }
        EquipmentItem item = itemDAO.findById(Integer.parseInt(idStr));
        if (item == null) {
            resp.sendRedirect(req.getContextPath() + "/student/items");
            return;
        }
        req.setAttribute("item", item);
        req.setAttribute("pageTitle", "申请借用");
        req.getRequestDispatcher("/WEB-INF/views/student/borrow-form.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession();
        UserAccount current = (UserAccount) session.getAttribute("currentUser");

        String itemIdStr = req.getParameter("itemId");
        String purpose = trim(req.getParameter("purpose"));
        String planReturnStr = req.getParameter("planReturnTime");

        // 1. 参数完整性
        if (itemIdStr == null || !itemIdStr.matches("\\d+")
                || planReturnStr == null || planReturnStr.isBlank()) {
            fail(req, resp, current, "参数不完整");
            return;
        }

        // 2. 设备存在且可借
        EquipmentItem item = itemDAO.findById(Integer.parseInt(itemIdStr));
        if (item == null || !item.isBorrowable()) {
            fail(req, resp, current, "该设备当前不可借用");
            return;
        }

        // 3. 用途必填且限长
        if (purpose.isEmpty()) {
            fail(req, resp, current, "请填写借用用途");
            return;
        }
        if (purpose.length() > 200) {
            fail(req, resp, current, "借用用途不能超过 200 字");
            return;
        }

        // 4. 归还时间：格式正确、在未来、不超过上限
        LocalDateTime planReturn;
        try {
            planReturn = LocalDateTime.parse(planReturnStr,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        } catch (Exception e) {
            fail(req, resp, current, "预计归还时间格式不正确");
            return;
        }
        if (!planReturn.isAfter(LocalDateTime.now())) {
            fail(req, resp, current, "预计归还时间必须晚于当前时间");
            return;
        }
        if (planReturn.isAfter(LocalDateTime.now().plusDays(MAX_BORROW_DAYS))) {
            fail(req, resp, current, "单次借用最长 " + MAX_BORROW_DAYS + " 天");
            return;
        }

        // 5. 重复申请校验：同一设备有未完结申请则拒绝
        if (recordDAO.countActiveByApplicantAndItem(current.getId(), item.getId()) > 0) {
            fail(req, resp, current, "你在该设备上已有未完结的借用申请，请先完成或等待审核");
            return;
        }

        BorrowRecord record = new BorrowRecord();
        record.setApplicantId(current.getId());
        record.setItemId(item.getId());
        record.setPurpose(purpose);
        record.setPlanReturnTime(planReturn);

        if (recordDAO.insert(record) > 0) {
            resp.sendRedirect(req.getContextPath()
                    + "/student/records?msg=" + java.net.URLEncoder.encode("申请已提交，等待管理员审核", "UTF-8"));
        } else {
            fail(req, resp, current, "提交失败，请稍后重试");
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /** 校验失败：回到申请表单并携带错误信息。 */
    private void fail(HttpServletRequest req, HttpServletResponse resp,
                      UserAccount current, String message)
            throws ServletException, IOException {
        req.setAttribute("error", message);
        if (current != null) {
            doGet(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
        }
    }
}
