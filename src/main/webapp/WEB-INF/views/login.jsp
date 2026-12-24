<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/head.jsp"/>
<div class="form-card">
    <h2>设备借用系统 · 登录</h2>
    <%
    if (request.getAttribute("error") != null) {
    %>
        <div class="msg-error"><%= request.getAttribute("error") %></div>
    <%
    }
    if (request.getAttribute("success") != null) {
    %>
        <div class="msg-success"><%= request.getAttribute("success") %></div>
    <%
    }
    %>
    <form action="<%= request.getContextPath() %>/auth/login" method="post">
        <div class="form-group">
            <label>账号</label>
            <input type="text" name="username" value="<c:out value='${username}'/>" required autofocus>
        </div>
        <div class="form-group">
            <label>密码</label>
            <input type="password" name="password" required>
        </div>
        <button type="submit">登 录</button>
    </form>
    <div class="footnote" style="text-align:center; margin-top:16px;">
        没有账号？<a href="<%= request.getContextPath() %>/auth/register">学生注册</a>
        &nbsp;|&nbsp; 演示账号 admin / student，密码均为 123456
    </div>
</div>
</body>
</html>
