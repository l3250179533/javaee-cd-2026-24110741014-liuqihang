<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.lab.borrow.entity.UserAccount" %>
<%-- 登录后公共框架：顶部横幅 + 按角色渲染的导航条 --%>
<%
UserAccount currentUser = (UserAccount) session.getAttribute("currentUser");
String ctx = request.getContextPath();
%>
<div class="topbar">
    <span class="brand">校园实验室设备借用管理系统</span>
    <span class="who">
        <%= currentUser.getRealName() %>（<%= currentUser.getRoleText() %>）
        <a href="<%= ctx %>/auth/logout">退出</a>
    </span>
</div>
<% if (currentUser.isAdmin()) { %>
<div class="navbar">
    <a href="<%= ctx %>/admin/items">设备管理</a>
    <a href="<%= ctx %>/admin/audits">借用审批</a>
    <a href="<%= ctx %>/admin/stats">借用统计</a>
</div>
<% } else { %>
<div class="navbar">
    <a href="<%= ctx %>/student/items">设备浏览</a>
    <a href="<%= ctx %>/student/records">我的申请</a>
</div>
<% } %>
