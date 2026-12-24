<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/head.jsp"/>
<jsp:include page="/WEB-INF/views/common/nav.jsp"/>
<div class="page">
    <h3>设备管理</h3>

    <%
    String msg = request.getParameter("msg");
    if (msg != null && !msg.isEmpty()) {
    %>
        <div class="msg-error"><%= msg %></div>
    <%
    }
    %>

    <p>
        <a class="btn" href="<%= request.getContextPath() %>/admin/items?action=add">+ 新增设备</a>
    </p>

    <table class="grid">
        <thead>
        <tr>
            <th>编号</th>
            <th>名称</th>
            <th>分类</th>
            <th>存放位置</th>
            <th>库存</th>
            <th>状态</th>
            <th>说明</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:if test="${empty items}">
            <tr><td colspan="8" class="empty">暂无设备，请先新增</td></tr>
        </c:if>
        <c:forEach items="${items}" var="item">
            <tr>
                <td>${item.itemNo}</td>
                <td>${item.itemName}</td>
                <td>${item.category}</td>
                <td>${item.location}</td>
                <td>${item.totalQty}</td>
                <td>
                    <c:choose>
                        <c:when test="${item.itemStatus == 'IN_STOCK'}"><span class="tag tag-ok">${item.statusText}</span></c:when>
                        <c:when test="${item.itemStatus == 'LENT'}"><span class="tag tag-warn">${item.statusText}</span></c:when>
                        <c:otherwise><span class="tag tag-danger">${item.statusText}</span></c:otherwise>
                    </c:choose>
                </td>
                <td>${item.description}</td>
                <td>
                    <a class="btn btn-sm" href="<%= request.getContextPath() %>/admin/items?action=edit&id=${item.id}">编辑</a>
                    <%-- 删除为变更操作，用 POST 表单 --%>
                    <form method="post" action="<%= request.getContextPath() %>/admin/items"
                          style="display:inline;" onsubmit="return confirm('确认删除设备 ${item.itemNo} 吗？');">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${item.id}">
                        <button type="submit" class="btn btn-sm btn-danger">删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>
