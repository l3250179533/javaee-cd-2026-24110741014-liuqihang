<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/head.jsp"/>
<jsp:include page="/WEB-INF/views/common/nav.jsp"/>
<div class="page">
    <h3>设备浏览</h3>

    <%-- 分类筛选：选择后 JS 自动提交 --%>
    <div class="filter-bar">
        <form method="get" id="filterForm" style="display:inline;">
            <label>设备分类</label>
            <select name="category" onchange="document.getElementById('filterForm').submit();">
                <option value="all" ${selectedCategory == 'all' ? 'selected' : ''}>全部分类</option>
                <c:forEach items="${categories}" var="cat">
                    <option value="<c:out value='${cat}'/>" ${selectedCategory == cat ? 'selected' : ''}><c:out value="${cat}"/></option>
                </c:forEach>
            </select>
        </form>
    </div>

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
            <tr><td colspan="8" class="empty">没有符合条件的设备</td></tr>
        </c:if>
        <c:forEach items="${items}" var="item">
            <tr>
                <td><c:out value="${item.itemNo}"/></td>
                <td><c:out value="${item.itemName}"/></td>
                <td><c:out value="${item.category}"/></td>
                <td><c:out value="${item.location}"/></td>
                <td>${item.totalQty}</td>
                <td>
                    <c:choose>
                        <c:when test="${item.itemStatus == 'IN_STOCK'}">
                            <span class="tag tag-ok">${item.statusText}</span>
                        </c:when>
                        <c:when test="${item.itemStatus == 'LENT'}">
                            <span class="tag tag-warn">${item.statusText}</span>
                        </c:when>
                        <c:otherwise>
                            <span class="tag tag-danger">${item.statusText}</span>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td><c:out value="${item.description}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${item.borrowable}">
                            <a class="btn btn-sm" href="<%= request.getContextPath() %>/student/borrow?itemId=${item.id}">申请借用</a>
                        </c:when>
                        <c:otherwise>
                            <span class="btn btn-sm btn-disabled">暂不可借</span>
                        </c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>
