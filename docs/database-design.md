# Database design

The database is `campus_community`. All tables use InnoDB and utf8mb4. `database/schema.sql` is the exact definition; this page explains it.

## Relationships

```mermaid
erDiagram
    users ||--o{ posts : writes
    categories ||--o{ posts : groups
    posts ||--o{ post_images : has
    posts ||--o{ comments : receives
    users ||--o{ comments : writes
    users ||--o{ likes : gives
    posts ||--o{ likes : receives
    users ||--o{ favorites : saves
    posts ||--o{ favorites : receives
    users ||--o{ follows : "follows and is followed"
    users ||--o{ reports : submits
    posts ||--o{ reports : receives
```

## Tables

| Table | Contents | Important rules |
|---|---|---|
| `users` | Account, profile, password hash, role, status | Unique `username` and `email` |
| `categories` | Post categories | Unique `name` |
| `posts` | Title, text, status | Belongs to one user and one category |
| `post_images` | Relative image path and position | One image per position in a post |
| `comments` | Comment text | Belongs to one post and one user |
| `likes` | Who liked which post | Unique user and post |
| `favorites` | Who bookmarked which post | Unique user and post |
| `follows` | `follower_id` follows `following_id` | Unique pair; nobody can follow themselves |
| `reports` | Reason, status, who handled it | One report per user and post |

Every table has `id`, `created_at` and `updated_at`. MySQL fills in both timestamps.

## Decisions

**Accounts and posts are not deleted in normal use.** Set `users.status = 'DISABLED'` or `posts.status = 'DELETED'` instead. This keeps reports and comments understandable. Queries for normal pages must therefore include `status = 'PUBLISHED'`.

**Deleting rows.** If a post row is really deleted, its images, comments, likes, favorites and reports are deleted too. MySQL refuses to delete a user or category that is still in use. Image files on disk must be deleted by the application.

**The database enforces "only once".** The unique keys stop double likes even when two requests arrive together. The service should treat the duplicate-key error as "already liked".

**Counts are calculated.** Like and comment counts come from `COUNT(*)`, so they cannot become wrong.

## Indexes

| Index | Used for |
|---|---|
| `idx_posts_feed` | Newest published posts |
| `idx_posts_user` | Posts on a profile |
| `idx_posts_category` | Newest posts in a category |
| `idx_comments_post` | Comments under a post, in order |
| `idx_likes_post`, `idx_favorites_post` | Counts for a post |
| `idx_follows_following` | Followers of a user |
| `idx_reports_queue` | Open reports, oldest first |
