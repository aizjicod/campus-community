<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Create post" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="panel panel--form">
    <h1>Create a post</h1>
    <p class="lead">What is happening on campus today?</p>
    <c:if test="${not empty errorMessage}"><p class="notice notice--error" role="alert"><c:out value="${errorMessage}" /></p></c:if>

    <form action="${ctx}/posts/create" method="post" enctype="multipart/form-data">
        <label for="title">Title</label>
        <input type="text" id="title" name="title" value="<c:out value='${param.title}' />" maxlength="150" required>

        <label for="category">Category</label>
        <select id="category" name="categoryId" required>
            <option value="">Choose a category</option>
            <c:forEach var="category" items="${categories}">
                <option value="${category.id}" ${category.id == param.categoryId ? 'selected' : ''}><c:out value="${category.name}" /></option>
            </c:forEach>
        </select>

        <label for="content">Text</label>
        <textarea id="content" name="content" rows="7" required><c:out value="${param.content}" /></textarea>

        <label for="image">Picture (optional)</label>
        <input type="file" id="image" name="image" accept="image/jpeg,image/png,image/webp" aria-describedby="imageHint">
        <p class="hint" id="imageHint">JPG, PNG or WebP, up to 5 MB</p>
        <img class="picture" id="imagePreview" alt="Your picture" hidden>

        <div class="actions">
            <button type="submit" class="pill">Post</button>
            <a href="${ctx}/">Cancel</a>
        </div>
    </form>
</section>

<script src="${ctx}/assets/js/create-post.js"></script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
