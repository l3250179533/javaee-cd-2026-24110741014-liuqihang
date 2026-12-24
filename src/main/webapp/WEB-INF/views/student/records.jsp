<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/head.jsp"/>
<jsp:include page="/WEB-INF/views/common/nav.jsp"/>
<div class="page">
    <h3>我的借用申请</h3>

    <%-- 提示信息转义输出，避免地址栏参数造成脚本注入 --%>
    <c:if test="${not empty param.msg}">
        <div class="msg-success"><c:out value="${param.msg}"/></div>
    </c:if>

    <table class="grid">
        <thead>
        <tr>
            <th>设备编号</th>
            <th>设备名称</th>
            <th>借用用途</th>
            <th>申请时间</th>
            <th>预计归还</th>
            <th>实际归还</th>
            <th>状态</th>
            <th>审批意见</th>
        </tr>
        </thead>
        <tbody>
        <c:if test="${empty records}">
            <tr><td colspan="8" class="empty">还没有借用记录，去<a href="<%= request.getContextPath() %>/student/items">设备浏览</a>提交申请吧</td></tr>
        </c:if>
        <c:forEach items="${records}" var="record">
            <tr>
                <td><c:out value="${record.itemNo}"/></td>
                <td><c:out value="${record.itemName}"/></td>
                <td><c:out value="${record.purpose}"/></td>
                <td>${record.applyTimeText}</td>
                <td>${record.planReturnTimeText}</td>
                <td>${record.actualReturnTimeText}</td>
                <td>
                    <c:choose>
                        <c:when test="${record.recordStatus == 'WAITING'}">
                            <span class="tag tag-idle">${record.statusText}</span>
                        </c:when>
                        <c:when test="${record.recordStatus == 'PASSED'}">
                            <span class="tag tag-ok">${record.statusText}</span>
                        </c:when>
                        <c:when test="${record.recordStatus == 'DENIED'}">
                            <span class="tag tag-danger">${record.statusText}</span>
                        </c:when>
                        <c:when test="${record.recordStatus == 'FINISHED'}">
                            <span class="tag tag-ok">${record.statusText}</span>
                        </c:when>
                        <c:otherwise>
                            <span class="tag tag-warn">${record.statusText}</span>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td><c:out value="${record.auditComment}"/></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>
