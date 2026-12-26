<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- Home page. HomeServlet sends everything that is shown here. --%>
<c:set var="pageTitle" value="Home" />
<c:set var="homePage" value="true" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<link rel="stylesheet" href="${ctx}/assets/css/home.css">
<fmt:setLocale value="en_GB" />

<div class="home">

    <%-- Left: which topic? --%>
    <nav class="cats" aria-label="Categories">
        <h2>Categories</h2>
        <ul class="cats__list">
            <c:url var="link" value="/"><c:param name="tab" value="${tab}" /></c:url>
            <li><a href="<c:out value='${link}' />" ${empty categoryId ? 'aria-current="page"' : ''}>All categories</a></li>
            <c:forEach var="category" items="${categories}">
                <c:url var="link" value="/"><c:param name="tab" value="${tab}" /><c:param name="category" value="${category.id}" /></c:url>
                <li><a href="<c:out value='${link}' />" ${category.id == categoryId ? 'aria-current="page"' : ''}><c:out value="${category.name}" /></a></li>
            </c:forEach>
        </ul>
    </nav>

    <%-- Middle: whose posts? --%>
    <section class="feed">
        <h1 class="sr-only">Home</h1>
        <nav class="tabs" aria-label="Whose posts">
            <c:forEach var="name" items="all,following,saved">
                <c:url var="link" value="/"><c:param name="tab" value="${name}" /><c:if test="${not empty categoryId}"><c:param name="category" value="${categoryId}" /></c:if></c:url>
                <a href="<c:out value='${link}' />" ${name == tab ? 'aria-current="page"' : ''}>${name == 'all' ? 'All posts' : name == 'following' ? 'Following' : 'Saved'}</a>
            </c:forEach>
        </nav>

        <c:forEach var="post" items="${posts}">
            <%@ include file="/WEB-INF/views/common/post-card.jspf" %>
        </c:forEach>

        <c:if test="${empty posts}">
            <div class="feed__empty">
                <p>
                    <c:choose>
                        <c:when test="${not empty q}">No posts match your search.</c:when>
                        <c:when test="${tab == 'following'}">No posts from people you follow here yet.</c:when>
                        <c:when test="${tab == 'saved'}">Nothing saved here yet. Press Save on a post to keep it here.</c:when>
                        <c:otherwise>No posts here yet.</c:otherwise>
                    </c:choose>
                </p>
            </div>
        </c:if>

        <c:if test="${page > 1 or hasNextPage}">
            <div class="pages">
                <c:url var="link" value="/"><c:param name="tab" value="${tab}" /><c:param name="category" value="${categoryId}" /><c:param name="q" value="${q}" /></c:url>
                <span><c:if test="${page > 1}"><a href="<c:out value='${link}' />&amp;page=${page - 1}">Previous page</a></c:if></span>
                <span>Page ${page}</span>
                <span><c:if test="${hasNextPage}"><a href="<c:out value='${link}' />&amp;page=${page + 1}">Next page</a></c:if></span>
            </div>
        </c:if>
    </section>

    <%-- Right: each part is hidden when its list is empty. --%>
    <aside class="side">
        <c:if test="${not empty activeStudents}">
            <h2>Active this week</h2>
            <ul class="active">
                <c:forEach var="student" items="${activeStudents}">
                    <li>
                        <span class="avatar avatar--${fn:substring('abcd', student.id % 4, student.id % 4 + 1)}" aria-hidden="true"><c:out value="${fn:substring(student.nickname, 0, 1)}" /></span>
                        <div class="active__who"><a href="${ctx}/profile/view?id=${student.id}"><c:out value="${student.nickname}" /></a><span>${student.postCount} ${student.postCount == 1 ? 'post' : 'posts'}</span></div>
                        <button type="button" class="follow" data-user-id="${student.id}" aria-pressed="${student.followed}">${student.followed ? 'Following' : 'Follow'}</button>
                    </li>
                </c:forEach>
            </ul>
        </c:if>
        <c:if test="${not empty popularPosts}">
            <h2>Popular posts</h2>
            <ul class="popular">
                <c:forEach var="post" items="${popularPosts}">
                    <li><a href="${ctx}/posts/view?id=${post.id}"><c:out value="${post.title}" /></a><span>${post.likeCount} ${post.likeCount == 1 ? 'like' : 'likes'} · ${post.commentCount} ${post.commentCount == 1 ? 'comment' : 'comments'}</span></li>
                </c:forEach>
            </ul>
        </c:if>
    </aside>
</div>

<script src="${ctx}/assets/js/home.js" data-ctx="${ctx}" data-csrf="<c:out value='${sessionScope.csrfToken}' />"></script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
