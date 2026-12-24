<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- 入口页：直接重定向到登录控制器 --%>
<% response.sendRedirect(request.getContextPath() + "/auth/login"); %>
