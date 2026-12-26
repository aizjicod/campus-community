
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="pageTitle" value="Report Management" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Report Management</h1>

<p>View and manage reports submitted by users.</p>

<p>
    <a href="${pageContext.request.contextPath}/admin/dashboard">
        Back to Administration Dashboard
    </a>
</p>

<c:if test="${not empty sessionScope.reportSuccess}">
    <p style="color: green;">
        <c:out value="${sessionScope.reportSuccess}" />
    </p>
    <c:remove var="reportSuccess" scope="session" />
</c:if>

<c:if test="${not empty sessionScope.reportError}">
    <p style="color: red;">
        <c:out value="${sessionScope.reportError}" />
    </p>
    <c:remove var="reportError" scope="session" />
</c:if>

<c:choose>

    <c:when test="${empty reports}">
        <p>No reports have been submitted.</p>
    </c:when>

    <c:otherwise>

        <table border="1" cellpadding="8" cellspacing="0">

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Reporter ID</th>
                    <th>Post ID</th>
                    <th>Reason</th>
                    <th>Description</th>
                    <th>Status</th>
                    <th>Submitted At</th>
                    <th>Handled By</th>
                    <th>Handled At</th>
                    <th>Action</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="report" items="${reports}">

                    <tr>

                        <td>
                            <c:out value="${report.id}" />
                        </td>

                        <td>
                            <c:out value="${report.reporterId}" />
                        </td>

                        <td>
                            <c:out value="${report.postId}" />
                        </td>

                        <td>
                            <c:out value="${report.reason}" />
                        </td>

                        <td>
                            <c:out value="${report.description}"
                                   default="No description" />
                        </td>

                        <td>
                            <c:choose>

                                <c:when test="${report.status eq 'PENDING'}">
                                    <span style="color: orange;">
                                        PENDING
                                    </span>
                                </c:when>

                                <c:when test="${report.status eq 'RESOLVED'}">
                                    <span style="color: green;">
                                        RESOLVED
                                    </span>
                                </c:when>

                                <c:otherwise>
                                    <span style="color: gray;">
                                        <c:out value="${report.status}" />
                                    </span>
                                </c:otherwise>

                            </c:choose>
                        </td>

                        <td>
                            <c:out value="${report.createdAt}" />
                        </td>

                        <td>
                            <c:out value="${report.handledBy}"
                                   default="-" />
                        </td>

                        <td>
                            <c:out value="${report.handledAt}"
                                   default="-" />
                        </td>

                        <td>

                            <c:choose>

                                <c:when test="${report.status eq 'PENDING'}">

                                    <form action="${pageContext.request.contextPath}/admin/reports"
                                          method="post">

                                        <input type="hidden"
                                               name="csrfToken"
                                               value="${csrfToken}" />

                                        <input type="hidden"
                                               name="reportId"
                                               value="${report.id}" />

                                        <button type="submit"
                                                name="status"
                                                value="RESOLVED">
                                            Resolve
                                        </button>

                                        <button type="submit"
                                                name="status"
                                                value="DISMISSED">
                                            Dismiss
                                        </button>

                                    </form>

                                </c:when>

                                <c:otherwise>
                                    Already processed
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
