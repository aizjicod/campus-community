
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Posts" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Community Posts</h1>

<div class="panel">

    <form action="${ctx}/posts" method="get">

        <input type="text" name="q"
               placeholder="Search posts..."
               value="<c:out value='${q}' />">

        <select name="categoryId">
            <option value="">All categories</option>

            <c:forEach var="category" items="${categories}">
                <option value="${category.id}"
                    <c:if test="${category.id == categoryId}">
                        selected
                    </c:if>>
                    <c:out value="${category.name}" />
                </option>
            </c:forEach>
        </select>

        <button type="submit" class="button">Search</button>

    </form>

</div>

<p>
    <a href="${ctx}/posts/create" class="button">Create Post</a>
</p>

<c:choose>
    <c:when test="${empty posts}">
        <p>No posts found.</p>
    </c:when>

    <c:otherwise>
        <c:forEach var="post" items="${posts}">

            <div class="panel">
                <h2>
                    <a href="${ctx}/posts/view?id=${post.id}">
                        <c:out value="${post.title}" />
                    </a>
                </h2>

                <p><c:out value="${post.content}" /></p>

                <p>
                    <small>Post ID: <c:out value="${post.id}" /></small>
                </p>

                <a href="${ctx}/posts/view?id=${post.id}">
                    View Post
                </a>
            </div>

        </c:forEach>
    </c:otherwise>
</c:choose>

<div class="pagination">

    <c:if test="${page > 1}">
        <a href="${ctx}/posts?page=${page - 1}&amp;q=${q}&amp;categoryId=${categoryId}">
            Previous
        </a>
    </c:if>

    <span>Page <c:out value="${page}" /></span>

    <c:if test="${hasNextPage}">
        <a href="${ctx}/posts?page=${page + 1}&amp;q=${q}&amp;categoryId=${categoryId}">
            Next
        </a>
    </c:if>

</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
