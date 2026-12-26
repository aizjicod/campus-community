<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="pageTitle" value="Profile" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>My Profile</h1>

<c:if test="${not empty errorMessage}">
    <p style="color: red;">
        <c:out value="${errorMessage}" />
    </p>
</c:if>

<section>
    <p>
        <strong>Nickname:</strong>
        <c:out value="${profileUser.nickname}" />
    </p>

    <p>
        <strong>Username:</strong>
        <c:out value="${profileUser.username}" />
    </p>

    <p>
        <strong>Email:</strong>
        <c:out value="${profileUser.email}" />
    </p>

    <p>
        <strong>Bio:</strong>
        <c:out value="${profileUser.bio}" default="No bio yet." />
    </p>
</section>

<p>
    <a href="${pageContext.request.contextPath}/profile/edit">
        Edit Profile
    </a>
</p>

<form action="${pageContext.request.contextPath}/auth/logout" method="post">

    <input type="hidden"
           name="csrfToken"
           value="<c:out value='${csrfToken}' />" />

    <button type="submit">Log out</button>
</form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>