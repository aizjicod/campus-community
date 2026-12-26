<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Log in" />
<c:set var="authPage" value="true" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<link rel="stylesheet" href="${ctx}/assets/css/auth.css">

<section class="auth">
    <%@ include file="/WEB-INF/views/auth/showcase.jspf" %>

    <div class="auth__form">
        <h1>Welcome back</h1>
        <c:if test="${not empty errorMessage}">
            <p role="alert" style="color: red;">
                <c:out value="${errorMessage}"/>
            </p>
        </c:if>
        <p class="auth__intro">Log in to see what is new on campus.</p>

        <form action="${ctx}/auth/login" method="post">

            <input type="hidden"
                   name="csrfToken"
                   value="<c:out value='${csrfToken}' />" />

            <div class="field">
                <label for="email">Email</label>
                <div class="field__box">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="5" width="18" height="14" rx="3"/><path d="m4 7 8 6 8-6"/></svg>
                    <input type="email" id="email" name="email" autocomplete="email" required>
                </div>
            </div>
            <div class="field">
                <label for="password">Password</label>
                <div class="field__box">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="5" y="11" width="14" height="10" rx="3"/><path d="M8 11V7a4 4 0 0 1 8 0v4"/></svg>
                    <input type="password" id="password" name="password" autocomplete="current-password" required>
                    <button type="button" class="field__toggle" aria-controls="password" aria-label="Show password">Show</button>
                </div>
            </div>
            <button type="submit" class="auth__submit">Log in</button>
        </form>

        <p class="auth__switch">New here? <a href="${ctx}/auth/register">Create an account</a></p>
    </div>
</section>

<script src="${ctx}/assets/js/auth.js"></script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>