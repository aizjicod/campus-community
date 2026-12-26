# Profile and admin pages: what the backend must provide

All pages can also receive `message` or `errorMessage` (String). After a POST, redirect.

| URL | Method | Parameters in | Request attributes out / notes |
|---|---|---|---|
| `/profile` (`?id=` for someone else) | GET | `id` | `user` (User, no password hash), `postCount`, `followerCount`, `followingCount`, `isOwnProfile`, `isFollowing`, `posts` (list of maps: `id, title, content, categoryName, createdAt` (Date), `likeCount, commentCount, imageUrl` as on Home) |
| `/profile/edit` | GET | none | `user` (the current user) |
| `/profile/edit` | POST, multipart | `nickname, bio, avatar` (optional file) | Needs `@MultipartConfig`. Check type and size again. Update `currentUser` in the session. |
| `/profile/follow` | POST | `userId`, `action` = `follow` or `unfollow` | No self-follow. |
| `/auth/logout` | POST | none | Redirect to login. |
| `/admin?tab=reports` | GET | `tab` | `reports` (PENDING only; maps: `id, postId, postTitle, reporterName, reason, description, createdAt`) |
| `/admin?tab=users` | GET | `tab` | `users` (list of User) |
| `/admin?tab=categories` | GET | `tab` | `categories` (list of Category) |
| `/admin/reports` | POST | `reportId`, `action` = `hide` or `dismiss` | Set status, `handled_by`, `handled_at`. |
| `/admin/users` | POST | `userId`, `status` = `ACTIVE` or `DISABLED` | Admins cannot disable themselves. |
| `/admin/categories` | POST | `action` = `add`, `update` or `delete`; `id, name, description, sortOrder` | A category with posts cannot be deleted: set `errorMessage`. |

Forward to `views/profile/profile.jsp`, `views/profile/edit.jsp` or `views/admin/dashboard.jsp`.
`web.xml` already protects `/profile/*` and `/admin/*`.
