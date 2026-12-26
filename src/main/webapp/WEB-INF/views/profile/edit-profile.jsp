<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Edit profile" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="panel panel--form">
    <h1>Edit your profile</h1>
    <c:if test="${not empty errorMessage}"><p class="notice notice--error" role="alert"><c:out value="${errorMessage}" /></p></c:if>

    <form action="${ctx}/profile" method="post">
        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
        <label for="nickname">Nickname</label>
        <input type="text" id="nickname" name="nickname" value="<c:out value='${profileUser.nickname}' />" maxlength="50" required>

        <label for="bio">About you</label>
        <textarea id="bio" name="bio" maxlength="500" rows="5"><c:out value="${profileUser.bio}" /></textarea>

        <div class="actions">
            <button type="submit" class="pill">Save changes</button>
            <a href="${ctx}/profile">Cancel</a>
        </div>
    </form>
</section>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
