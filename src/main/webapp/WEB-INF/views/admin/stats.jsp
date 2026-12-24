<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/head.jsp"/>
<jsp:include page="/WEB-INF/views/common/nav.jsp"/>
<div class="page">
    <h3>借用统计</h3>

    <%-- 汇总看板 --%>
    <div class="stat-row">
        <div class="stat-card">
            <div class="num">${inStockKinds}</div>
            <div class="label">在库可借设备种类</div>
        </div>
        <div class="stat-card">
            <div class="num">${waitingCount}</div>
            <div class="label">待审核申请数</div>
        </div>
        <div class="stat-card">
            <div class="num">${statusCount['LATE']}</div>
            <div class="label">逾期未还记录</div>
        </div>
        <div class="stat-card">
            <div class="num">${emptyStockKinds}</div>
            <div class="label">零库存设备种类</div>
        </div>
        <div class="stat-card">
            <div class="num">${fixingKinds}</div>
            <div class="label">维修中设备种类</div>
        </div>
    </div>

    <%-- 按分类聚合 --%>
    <h3 style="font-size:15px;">按设备分类统计</h3>
    <table class="grid" style="width:auto;">
        <thead>
        <tr>
            <th>分类</th>
            <th>设备种类数</th>
            <th>库存总量</th>
        </tr>
        </thead>
        <tbody>
        <c:if test="${empty categoryStats}">
            <tr><td colspan="3" class="empty">暂无设备数据</td></tr>
        </c:if>
        <c:forEach items="${categoryStats}" var="row">
            <tr>
                <td>${row.label}</td>
                <td>${row.metricA}</td>
                <td>${row.metricB}</td>
            </tr>
        </c:forEach>
        </tbody>
    </table>

    <br>

    <%-- 按状态聚合 --%>
    <h3 style="font-size:15px;">按借用记录状态统计</h3>
    <table class="grid" style="width:auto;">
        <thead>
        <tr>
            <th>记录状态</th>
            <th>记录数</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${statusOrder}" var="pair">
            <tr>
                <td>${pair[1]}</td>
                <td>
                    <c:set var="cnt" value="${statusCount[pair[0]]}"/>
                    <c:choose>
                        <c:when test="${empty cnt}">0</c:when>
                        <c:otherwise>${cnt}</c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>

    <p class="footnote">
        统计口径：页面每次打开时先把已过预计归还时间的 PASSED 记录批量置为 LATE，再执行 GROUP BY 聚合。
    </p>
</div>
</body>
</html>
