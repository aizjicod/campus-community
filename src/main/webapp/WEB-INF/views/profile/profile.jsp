<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Profile" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:if test="${not empty message}"><p class="status--up"><c:out value="${message}" /></p></c:if>
<c:if test="${not empty errorMessage}"><p class="status--down"><c:out value="${errorMessage}" /></p></c:if>

<h1>Profile</h1>

<div class="panel">
    <c:if test="${not empty user.avatarPath}">
        <img src="${ctx}/uploads/<c:out value='${user.avatarPath}' />" alt="Profile picture" style="width:96px;height:96px;object-fit:cover;border-radius:50%;">
    </c:if>
    <h2><c:out value="${user.nickname}" /></h2>
    <p>Username: <c:out value="${user.username}" /></p>
    <p><c:out value="${user.bio}" /></p>
    <p>Posts: <c:out value="${postCount}" /> | Followers: <c:out value="${followerCount}" /> | Following: <c:out value="${followingCount}" /></p>

    <c:choose>
        <c:when test="${isOwnProfile}">
            <p><a href="${ctx}/profile/edit" class="button">Edit Profile</a>
            <c:if test="${sessionScope.currentUser.role == 'ADMIN'}"><a href="${ctx}/admin" class="button">Admin Page</a></c:if></p>
            <form action="${ctx}/auth/logout" method="post">
                <button type="submit" class="button">Log out</button>
            </form>
        </c:when>
        <c:otherwise>
            <form action="${ctx}/profile/follow" method="post">
                <input type="hidden" name="userId" value="${user.id}">
                <input type="hidden" name="action" value="${isFollowing ? 'unfollow' : 'follow'}">
                <button type="submit" class="button">${isFollowing ? 'Unfollow' : 'Follow'}</button>
            </form>
        </c:otherwise>
    </c:choose>
</div>

<h2>Posts</h2>

<c:forEach var="post" items="${posts}">
    <div class="panel">
        <h2><a href="${ctx}/posts/view?id=${post.id}"><c:out value="${post.title}" /></a></h2>
        <p><c:out value="${post.content}" /></p>
        <p>Category: <c:out value="${post.categoryName}" /> | Likes: ${post.likeCount} | Comments: ${post.commentCount}</p>
        <c:if test="${not empty post.imageUrl}">
            <img src="${ctx}<c:out value='${post.imageUrl}' />" alt="Post image" style="max-width:240px;">
        </c:if>
        <c:if test="${isOwnProfile}"><p><a href="${ctx}/posts/edit?id=${post.id}">Edit Post</a></p></c:if>
    </div>
    <br>
</c:forEach>
<c:if test="${empty posts}"><p>No posts yet.</p></c:if>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
