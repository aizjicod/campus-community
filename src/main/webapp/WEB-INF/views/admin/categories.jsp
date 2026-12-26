<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="pageTitle" value="Category Management" />

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Category Management</h1>

<p>Create, edit and manage community categories.</p>

<p>
    <a href="${pageContext.request.contextPath}/admin/dashboard">
        Back to Administration Dashboard
    </a>
</p>

<%-- Success message --%>
<c:if test="${not empty sessionScope.categorySuccess}">
    <div style="color: green; margin-bottom: 15px;">
        <c:out value="${sessionScope.categorySuccess}" />
    </div>

    <c:remove var="categorySuccess" scope="session" />
</c:if>

<%-- Error message --%>
<c:if test="${not empty sessionScope.categoryError}">
    <div style="color: red; margin-bottom: 15px;">
        <c:out value="${sessionScope.categoryError}" />
    </div>

    <c:remove var="categoryError" scope="session" />
</c:if>

<%-- Create or edit category --%>
<c:choose>

    <c:when test="${not empty editCategory}">

        <h2>Edit Category</h2>

        <form method="post"
              action="${pageContext.request.contextPath}/admin/categories">

            <input type="hidden" name="csrfToken"
                   value="<c:out value='${csrfToken}' />">

            <input type="hidden" name="action" value="update">

            <input type="hidden" name="categoryId"
                   value="${editCategory.id}">

            <p>
                <label for="editName">Category Name:</label>
                <br>

                <input type="text"
                       id="editName"
                       name="name"
                       maxlength="50"
                       value="<c:out value='${editCategory.name}' />"
                       required>
            </p>

            <p>
                <label for="editDescription">Description:</label>
                <br>

                <textarea id="editDescription"
                          name="description"
                          maxlength="255"
                          rows="4"
                          cols="40"><c:out value="${editCategory.description}" /></textarea>
            </p>

            <p>
                <label for="editSortOrder">Sort Order:</label>
                <br>

                <input type="number"
                       id="editSortOrder"
                       name="sortOrder"
                       min="0"
                       max="2147483647"
                       value="${editCategory.sortOrder}"
                       required>
            </p>

            <button type="submit">Save Changes</button>

            <a href="${pageContext.request.contextPath}/admin/categories">
                Cancel
            </a>

        </form>

    </c:when>

    <c:otherwise>

        <h2>Create Category</h2>

        <form method="post"
              action="${pageContext.request.contextPath}/admin/categories">

            <input type="hidden" name="csrfToken"
                   value="<c:out value='${csrfToken}' />">

            <input type="hidden" name="action" value="create">

            <p>
                <label for="name">Category Name:</label>
                <br>

                <input type="text"
                       id="name"
                       name="name"
                       maxlength="50"
                       required>
            </p>

            <p>
                <label for="description">Description:</label>
                <br>

                <textarea id="description"
                          name="description"
                          maxlength="255"
                          rows="4"
                          cols="40"></textarea>
            </p>

            <p>
                <label for="sortOrder">Sort Order:</label>
                <br>

                <input type="number"
                       id="sortOrder"
                       name="sortOrder"
                       min="0"
                       max="2147483647"
                       value="0"
                       required>
            </p>

            <button type="submit">Create Category</button>

        </form>

    </c:otherwise>

</c:choose>

<hr>

<h2>Existing Categories</h2>

<c:choose>

    <c:when test="${empty categories}">

        <p>No categories have been created yet.</p>

    </c:when>

    <c:otherwise>

        <table border="1"
               cellpadding="10"
               cellspacing="0"
               style="width: 100%; border-collapse: collapse;">

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Description</th>
                    <th>Sort Order</th>
                    <th>Created At</th>
                    <th>Updated At</th>
                    <th>Actions</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="category" items="${categories}">

                    <tr>

                        <td>
                            <c:out value="${category.id}" />
                        </td>

                        <td>
                            <c:out value="${category.name}" />
                        </td>

                        <td>
                            <c:out value="${category.description}"
                                   default="-" />
                        </td>

                        <td>
                            <c:out value="${category.sortOrder}" />
                        </td>

                        <td>
                            <c:out value="${category.createdAt}" />
                        </td>

                        <td>
                            <c:out value="${category.updatedAt}" />
                        </td>

                        <td>

                            <c:url var="editUrl" value="/admin/categories">
                                <c:param name="action" value="edit" />
                                <c:param name="id" value="${category.id}" />
                            </c:url>

                            <a href="${editUrl}">Edit</a>

                            <form method="post"
                                  action="${pageContext.request.contextPath}/admin/categories"
                                  style="display: inline-block;"
                                  onsubmit="return confirm('Are you sure you want to delete this category?');">

                                <input type="hidden"
                                       name="csrfToken"
                                       value="<c:out value='${csrfToken}' />">

                                <input type="hidden"
                                       name="action"
                                       value="delete">

                                <input type="hidden"
                                       name="categoryId"
                                       value="${category.id}">

                                <button type="submit"
                                        style="color: red;">
                                    Delete
                                </button>

                            </form>

                        </td>

                    </tr>

                </c:forEach>

            </tbody>

        </table>

    </c:otherwise>

</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>