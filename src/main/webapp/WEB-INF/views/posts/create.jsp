
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Create Post" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Create Post</h1>

<c:if test="${not empty errorMessage}">
    <div class="panel">
        <p><c:out value="${errorMessage}" /></p>
    </div>
</c:if>

<div class="panel">
    <form action="${ctx}/posts/create" method="post"
          enctype="multipart/form-data">

        <label for="title">Title</label>
        <br>
        <input type="text" id="title" name="title"
               maxlength="150" required>

        <br><br>

        <label for="category">Category</label>
        <br>
        <select id="category" name="categoryId" required>
            <option value="">Select category</option>
            <c:forEach var="category" items="${categories}">
                <option value="${category.id}">
                    <c:out value="${category.name}" />
                </option>
            </c:forEach>
        </select>

        <br><br>

        <label for="content">Content</label>
        <br>
        <textarea id="content" name="content"
                  rows="6" required></textarea>

        <br><br>

        <label for="image">Image</label>
        <br>
        <input type="file" id="image" name="image"
               accept="image/*">

        <br><br>

        <button type="submit" class="button">
            Create Post
        </button>

        <a href="${ctx}/posts">Cancel</a>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
