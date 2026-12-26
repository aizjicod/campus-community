<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Profile" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<link rel="stylesheet" href="${ctx}/assets/css/home.css">
<fmt:setLocale value="en_GB" />

<c:if test="${not empty errorMessage}"><p class="notice notice--error" role="alert"><c:out value="${errorMessage}" /></p></c:if>
<c:if test="${not empty sessionScope.followError}">
    <p class="notice notice--error" role="alert"><c:out value="${sessionScope.followError}" /></p>
    <c:remove var="followError" scope="session" />
</c:if>

<section class="panel profile">
    <span class="avatar avatar--${fn:substring('abcd', profileUser.id % 4, profileUser.id % 4 + 1)} avatar--big" aria-hidden="true"><c:out value="${fn:substring(profileUser.nickname, 0, 1)}" /></span>
    <div class="profile__words">
        <h1><c:out value="${profileUser.nickname}" /></h1>
        <p class="muted">@<c:out value="${profileUser.username}" /></p>
        <p class="text"><c:out value="${empty profileUser.bio ? 'No bio yet.' : profileUser.bio}" /></p>
        <p class="counts"><strong>${fn:length(posts)}</strong> ${fn:length(posts) == 1 ? 'post' : 'posts'} <strong>${followerCount}</strong> ${followerCount == 1 ? 'follower' : 'followers'} <strong>${followingCount}</strong> following</p>
    </div>
    <div class="actions">
        <c:choose>
            <c:when test="${isOwnProfile}"><a class="pill" href="${ctx}/profile/edit">Edit profile</a></c:when>
            <c:otherwise>
                <form action="${ctx}/profile/follow" method="post">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />">
                    <input type="hidden" name="followingId" value="${profileUser.id}">
                    <input type="hidden" name="action" value="${isFollowing ? 'unfollow' : 'follow'}">
                    <button type="submit" class="follow" aria-pressed="${isFollowing}">${isFollowing ? 'Following' : 'Follow'}</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<section class="panel panel--posts">
    <h2>Posts</h2>
    <c:forEach var="post" items="${posts}">
        <%@ include file="/WEB-INF/views/common/post-card.jspf" %>
    </c:forEach>
    <c:if test="${empty posts}"><p class="muted">No posts yet.</p></c:if>
</section>

<script src="${ctx}/assets/js/home.js" data-ctx="${ctx}" data-csrf="<c:out value='${sessionScope.csrfToken}' />"></script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
