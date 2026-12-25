
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Edit Post" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Edit Post</h1>

<div class="panel">
    <form action="${ctx}/posts/edit" method="post"
          enctype="multipart/form-data">

        <input type="hidden" name="postId" value="${post.id}">

        <label for="title">Title</label>
        <br>
        <input type="text" id="title" name="title"
               value="<c:out value='${post.title}' />"
               maxlength="150" required>

        <br><br>

        <label for="category">Category</label>
        <br>
        <select id="category" name="categoryId" required>
            <c:forEach var="category" items="${categories}">
                <option value="${category.id}"
                    <c:if test="${category.id == post.categoryId}">
                        selected
                    </c:if>>
                    <c:out value="${category.name}" />
                </option>
            </c:forEach>
        </select>

        <br><br>

        <label for="content">Content</label>
        <br>
        <textarea id="content" name="content" rows="6"
                  required><c:out value="${post.content}" /></textarea>

        <br><br>

        <label for="image">New Image (optional)</label>
        <br>
        <input type="file" id="image" name="image"
               accept="image/*">

        <br><br>

        <button type="submit" class="button">
            Save Changes
        </button>

        <a href="${ctx}/posts/view?id=${post.id}">Cancel</a>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
