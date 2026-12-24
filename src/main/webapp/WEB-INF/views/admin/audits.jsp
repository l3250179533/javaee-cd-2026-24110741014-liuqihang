<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/head.jsp"/>
<jsp:include page="/WEB-INF/views/common/nav.jsp"/>
<div class="page">
    <h3>借用审批</h3>

    <%
    String msg = request.getParameter("msg");
    if (msg != null && !msg.isEmpty()) {
    %>
        <div class="msg-success"><%= msg %></div>
    <%
    }
    %>

    <%-- 视图切换 --%>
    <div class="filter-bar">
        <a class="btn btn-sm ${view == 'waiting' ? '' : 'btn-disabled'}"
           href="<%= request.getContextPath() %>/admin/audits?view=waiting">待审核</a>
        <a class="btn btn-sm ${view == 'late' ? 'btn-warn' : 'btn-disabled'}"
           href="<%= request.getContextPath() %>/admin/audits?view=late">逾期</a>
        <a class="btn btn-sm ${view == 'all' ? 'btn-warn' : 'btn-disabled'}"
           style="${view == 'all' ? '' : 'background:#78909c;'}"
           href="<%= request.getContextPath() %>/admin/audits?view=all">全部记录</a>
    </div>

    <table class="grid">
        <thead>
        <tr>
            <th>#</th>
            <th>申请人</th>
            <th>设备</th>
            <th>借用用途</th>
            <th>申请时间</th>
            <th>预计归还</th>
            <th>状态</th>
            <th style="min-width:260px;">审批操作 / 意见</th>
        </tr>
        </thead>
        <tbody>
        <c:if test="${empty records}">
            <tr><td colspan="8" class="empty">当前视图没有记录</td></tr>
        </c:if>
        <c:forEach items="${records}" var="record">
            <tr>
                <td>${record.id}</td>
                <td>${record.applicantName}（${record.applicantNo}）</td>
                <td>${record.itemName}<br><small>${record.itemNo}</small></td>
                <td>${record.purpose}</td>
                <td>${record.applyTimeText}</td>
                <td>${record.planReturnTimeText}</td>
                <td>
                    <c:choose>
                        <c:when test="${record.recordStatus == 'WAITING'}"><span class="tag tag-idle">${record.statusText}</span></c:when>
                        <c:when test="${record.recordStatus == 'PASSED'}"><span class="tag tag-ok">${record.statusText}</span></c:when>
                        <c:when test="${record.recordStatus == 'DENIED'}"><span class="tag tag-danger">${record.statusText}</span></c:when>
                        <c:when test="${record.recordStatus == 'FINISHED'}"><span class="tag tag-ok">${record.statusText}</span></c:when>
                        <c:otherwise><span class="tag tag-warn">${record.statusText}</span></c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:if test="${record.recordStatus == 'WAITING'}">
                        <%-- 待审核：填写审批意见后通过或驳回 --%>
                        <form method="post" action="<%= request.getContextPath() %>/admin/audits" class="inline-form">
                            <input type="hidden" name="id" value="${record.id}">
                            <input type="hidden" name="view" value="${view}">
                            <input type="text" name="comment" placeholder="审批意见" maxlength="200">
                            <button type="submit" name="action" value="pass" class="btn btn-sm">通过</button>
                            <button type="submit" name="action" value="deny" class="btn btn-sm btn-danger">驳回</button>
                        </form>
                    </c:if>
                    <c:if test="${record.isReturnable()}">
                        <%-- 已通过/逾期：确认归还 --%>
                        <form method="post" action="<%= request.getContextPath() %>/admin/audits" class="inline-form">
                            <input type="hidden" name="id" value="${record.id}">
                            <input type="hidden" name="view" value="${view}">
                            <input type="hidden" name="action" value="finish">
                            <button type="submit" class="btn btn-sm btn-warn"
                                    onclick="return confirm('确认设备已归还？');">确认归还</button>
                        </form>
                    </c:if>
                    <c:if test="${record.recordStatus == 'DENIED' || record.recordStatus == 'FINISHED'}">
                        <small>意见：${empty record.auditComment ? '—' : record.auditComment}</small>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>
