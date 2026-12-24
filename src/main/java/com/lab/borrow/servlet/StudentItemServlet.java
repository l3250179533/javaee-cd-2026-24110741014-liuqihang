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
 * 学生端 - 设备浏览 /student/items。
 * 支持按分类筛选（category 参数，all 表示全部）。
 */
@WebServlet("/student/items")
public class StudentItemServlet extends HttpServlet {

    private final EquipmentItemDAO itemDAO = new EquipmentItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String category = req.getParameter("category");
        if (category == null || category.isBlank()) {
            category = "all";
        }

        List<EquipmentItem> items = itemDAO.findAll(category);
        List<String> categories = itemDAO.listCategories();

        req.setAttribute("items", items);
        req.setAttribute("categories", categories);
        req.setAttribute("selectedCategory", category);
        req.setAttribute("pageTitle", "设备浏览");
        req.getRequestDispatcher("/WEB-INF/views/student/items.jsp").forward(req, resp);
    }
}
