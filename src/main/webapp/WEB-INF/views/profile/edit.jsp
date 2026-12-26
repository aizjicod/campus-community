<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Edit Profile" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:if test="${not empty message}"><p class="status--up"><c:out value="${message}" /></p></c:if>
<c:if test="${not empty errorMessage}"><p class="status--down"><c:out value="${errorMessage}" /></p></c:if>

<h1>Edit Profile</h1>

<div class="panel">
    <form action="${ctx}/profile/edit" method="post" enctype="multipart/form-data">
        <label for="nickname">Nickname</label>
        <br>
        <input type="text" id="nickname" name="nickname" value="<c:out value='${user.nickname}' />" maxlength="50" required>
        <br><br>

        <label for="bio">Bio</label>
        <br>
        <textarea id="bio" name="bio" rows="4" maxlength="500"><c:out value="${user.bio}" /></textarea>
        <br><br>

        <label for="avatar">New profile picture (optional)</label>
        <br>
        <input type="file" id="avatar" name="avatar" accept="image/jpeg,image/png">
        <br><br>

        <button type="submit" class="button">Save Changes</button>
        <a href="${ctx}/profile">Cancel</a>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
