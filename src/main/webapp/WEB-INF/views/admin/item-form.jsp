<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/head.jsp"/>
<jsp:include page="/WEB-INF/views/common/nav.jsp"/>
<div class="page">
    <h3>${empty item.id ? '新增设备' : '编辑设备'}</h3>

    <%
    if (request.getAttribute("error") != null) {
    %>
        <div class="msg-error"><%= request.getAttribute("error") %></div>
    <%
    }
    %>

    <div class="form-card" style="width:520px; margin:0 auto;">
        <form action="<%= request.getContextPath() %>/admin/items" method="post">
            <input type="hidden" name="action" value="save">
            <c:if test="${not empty item.id}">
                <input type="hidden" name="id" value="${item.id}">
            </c:if>
            <div class="form-group">
                <label>设备编号（唯一，如 LB-A-010）</label>
                <input type="text" name="itemNo" value="${item.itemNo}" required>
            </div>
            <div class="form-group">
                <label>设备名称</label>
                <input type="text" name="itemName" value="${item.itemName}" required>
            </div>
            <div class="form-group">
                <label>设备分类</label>
                <input type="text" name="category" value="${item.category}" list="categoryList" required
                       placeholder="电子仪器 / 计算机 / 多媒体 / 机械工具">
                <datalist id="categoryList">
                    <option value="电子仪器"></option>
                    <option value="计算机"></option>
                    <option value="多媒体"></option>
                    <option value="机械工具"></option>
                </datalist>
            </div>
            <div class="form-group">
                <label>存放位置</label>
                <input type="text" name="location" value="${item.location}" required
                       placeholder="如：实验楼A区301">
            </div>
            <div class="form-group">
                <label>库存数量</label>
                <input type="text" name="totalQty" value="${empty item.totalQty ? 1 : item.totalQty}" required>
            </div>
            <div class="form-group">
                <label>状态</label>
                <select name="itemStatus">
                    <option value="IN_STOCK" ${item.itemStatus == 'IN_STOCK' ? 'selected' : ''}>在库可借</option>
                    <option value="LENT" ${item.itemStatus == 'LENT' ? 'selected' : ''}>已全部借出</option>
                    <option value="FIXING" ${item.itemStatus == 'FIXING' ? 'selected' : ''}>维修中</option>
                </select>
            </div>
            <div class="form-group">
                <label>说明</label>
                <textarea name="description" maxlength="500">${item.description}</textarea>
            </div>
            <button type="submit">保 存</button>
            &nbsp;
            <a class="btn" style="background:#78909c;" href="<%= request.getContextPath() %>/admin/items">取消</a>
        </form>
    </div>
</div>
</body>
</html>
