<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Something went wrong" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:set var="code" value="${requestScope['javax.servlet.error.status_code']}" />
<c:choose>
    <c:when test="${code == 404}">
        <h1>Page not found</h1>
        <p>There is no page at this address.</p>
    </c:when>
    <c:when test="${code == 403}">
        <h1>Access denied</h1>
        <p>Your account does not have permission to open this page.</p>
    </c:when>
    <c:otherwise>
        <h1>Something went wrong</h1>
        <p>The page could not be loaded. Please try again.</p>
        <%-- Developers: the cause is in the Tomcat log. Check /health first. --%>
    </c:otherwise>
</c:choose>
<p><a href="${ctx}/">Back to the homepage</a></p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
