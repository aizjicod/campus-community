<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Post" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<fmt:setLocale value="en_GB" />

<c:if test="${not empty sessionScope.reportMessage}">
    <p class="notice" role="status"><c:out value="${sessionScope.reportMessage}" /></p>
    <c:remove var="reportMessage" scope="session" />
</c:if>

<article class="panel">
    <div class="by">
        <span class="avatar avatar--${fn:substring('abcd', post.userId % 4, post.userId % 4 + 1)}" aria-hidden="true"><c:out value="${fn:substring(post.authorName, 0, 1)}" /></span>
        <a href="${ctx}/profile/view?id=${post.userId}"><c:out value="${post.authorName}" /></a>
        <span class="muted"><fmt:formatDate value="${post.createdAt}" pattern="d MMM, HH:mm" /></span>
        <span class="tag"><c:out value="${post.categoryName}" /></span>
    </div>
    <h1><c:out value="${post.title}" /></h1>
    <p class="text"><c:out value="${post.content}" /></p>
    <c:forEach var="image" items="${images}">
        <img class="picture" src="${ctx}/uploads/<c:out value='${image.imagePath}' />" alt="">
    </c:forEach>

    <div class="actions">
        <form action="${ctx}/posts/${hasLiked ? 'unlike' : 'like'}" method="post">
            <input type="hidden" name="postId" value="${post.id}">
            <button type="submit" class="chip" aria-pressed="${hasLiked}"><svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 20S4 15 4 9a4 4 0 0 1 8-1 4 4 0 0 1 8 1c0 6-8 11-8 11z"/></svg>${hasLiked ? 'Liked' : 'Like'} · ${likeCount}</button>
        </form>
        <form action="${ctx}/posts/${hasFavorited ? 'favorite/remove' : 'favorite'}" method="post">
            <input type="hidden" name="postId" value="${post.id}">
            <button type="submit" class="chip" aria-pressed="${hasFavorited}"><svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M6 4h12v16l-6-4.500L6 20z"/></svg>${hasFavorited ? 'Saved' : 'Save'} · ${favoriteCount}</button>
        </form>
        <c:if test="${isOwner}">
            <a class="chip" href="${ctx}/posts/edit?id=${post.id}">Edit</a>
            <form action="${ctx}/posts/delete" method="post" onsubmit="return confirm('Delete this post?');">
                <input type="hidden" name="postId" value="${post.id}">
                <button type="submit" class="chip chip--danger">Delete</button>
            </form>
        </c:if>
    </div>

    <c:if test="${not isOwner}">
        <details class="report">
            <summary>Report this post</summary>
            <form action="${ctx}/posts/report" method="post">
                <input type="hidden" name="postId" value="${post.id}">
                <label for="reason">Reason</label>
                <select id="reason" name="reason" required>
                    <option value="">Choose a reason</option>
                    <option value="SPAM">Spam</option>
                    <option value="HARASSMENT">Harassment</option>
                    <option value="INAPPROPRIATE">Inappropriate content</option>
                    <option value="MISINFORMATION">Misinformation</option>
                    <option value="OTHER">Other</option>
                </select>
                <label for="description">More details (optional)</label>
                <textarea id="description" name="description" rows="3" maxlength="500"></textarea>
                <div class="actions"><button type="submit" class="pill">Send report</button></div>
            </form>
        </details>
    </c:if>
</article>

<section class="panel">
    <h2>Comments</h2>
    <form class="comment-form" action="${ctx}/posts/comment" method="post">
        <input type="hidden" name="postId" value="${post.id}">
        <textarea name="content" rows="2" maxlength="1000" placeholder="Write a comment" aria-label="Write a comment" required></textarea>
        <button type="submit" class="pill">Send</button>
    </form>

    <c:if test="${empty comments}"><p class="muted">No comments yet. Be the first!</p></c:if>
    <c:forEach var="comment" items="${comments}">
        <div class="comment">
            <span class="avatar avatar--${fn:substring('abcd', comment.userId % 4, comment.userId % 4 + 1)}" aria-hidden="true"><c:out value="${fn:substring(comment.authorName, 0, 1)}" /></span>
            <div class="comment__words">
                <a href="${ctx}/profile/view?id=${comment.userId}"><c:out value="${comment.authorName}" /></a>
                <span class="muted"><fmt:formatDate value="${comment.createdAt}" pattern="d MMM, HH:mm" /></span>
                <p class="text"><c:out value="${comment.content}" /></p>
            </div>
            <c:if test="${currentUser.id == comment.userId}">
                <form action="${ctx}/posts/comment/delete" method="post" onsubmit="return confirm('Delete this comment?');">
                    <input type="hidden" name="commentId" value="${comment.id}">
                    <input type="hidden" name="postId" value="${post.id}">
                    <button type="submit" class="chip chip--danger">Delete</button>
                </form>
            </c:if>
        </div>
    </c:forEach>
</section>

<p><a href="${ctx}/">Back to Home</a></p>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
