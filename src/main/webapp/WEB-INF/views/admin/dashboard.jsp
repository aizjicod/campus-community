
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="pageTitle" value="Administration" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Administration Dashboard</h1>

<p>
    Welcome, <c:out value="${sessionScope.currentUser.nickname}" />.
</p>

<p>Select a section to manage the Campus Community platform.</p>

<section>
    <h2>User Management</h2>

    <p>View registered users and enable or disable accounts.</p>

    <a href="${pageContext.request.contextPath}/admin/users">
        Manage Users
    </a>
</section>

<hr />

<section>
    <h2>Report Management</h2>

    <p>Review and process reports submitted by users.</p>

    <a href="${pageContext.request.contextPath}/admin/reports">
        Manage Reports
    </a>
</section>

<hr />

<section>
    <h2>Category Management</h2>

    <p>Create, update and manage community categories.</p>

    <a href="${pageContext.request.contextPath}/admin/categories">
        Manage Categories
    </a>
</section>

<hr />

<p>
    <a href="${pageContext.request.contextPath}/">
        Back to Home
    </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
