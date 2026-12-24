package com.lab.borrow.servlet;

import com.lab.borrow.dao.BorrowRecordDAO;
import com.lab.borrow.dao.EquipmentItemDAO;
import com.lab.borrow.entity.BorrowRecord;
import com.lab.borrow.entity.EquipmentItem;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 管理端 - 借用审批 /admin/audits。
 * GET：list（全部）/ waiting（待审核）/ late（逾期）视图；
 * POST：pass（通过）/ deny（驳回）/ finish（确认归还），均携带审批意见或理由。
 * 业务联动：通过 -> 库存-1（减到 0 置 LENT）；归还 -> 库存+1（LENT 恢复 IN_STOCK）。
 */
@WebServlet("/admin/audits")
public class AuditServlet extends HttpServlet {

    private final BorrowRecordDAO recordDAO = new BorrowRecordDAO();
    private final EquipmentItemDAO itemDAO = new EquipmentItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String view = req.getParameter("view");
        if (view == null) {
            view = "waiting";
        }

        // 先批量逾期标记，保证状态实时
        recordDAO.markLate();

        List<BorrowRecord> records;
        switch (view) {
            case "all":
                records = recordDAO.findAll();
                break;
            case "late":
                records = recordDAO.findByStatus("LATE");
                break;
            default:
                view = "waiting";
                records = recordDAO.findByStatus("WAITING");
        }
        req.setAttribute("records", records);
        req.setAttribute("view", view);
        req.setAttribute("pageTitle", "借用审批");
        req.getRequestDispatcher("/WEB-INF/views/admin/audits.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");
        if (idStr == null || !idStr.matches("\\d+")) {
            back(req, resp, "参数错误");
            return;
        }
        Integer id = Integer.parseInt(idStr);
        BorrowRecord record = recordDAO.findById(id);

        if (record == null) {
            back(req, resp, "借用记录不存在");
            return;
        }

        switch (action == null ? "" : action) {
            case "pass":
                pass(req, resp, record);
                break;
            case "deny":
                deny(req, resp, record);
                break;
            case "finish":
                finish(req, resp, record);
                break;
            default:
                back(req, resp, "未知操作");
        }
    }

    /** 通过申请：须处于 WAITING；写审批意见；库存-1，减到 0 置 LENT。 */
    private void pass(HttpServletRequest req, HttpServletResponse resp, BorrowRecord record)
            throws IOException {
        if (!"WAITING".equals(record.getRecordStatus())) {
            back(req, resp, "该申请不在待审核状态，不能重复审批");
            return;
        }
        String comment = trim(req.getParameter("comment"));
        if (comment.isEmpty()) {
            comment = "同意借用";
        }

        recordDAO.updateAudit(record.getId(), "PASSED", comment);

        EquipmentItem item = itemDAO.findById(record.getItemId());
        if (item != null) {
            int rest = item.getTotalQty() - 1;
            item.setTotalQty(Math.max(0, rest));
            if (rest <= 0) {
                item.setItemStatus("LENT");
            }
            itemDAO.update(item);
        }
        back(req, resp, "已通过申请 #" + record.getId());
    }

    /** 驳回申请：须处于 WAITING；驳回理由必填并写入审批意见。 */
    private void deny(HttpServletRequest req, HttpServletResponse resp, BorrowRecord record)
            throws IOException {
        if (!"WAITING".equals(record.getRecordStatus())) {
            back(req, resp, "该申请不在待审核状态，不能重复审批");
            return;
        }
        String comment = trim(req.getParameter("comment"));
        if (comment.isEmpty()) {
            back(req, resp, "驳回时必须填写理由");
            return;
        }
        recordDAO.updateAudit(record.getId(), "DENIED", comment);
        back(req, resp, "已驳回申请 #" + record.getId());
    }

    /** 确认归还：PASSED / LATE 均可；库存+1，LENT 恢复 IN_STOCK。 */
    private void finish(HttpServletRequest req, HttpServletResponse resp, BorrowRecord record)
            throws IOException {
        if (!record.isReturnable()) {
            back(req, resp, "该记录当前状态不能确认归还");
            return;
        }
        recordDAO.markFinished(record.getId());

        EquipmentItem item = itemDAO.findById(record.getItemId());
        if (item != null) {
            item.setTotalQty(item.getTotalQty() + 1);
            if ("LENT".equals(item.getItemStatus())) {
                item.setItemStatus("IN_STOCK");
            }
            itemDAO.update(item);
        }
        back(req, resp, "已确认归还 #" + record.getId());
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /** 操作完成后回到来源视图并携带提示信息。 */
    private void back(HttpServletRequest req, HttpServletResponse resp, String message)
            throws IOException {
        String view = req.getParameter("view");
        if (view == null || view.isBlank()) {
            view = "waiting";
        }
        resp.sendRedirect(req.getContextPath() + "/admin/audits?view=" + view
                + "&msg=" + URLEncoder.encode(message, "UTF-8"));
    }
}
