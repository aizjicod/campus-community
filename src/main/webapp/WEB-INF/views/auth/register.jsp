<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Create account" />
<c:set var="authPage" value="true" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<link rel="stylesheet" href="${ctx}/assets/css/auth.css">

<section class="auth">
    <%@ include file="/WEB-INF/views/auth/showcase.jspf" %>

    <div class="auth__form">
        <h1>Create your account</h1>
        <p class="auth__intro">It only takes a minute.</p>

        <c:if test="${not empty successMessage}">
            <p role="status" style="color: green;">
                <c:out value="${successMessage}"/>
            </p>
        </c:if>

        <c:if test="${not empty errorMessage}">
            <p class="auth__error" role="alert">
                <c:out value="${errorMessage}"/>
            </p>
        </c:if>

        <form action="${ctx}/auth/register" method="post">

            <input type="hidden"
                   name="csrfToken"
                   value="<c:out value='${csrfToken}' />" />

            <div class="field">
                <label for="username">Username</label>
                <div class="field__box">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="8" r="4"/><path d="M4 21c0-4 3.6-7 8-7s8 3 8 7"/></svg>
                    <input type="text" id="username" name="username" autocomplete="username" maxlength="50" required>
                </div>
            </div>
            <div class="field">
                <label for="nickname">Nickname</label>
                <div class="field__box">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="8" r="4"/><path d="M4 21c0-4 3.6-7 8-7s8 3 8 7"/></svg>
                    <input type="text" id="nickname" name="nickname" autocomplete="nickname" maxlength="50" aria-describedby="nicknameHint" required>
                </div>
                <p class="field__hint" id="nicknameHint">The name other students will see</p>
            </div>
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
                    <input type="password" id="password" name="password" autocomplete="new-password" minlength="8" aria-describedby="passwordHint" required>
                    <button type="button" class="field__toggle" aria-controls="password" aria-label="Show password">Show</button>
                </div>
                <p class="field__hint" id="passwordHint">At least 8 characters</p>
            </div>
            <div class="field">
                <label for="confirmPassword">Confirm password</label>
                <div class="field__box">
                    <svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><rect x="5" y="11" width="14" height="10" rx="3"/><path d="M8 11V7a4 4 0 0 1 8 0v4"/></svg>
                    <input type="password" id="confirmPassword" name="confirmPassword" autocomplete="new-password" required>
                    <button type="button" class="field__toggle" aria-controls="confirmPassword" aria-label="Show password">Show</button>
                </div>
            </div>
            <button type="submit" class="auth__submit">Create account</button>
        </form>

        <p class="auth__switch">Already have an account? <a href="${ctx}/auth/login">Log in</a></p>
    </div>
</section>

<script src="${ctx}/assets/js/auth.js"></script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>