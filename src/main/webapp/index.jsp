<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Home" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="intro">
    <h1>Campus Community</h1>
    <p class="intro__zh" lang="zh-CN">校园兴趣社区系统</p>
    <p class="intro__text">A place for students to share campus life, publish posts and pictures, and meet
        people with the same interests.</p>
    <a class="button" href="${ctx}/categories">Browse categories</a>
</section>

<section class="panel" aria-labelledby="status-title">
    <h2 id="status-title">Development setup</h2>
    <p>Application: <strong class="status status--up">Running</strong></p>
    <%-- app.js fills this in from /health --%>
    <p>Database: <strong class="status" id="db-status" data-url="${ctx}/health">Checking…</strong></p>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
