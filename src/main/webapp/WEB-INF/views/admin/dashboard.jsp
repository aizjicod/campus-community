<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Administration" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:if test="${not empty message}"><p class="status--up"><c:out value="${message}" /></p></c:if>
<c:if test="${not empty errorMessage}"><p class="status--down"><c:out value="${errorMessage}" /></p></c:if>
<c:set var="tab" value="${param.tab == 'users' or param.tab == 'categories' ? param.tab : 'reports'}" />

<h1>Administration</h1>
<p>
    <a href="${ctx}/admin?tab=reports">Reports</a> |
    <a href="${ctx}/admin?tab=users">Accounts</a> |
    <a href="${ctx}/admin?tab=categories">Categories</a>
</p>

<c:if test="${tab == 'reports'}">
    <h2>Reports</h2>
    <c:forEach var="report" items="${reports}">
        <div class="panel">
            <h2><a href="${ctx}/posts/view?id=${report.postId}"><c:out value="${report.postTitle}" /></a></h2>
            <p>Reason: <c:out value="${report.reason}" /></p>
            <p><c:out value="${report.description}" /></p>
            <p>Reported by: <c:out value="${report.reporterName}" /></p>
            <form action="${ctx}/admin/reports" method="post">
                <input type="hidden" name="reportId" value="${report.id}">
                <button type="submit" class="button" name="action" value="hide" onclick="return confirm('Hide this post from everyone?')">Hide Post</button>
                <button type="submit" class="button" name="action" value="dismiss">Dismiss</button>
            </form>
        </div>
        <br>
    </c:forEach>
    <c:if test="${empty reports}"><p>No reports are waiting.</p></c:if>
</c:if>

<c:if test="${tab == 'users'}">
    <h2>Accounts</h2>
    <c:forEach var="account" items="${users}">
        <div class="panel">
            <p><strong><c:out value="${account.username}" /></strong> (<c:out value="${account.email}" />)</p>
            <p>Role: ${account.role} | Status: ${account.status}</p>
            <c:if test="${account.id != sessionScope.currentUser.id}">
                <form action="${ctx}/admin/users" method="post">
                    <input type="hidden" name="userId" value="${account.id}">
                    <button type="submit" class="button" name="status" value="${account.status == 'ACTIVE' ? 'DISABLED' : 'ACTIVE'}">${account.status == 'ACTIVE' ? 'Disable' : 'Enable'}</button>
                </form>
            </c:if>
        </div>
        <br>
    </c:forEach>
</c:if>

<c:if test="${tab == 'categories'}">
    <h2>Categories</h2>
    <c:forEach var="category" items="${categories}">
        <form class="panel" action="${ctx}/admin/categories" method="post">
            <input type="hidden" name="id" value="${category.id}">
            <input type="text" name="name" aria-label="Name" value="<c:out value='${category.name}' />" maxlength="50" required>
            <input type="text" name="description" aria-label="Description" value="<c:out value='${category.description}' />" maxlength="255">
            <input type="number" name="sortOrder" aria-label="Order" value="${category.sortOrder}" required>
            <button type="submit" class="button" name="action" value="update">Save</button>
            <button type="submit" class="button" name="action" value="delete" onclick="return confirm('Delete this category?')">Delete</button>
        </form>
        <br>
    </c:forEach>

    <h2>Add Category</h2>
    <form class="panel" action="${ctx}/admin/categories" method="post">
        <input type="text" name="name" aria-label="Name" placeholder="Name" maxlength="50" required>
        <input type="text" name="description" aria-label="Description" placeholder="Description" maxlength="255">
        <input type="number" name="sortOrder" aria-label="Order" value="0" required>
        <button type="submit" class="button" name="action" value="add">Add</button>
    </form>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
