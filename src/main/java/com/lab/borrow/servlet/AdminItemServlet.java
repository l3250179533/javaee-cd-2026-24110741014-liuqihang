package com.lab.borrow.servlet;

import com.lab.borrow.dao.EquipmentItemDAO;
import com.lab.borrow.entity.EquipmentItem;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 管理端 - 设备管理 /admin/items。
 * GET：list（默认）/ add / edit 展示；POST：save（新增或修改）/ delete。
 * 变更类操作全部走 POST，避免 GET 链接误触发。
 */
@WebServlet("/admin/items")
public class AdminItemServlet extends HttpServlet {

    private final EquipmentItemDAO itemDAO = new EquipmentItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "add": {
                req.setAttribute("pageTitle", "新增设备");
                req.getRequestDispatcher("/WEB-INF/views/admin/item-form.jsp").forward(req, resp);
                break;
            }
            case "edit": {
                String idStr = req.getParameter("id");
                if (idStr == null || !idStr.matches("\\d+")) {
                    resp.sendRedirect(req.getContextPath() + "/admin/items");
                    return;
                }
                EquipmentItem item = itemDAO.findById(Integer.parseInt(idStr));
                if (item == null) {
                    resp.sendRedirect(req.getContextPath() + "/admin/items");
                    return;
                }
                req.setAttribute("item", item);
                req.setAttribute("pageTitle", "编辑设备");
                req.getRequestDispatcher("/WEB-INF/views/admin/item-form.jsp").forward(req, resp);
                break;
            }
            default: {
                List<EquipmentItem> items = itemDAO.findAll();
                req.setAttribute("items", items);
                req.setAttribute("pageTitle", "设备管理");
                req.getRequestDispatcher("/WEB-INF/views/admin/items.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            delete(req, resp);
            return;
        }
        save(req, resp);
    }

    /** 新增或保存设备，含字段校验。 */
    private void save(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String itemNo = trim(req.getParameter("itemNo"));
        String itemName = trim(req.getParameter("itemName"));
        String category = trim(req.getParameter("category"));
        String location = trim(req.getParameter("location"));
        String status = req.getParameter("itemStatus");
        String description = trim(req.getParameter("description"));

        if (itemNo.isEmpty() || itemName.isEmpty() || category.isEmpty() || location.isEmpty()) {
            req.setAttribute("error", "编号、名称、分类、存放位置均为必填");
            keepForm(req, resp, itemNo, itemName, category, location, status, description);
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(req.getParameter("totalQty"));
        } catch (NumberFormatException e) {
            qty = -1;
        }
        if (qty < 0) {
            req.setAttribute("error", "库存数量须为非负整数");
            keepForm(req, resp, itemNo, itemName, category, location, status, description);
            return;
        }
        if (!"IN_STOCK".equals(status) && !"LENT".equals(status) && !"FIXING".equals(status)) {
            status = "IN_STOCK";
        }

        EquipmentItem item = new EquipmentItem();
        item.setItemNo(itemNo);
        item.setItemName(itemName);
        item.setCategory(category);
        item.setLocation(location);
        item.setTotalQty(qty);
        item.setItemStatus(status);
        item.setDescription(description);

        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.isBlank()) {
            item.setId(Integer.parseInt(idStr));
            itemDAO.update(item);
        } else {
            itemDAO.insert(item);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/items");
    }

    /** 删除设备；有关联借用记录时外键约束导致失败，给出提示。 */
    private void delete(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String idStr = req.getParameter("id");
        if (idStr == null || !idStr.matches("\\d+")) {
            resp.sendRedirect(req.getContextPath() + "/admin/items");
            return;
        }
        int rows = itemDAO.delete(Integer.parseInt(idStr));
        if (rows == 0) {
            // 删除失败：存在借用记录引用该设备
            resp.sendRedirect(req.getContextPath()
                    + "/admin/items?msg=" + java.net.URLEncoder.encode(
                    "删除失败：该设备存在借用记录，不能直接删除", "UTF-8"));
        } else {
            resp.sendRedirect(req.getContextPath() + "/admin/items");
        }
    }

    /** 校验失败时回填表单。 */
    private void keepForm(HttpServletRequest req, HttpServletResponse resp,
                          String itemNo, String itemName, String category,
                          String location, String status, String description)
            throws ServletException, IOException {
        EquipmentItem draft = new EquipmentItem();
        draft.setItemNo(itemNo);
        draft.setItemName(itemName);
        draft.setCategory(category);
        draft.setLocation(location);
        draft.setItemStatus(status);
        draft.setDescription(description);
        req.setAttribute("item", draft);
        req.setAttribute("pageTitle", "设备表单");
        req.getRequestDispatcher("/WEB-INF/views/admin/item-form.jsp").forward(req, resp);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
