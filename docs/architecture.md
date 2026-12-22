# Architecture

## Request path

```text
Browser
  → Filter      Is the user logged in? Is the user an administrator?
  → Servlet     Reads parameters, calls a service, chooses the page
  → Service     Checks the rules, opens the connection, controls transactions
  → DAO         Runs SQL with PreparedStatement
  → MySQL
Then: Servlet puts the result in the request and forwards to a JSP.
```

## What belongs where

| Layer | Does | Does not |
|---|---|---|
| JSP (`WEB-INF/views/`) | Shows data with EL and JSTL | Contain SQL or Java code |
| Servlet (`controller/`) | Reads the request, forwards or redirects | Contain SQL or business rules |
| Service (`service/`) | Validation, permissions such as "own posts only", transactions | Use `HttpServletRequest` |
| DAO (`dao/`) | SQL, and turning rows into JavaBeans | Open connections or decide rules |
| Model (`model/`) | Holds data, one bean per table | Contain logic |
| Filter (`filter/`) | Checks login and role for groups of URLs | Load page data |
| Util (`util/`) | Shared helpers | Belong to one feature |

## Adding a feature

Copy the category list. For a new feature you normally add:

1. `dao/PostDao.java`: methods that take a `Connection` as the first parameter.
2. `service/PostService.java`: opens the connection with `DBUtil.getConnection()`.
3. `controller/PostListServlet.java`: with `@WebServlet("/posts")`.
4. `WEB-INF/views/posts/list.jsp`: starts with the shared header and ends with the shared footer.

JSPs in `WEB-INF` cannot be opened directly in the browser. They always need a servlet.

## URLs

| URL | Module | Access |
|---|---|---|
| `/` | Home | Everyone |
| `/health` | Health check | Everyone |
| `/categories` | Home | Everyone |
| `/auth/*` | Authentication | Everyone |
| `/profile/*` | Profile and follows | Logged in |
| `/posts/*` | Posts, comments, likes, favorites, reports | Logged in |
| `/admin/*` | Administration | Administrators |

Access is configured in `web.xml`. Use GET to show a page and POST to change data. After a successful POST, redirect, so that refreshing the page does not send the form twice.

## Shared agreements

- **Logged-in user:** use `SessionUtil.getCurrentUser(request)` in Java and `${sessionScope.currentUser}` in a JSP.
- **Login and logout:** use `SessionUtil.login` and `SessionUtil.logout`.
- **Passwords:** use `PasswordUtil.hash` and `PasswordUtil.verify`.
- **Links in JSPs:** start with `${ctx}`, which `header.jspf` defines. Without it, links break because the site runs under `/campus-community`.
- **User text in JSPs:** always print it with `<c:out value="${...}" />`. This prevents script injection (XSS).
- **Dates:** beans use `java.util.Date`, because JSTL's `<fmt:formatDate>` does not support `LocalDateTime`.
- **Errors:** DAOs and services throw `SQLException`. The servlet wraps it in a `ServletException`, and Tomcat logs it and shows the shared error page.

## Transactions

When a feature changes several tables, the service uses one connection for all of them:

```java
try (Connection connection = DBUtil.getConnection()) {
    connection.setAutoCommit(false);
    try {
        long postId = postDao.insert(connection, post);
        postImageDao.insertAll(connection, postId, images);
        connection.commit();
    } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
    }
}
```

## Uploaded images

The posts module will implement uploads. The agreed design:

1. Files are saved in the folder from `AppConfig.get("upload.dir")`, outside the deployed application. Tomcat replaces the application folder on each deployment, which would delete images stored there.
2. MySQL stores only the relative path, such as `posts/2026/12/3f2a.jpg`.
3. The server creates a new random file name, and checks file size and that the file is really an image.
4. A servlet at `/uploads/*` sends the images. It must reject paths that leave the upload folder, such as `../`.

## Before a public release

- Forms that change data need a CSRF token.
- The site needs HTTPS, and the session cookie needs the `secure` setting.
- `DBUtil` opens a new connection each time. This is fine for coursework. For many users, replace it with a connection pool; only `DBUtil` has to change.
