<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<jsp:include page="/WEB-INF/views/common/head.jsp"/>
<jsp:include page="/WEB-INF/views/common/nav.jsp"/>
<div class="page">
    <h3>申请借用：${item.itemName}</h3>

    <%
    if (request.getAttribute("error") != null) {
    %>
        <div class="msg-error"><%= request.getAttribute("error") %></div>
    <%
    }
    %>

    <table class="grid" style="width:auto; margin:0 auto 20px;">
        <tr>
            <th>设备编号</th><td>${item.itemNo}</td>
            <th>分类</th><td>${item.category}</td>
        </tr>
        <tr>
            <th>存放位置</th><td>${item.location}</td>
            <th>当前库存</th><td>${item.totalQty}</td>
        </tr>
        <tr>
            <th>说明</th><td colspan="3">${item.description}</td>
        </tr>
    </table>

    <div class="form-card" style="margin:0 auto;">
        <form action="<%= request.getContextPath() %>/student/borrow" method="post">
            <input type="hidden" name="itemId" value="${item.id}">
            <div class="form-group">
                <label>预计归还时间（单次最长 30 天）</label>
                <input type="datetime-local" name="planReturnTime" required>
            </div>
            <div class="form-group">
                <label>借用用途（必填，200 字以内）</label>
                <textarea name="purpose" maxlength="200" required
                          placeholder="例如：电子实训课波形观测作业"></textarea>
            </div>
            <button type="submit">提交申请</button>
            &nbsp;
            <a class="btn" style="background:#78909c;" href="<%= request.getContextPath() %>/student/items">取消</a>
        </form>
    </div>
</div>
<script>
    // 归还时间输入框限定可选区间：最早当前时间之后 1 分钟，最晚 30 天后，与后端校验保持一致
    (function () {
        var input = document.querySelector('input[name="planReturnTime"]');
        if (!input) { return; }
        function pad(n) { return n < 10 ? '0' + n : '' + n; }
        function toLocalValue(d) {
            return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
                + 'T' + pad(d.getHours()) + ':' + pad(d.getMinutes());
        }
        var now = new Date();
        input.min = toLocalValue(new Date(now.getTime() + 60 * 1000));
        input.max = toLocalValue(new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000));
    })();
</script>
</body>
</html>
