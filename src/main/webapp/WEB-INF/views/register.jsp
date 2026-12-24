<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/common/head.jsp"/>
<div class="form-card">
    <h2>学生注册</h2>
    <%
    if (request.getAttribute("error") != null) {
    %>
        <div class="msg-error"><%= request.getAttribute("error") %></div>
    <%
    }
    %>
    <form action="<%= request.getContextPath() %>/auth/register" method="post">
        <div class="form-group">
            <label>账号（3-30 位字母、数字或下划线）</label>
            <input type="text" name="username" required autofocus>
        </div>
        <div class="form-group">
            <label>真实姓名</label>
            <input type="text" name="realName" required>
        </div>
        <div class="form-group">
            <label>密码（至少 6 位）</label>
            <input type="password" name="password" required>
        </div>
        <div class="form-group">
            <label>确认密码</label>
            <input type="password" name="confirm" required>
        </div>
        <button type="submit">注 册</button>
    </form>
    <div class="footnote" style="text-align:center; margin-top:16px;">
        已有账号？<a href="<%= request.getContextPath() %>/auth/login">返回登录</a>
    </div>
</div>
</body>
</html>
