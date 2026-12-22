<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Categories" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Categories</h1>
<c:choose>
    <c:when test="${empty categories}">
        <p>No categories yet. Run <code>database/sample-data.sql</code> to add them.</p>
    </c:when>
    <c:otherwise>
        <ul class="card-list">
            <c:forEach var="category" items="${categories}">
                <li class="card">
                    <h2><c:out value="${category.name}" /></h2>
                    <p><c:out value="${category.description}" /></p>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
