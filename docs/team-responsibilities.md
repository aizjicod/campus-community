# Team responsibilities

Write names in the table at the first team meeting. One person can own several modules. The owner makes sure the module is finished; others can still help.

| Module | Owner | Main files | Tables |
|---|---|---|---|
| Frontend and shared layout | _name_ | `assets/`, `views/common/`, `index.jsp` | none |
| Authentication | _name_ | `/auth/*`, `views/auth/`, `filter/`, `SessionUtil` | `users` |
| Profile and follows | _name_ | `/profile/*`, `views/profile/` | `users`, `follows` |
| Posts and images | _name_ | `/posts/*`, `views/posts/`, `/uploads/*` | `posts`, `post_images` |
| Interaction | _name_ | Comments, likes, favorites, reporting | `comments`, `likes`, `favorites`, `reports` |
| Administration | _name_ | `/admin/*`, `views/admin/` | `reports`, `categories`, `users` |
| Database and repository | _name_ | `database/`, `pom.xml`, `web.xml`, merging | all |

## Frontend and backend

Before work on a page starts, its frontend and backend developers agree on:

1. The URL and whether it is GET or POST.
2. The names of the form fields.
3. The names of the request attributes the JSP receives, for example `categories`, a list of `Category`.

Write this in the GitHub Issue. The JSP and the servlet can then be built at the same time.

## Suggested order

1. Authentication, because other modules need a logged-in user.
2. Posts and images, and profiles.
3. Comments, likes, favorites, follows and reports.
4. Administration, then testing and polishing together.

## Shared files

Tell the team before changing these, because every module uses them: `pom.xml`, `web.xml`, `schema.sql`, `model/`, `util/`, `views/common/` and `style.css`.
