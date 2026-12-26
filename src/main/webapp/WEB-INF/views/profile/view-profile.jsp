<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="pageTitle" value="User Profile" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>User Profile</h1>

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
        <strong>Bio:</strong>
        <c:out value="${profileUser.bio}" default="No bio yet." />
    </p>

    <p>
        <strong>Followers:</strong>
        <c:out value="${followerCount}" />
    </p>

    <p>
        <strong>Following:</strong>
        <c:out value="${followingCount}" />
    </p>
</section>

<c:if test="${not empty sessionScope.followError}">
    <p style="color: red;">
        <c:out value="${sessionScope.followError}" />
    </p>

    <c:remove var="followError" scope="session" />
</c:if>

<c:choose>
    <c:when test="${isOwnProfile}">
        <p>
            <a href="${pageContext.request.contextPath}/profile">
                Go to My Profile
            </a>
        </p>
    </c:when>

    <c:otherwise>
        <form action="${pageContext.request.contextPath}/profile/follow"
              method="post">

            <input type="hidden"
                   name="csrfToken"
                   value="<c:out value='${csrfToken}' />" />

            <input type="hidden"
                   name="followingId"
                   value="<c:out value='${profileUser.id}' />" />

            <c:choose>
                <c:when test="${isFollowing}">
                    <input type="hidden" name="action" value="unfollow" />
                    <button type="submit">Unfollow</button>
                </c:when>

                <c:otherwise>
                    <input type="hidden" name="action" value="follow" />
                    <button type="submit">Follow</button>
                </c:otherwise>
            </c:choose>
        </form>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>