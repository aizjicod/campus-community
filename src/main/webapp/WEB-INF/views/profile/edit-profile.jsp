<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="pageTitle" value="Edit Profile" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Edit Profile</h1>

<c:if test="${not empty errorMessage}">
    <p style="color: red;">
        <c:out value="${errorMessage}" />
    </p>
</c:if>

<form action="${pageContext.request.contextPath}/profile" method="post">

    <input type="hidden"
           name="csrfToken"
           value="<c:out value='${csrfToken}' />" />

    <div>
        <label for="nickname">Nickname</label>
        <input
            type="text"
            id="nickname"
            name="nickname"
            value="<c:out value='${profileUser.nickname}'/>"
            maxlength="50"
            required
        />
    </div>

    <div>
        <label for="bio">Bio</label>
        <textarea
            id="bio"
            name="bio"
            maxlength="500"
            rows="5"
        ><c:out value="${profileUser.bio}"/></textarea>
    </div>

    <button type="submit">Save Changes</button>

    <a href="${pageContext.request.contextPath}/profile">Cancel</a>

</form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>