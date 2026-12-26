
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="View Post" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Post Details</h1>

<c:if test="${not empty sessionScope.reportMessage}">
    <div class="panel">
        <p><c:out value="${sessionScope.reportMessage}" /></p>
    </div>

    <c:remove var="reportMessage" scope="session" />
</c:if>

<div class="panel">
    <h2><c:out value="${post.title}" /></h2>

    <p>By: <c:out value="${post.authorName}" /></p>
    <p>Category: <c:out value="${post.categoryName}" /></p>
    <p><c:out value="${post.content}" /></p>

    <c:forEach var="image" items="${images}">
        <img src="${ctx}/uploads/${image.imagePath}"
             alt="Post image" style="max-width:100%;">
    </c:forEach>

    <p>
        Likes: <c:out value="${likeCount}" />
        | Favorites: <c:out value="${favoriteCount}" />
    </p>

    <c:choose>
        <c:when test="${hasLiked}">
            <form action="${ctx}/posts/unlike" method="post">
                <input type="hidden" name="postId" value="${post.id}">
                <button type="submit" class="button">
                    Unlike
                </button>
            </form>
        </c:when>

        <c:otherwise>
            <form action="${ctx}/posts/like" method="post">
                <input type="hidden" name="postId" value="${post.id}">
                <button type="submit" class="button">
                    Like
                </button>
            </form>
        </c:otherwise>
    </c:choose>

    <c:choose>
        <c:when test="${hasFavorited}">
            <form action="${ctx}/posts/favorite/remove" method="post">
                <input type="hidden" name="postId" value="${post.id}">
                <button type="submit" class="button">
                    Remove Favorite
                </button>
            </form>
        </c:when>

        <c:otherwise>
            <form action="${ctx}/posts/favorite" method="post">
                <input type="hidden" name="postId" value="${post.id}">
                <button type="submit" class="button">
                    Add to Favorites
                </button>
            </form>
        </c:otherwise>
    </c:choose>

    <br>

    <c:if test="${isOwner}">
        <a href="${ctx}/posts/edit?id=${post.id}" class="button">
            Edit Post
        </a>

        <form action="${ctx}/posts/delete" method="post"
              onsubmit="return confirm('Are you sure you want to delete this post?');">

            <input type="hidden" name="postId" value="${post.id}">

            <button type="submit" class="button">
                Delete Post
            </button>
        </form>
    </c:if>
</div>

<c:if test="${not isOwner}">
    <h2>Report Post</h2>

    <div class="panel">

        <form action="${ctx}/posts/report" method="post">

            <input type="hidden"
                   name="postId"
                   value="${post.id}">

            <label for="reason">Reason for reporting</label>

            <br>

            <select id="reason" name="reason" required>
                <option value="">-- Select a reason --</option>
                <option value="SPAM">Spam</option>
                <option value="HARASSMENT">Harassment</option>
                <option value="INAPPROPRIATE">Inappropriate content</option>
                <option value="MISINFORMATION">Misinformation</option>
                <option value="OTHER">Other</option>
            </select>

            <br><br>

            <label for="description">
                Additional details (optional)
            </label>

            <br>

            <textarea id="description"
                      name="description"
                      rows="3"
                      maxlength="500"></textarea>

            <br><br>

            <button type="submit" class="button">
                Submit Report
            </button>

        </form>

    </div>
</c:if>


<h2>Comments</h2>

<div class="panel">

    <c:choose>
        <c:when test="${not empty comments}">

            <c:forEach var="comment" items="${comments}">
                <div class="comment">

                    <p>
                        <strong>
                            <c:out value="${comment.authorName}" />
                        </strong>
                    </p>

                    <p>
                        <c:out value="${comment.content}" />
                    </p>

                    <c:if test="${currentUser.id == comment.userId}">
                        <form action="${ctx}/posts/comment/delete"
                              method="post"
                              onsubmit="return confirm('Delete this comment?');">

                            <input type="hidden"
                                   name="commentId"
                                   value="${comment.id}">

                            <input type="hidden"
                                   name="postId"
                                   value="${post.id}">

                            <button type="submit" class="button">
                                Delete Comment
                            </button>
                        </form>
                    </c:if>

                </div>

                <hr>
            </c:forEach>

        </c:when>

        <c:otherwise>
            <p>No comments yet. Be the first to comment!</p>
        </c:otherwise>
    </c:choose>

    <h3>Write a comment</h3>

    <form action="${ctx}/posts/comment" method="post">

        <input type="hidden"
               name="postId"
               value="${post.id}">

        <label for="comment">Your comment</label>

        <br>

        <textarea id="comment"
                  name="content"
                  rows="3"
                  maxlength="1000"
                  required></textarea>

        <br><br>

        <button type="submit" class="button">
            Comment
        </button>

    </form>

</div>

<br>
<a href="${ctx}/posts">Back to Posts</a>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
