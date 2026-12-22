# Requirements

**Status: draft.** This list was derived from the project brief and the database tables. The team should confirm it before starting work.

## Users

- **Visitor:** not logged in
- **Student:** logged in, role `USER`
- **Administrator:** role `ADMIN`

## Functional requirements

| ID | Module | Requirement |
|---|---|---|
| A1 | Authentication | A visitor can register with a unique username and email |
| A2 | Authentication | A user can log in and log out |
| A3 | Authentication | A disabled account cannot log in |
| U1 | Profile | A student can view profiles and edit their own nickname, bio and avatar |
| U2 | Profile | A student can follow and unfollow others, but not themselves |
| P1 | Posts | A student can publish a post with a title, text, category and images |
| P2 | Posts | A student can edit and delete only their own posts |
| P3 | Posts | A student can view the newest posts and filter them by category |
| I1 | Interaction | A student can comment on a post |
| I2 | Interaction | A student can like and favorite a post once each, and undo it |
| I3 | Interaction | A student can report a post once, with a reason |
| M1 | Administration | An administrator can review reports and hide posts |
| M2 | Administration | An administrator can disable and enable accounts |
| M3 | Administration | An administrator can manage categories |

## Non-functional requirements

- Passwords are stored only as salted hashes.
- All SQL uses prepared statements.
- Pages work on phones and computers.
- Chinese text and emoji are stored and shown correctly.
- Lists of posts and comments are split into pages.

## Questions for the team

- Can visitors read posts? The skeleton currently requires login for `/posts/*`.
- What are the limits for image size, image type and images per post?
- Is registration limited to university email addresses?

## Not in the skeleton

None of the requirements above are implemented yet. The skeleton only provides the structure they will use.
