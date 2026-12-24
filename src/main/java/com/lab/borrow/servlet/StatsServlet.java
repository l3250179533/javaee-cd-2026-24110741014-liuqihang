package com.lab.borrow.servlet;

import com.lab.borrow.dao.BorrowRecordDAO;
import com.lab.borrow.dao.EquipmentItemDAO;
import com.lab.borrow.entity.StatItem;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端 - 借用统计 /admin/stats（课程设计新增功能）。
 * 三个看板数字（在库种类 / 待审核 / 逾期）+ 两张聚合表：
 * 1. 按设备分类：种类数、库存总量；
 * 2. 按记录状态：各状态记录数。
 */
@WebServlet("/admin/stats")
public class StatsServlet extends HttpServlet {

    private final EquipmentItemDAO itemDAO = new EquipmentItemDAO();
    private final BorrowRecordDAO recordDAO = new BorrowRecordDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 实时刷新逾期状态后再统计
        recordDAO.markLate();

        List<StatItem> categoryStats = itemDAO.statByCategory();
        List<StatItem> statusStats = recordDAO.statByStatus();

        // 把状态聚合结果转成 状态码 -> 数量 的映射，便于页面按状态顺序展示
        Map<String, Integer> statusCount = new HashMap<>();
        for (StatItem row : statusStats) {
            statusCount.put(row.getLabel(), row.getMetricA());
        }

        String[][] statusOrder = {
                {"WAITING", "待审核"},
                {"PASSED", "已通过"},
                {"DENIED", "已驳回"},
                {"FINISHED", "已归还"},
                {"LATE", "逾期未还"}
        };

        req.setAttribute("categoryStats", categoryStats);
        req.setAttribute("statusCount", statusCount);
        req.setAttribute("statusOrder", statusOrder);
        req.setAttribute("inStockKinds", itemDAO.countInStock());
        req.setAttribute("emptyStockKinds", itemDAO.countEmptyStock());
        req.setAttribute("fixingKinds", itemDAO.countByStatus("FIXING"));
        req.setAttribute("waitingCount", recordDAO.countWaiting());
        req.setAttribute("pageTitle", "借用统计");
        req.getRequestDispatcher("/WEB-INF/views/admin/stats.jsp").forward(req, resp);
    }
}
