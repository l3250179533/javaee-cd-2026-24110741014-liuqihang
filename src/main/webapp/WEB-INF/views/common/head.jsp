<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- 公共页头：每个视图页开头 include 本文件（标题通过 pageTitle 属性传入） --%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= request.getAttribute("pageTitle") == null ? "实验室设备借用系统" : request.getAttribute("pageTitle") %> - 校园实验室设备借用管理系统</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
