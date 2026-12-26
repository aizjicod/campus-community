
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="pageTitle" value="User Management" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>User Management</h1>

<p>View and manage registered user accounts.</p>

<p>
    <a href="${pageContext.request.contextPath}/admin/dashboard">
        Back to Administration Dashboard
    </a>
</p>

<c:if test="${not empty sessionScope.adminSuccess}">
    <p style="color: green;">
        <c:out value="${sessionScope.adminSuccess}" />
    </p>
    <c:remove var="adminSuccess" scope="session" />
</c:if>

<c:if test="${not empty sessionScope.adminError}">
    <p style="color: red;">
        <c:out value="${sessionScope.adminError}" />
    </p>
    <c:remove var="adminError" scope="session" />
</c:if>

<c:choose>
    <c:when test="${empty users}">
        <p>No registered users found.</p>
    </c:when>

    <c:otherwise>
        <table border="1" cellpadding="8" cellspacing="0">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Username</th>
                    <th>Nickname</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Action</th>
                </tr>
            </thead>

            <tbody>
                <c:forEach var="user" items="${users}">
                    <tr>
                        <td><c:out value="${user.id}" /></td>
                        <td><c:out value="${user.username}" /></td>
                        <td><c:out value="${user.nickname}" /></td>
                        <td><c:out value="${user.email}" /></td>
                        <td><c:out value="${user.role}" /></td>

                        <td>
                            <c:choose>
                                <c:when test="${user.status eq 'ACTIVE'}">
                                    <span style="color: green;">ACTIVE</span>
                                </c:when>

                                <c:otherwise>
                                    <span style="color: red;">
                                        <c:out value="${user.status}" />
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${user.id eq sessionScope.currentUser.id}">
                                    Your account
                                </c:when>

                                <c:otherwise>
                                    <form action="${pageContext.request.contextPath}/admin/users"
                                          method="post">

                                        <input type="hidden"
                                               name="csrfToken"
                                               value="${csrfToken}" />

                                        <input type="hidden"
                                               name="userId"
                                               value="${user.id}" />

                                        <c:choose>
                                            <c:when test="${user.status eq 'ACTIVE'}">

                                                <input type="hidden"
                                                       name="status"
                                                       value="DISABLED" />

                                                <button type="submit">
                                                    Disable
                                                </button>

                                            </c:when>

                                            <c:otherwise>

                                                <input type="hidden"
                                                       name="status"
                                                       value="ACTIVE" />

                                                <button type="submit">
                                                    Enable
                                                </button>

                                            </c:otherwise>
                                        </c:choose>

                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
