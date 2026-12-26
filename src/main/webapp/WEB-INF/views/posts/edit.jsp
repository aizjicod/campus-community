<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Edit post" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="panel panel--form">
    <h1>Edit your post</h1>
    <form action="${ctx}/posts/edit" method="post">
        <input type="hidden" name="postId" value="${post.id}">

        <label for="title">Title</label>
        <input type="text" id="title" name="title" value="<c:out value='${post.title}' />" maxlength="150" required>

        <label for="category">Category</label>
        <select id="category" name="categoryId" required>
            <c:forEach var="category" items="${categories}">
                <option value="${category.id}" ${category.id == post.categoryId ? 'selected' : ''}><c:out value="${category.name}" /></option>
            </c:forEach>
        </select>

        <label for="content">Text</label>
        <textarea id="content" name="content" rows="7" required><c:out value="${post.content}" /></textarea>

        <div class="actions">
            <button type="submit" class="pill">Save changes</button>
            <a href="${ctx}/posts/view?id=${post.id}">Cancel</a>
        </div>
    </form>
</section>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
