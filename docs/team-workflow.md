# Team workflow

- `main` always builds and runs. Nobody pushes to it directly.
- Each task has its own branch: `feature/<feature-name>`, for example `feature/user-login`.
- Code reaches `main` only through a Pull Request that a teammate has reviewed.

## First upload (one person, once)

Create an **empty** repository on GitHub, without a README or `.gitignore`. Then, in the project folder:

```bash
git init -b main
git add .
git status        # db.properties must NOT be in this list
git commit -m "Add initial project skeleton"
git remote add origin https://github.com/<owner>/campus-community.git
git push -u origin main
```

Then, on GitHub:

1. Settings > Collaborators: invite the team.
2. Settings > Branches (or Rules): protect `main`, require a Pull Request and require 1 approval. For a private repository this may need a paid or education plan. If it is not available, follow the rule by agreement.

## Every task

**1. Start from the newest `main`**

```bash
git switch main
git pull
git switch -c feature/user-login
```

**2. Work in small commits**

```bash
git status
git add src/main/java/com/campuscommunity/controller/LoginServlet.java
git commit -m "Add login form handling"
```

**3. Bring in your teammates' changes before the Pull Request**

```bash
git fetch origin
git merge origin/main
mvn clean package
```

**4. Push and open a Pull Request into `main`**

```bash
git push -u origin feature/user-login
```

**5. After the merge, clean up**

```bash
git switch main
git pull
git branch -d feature/user-login
```

If you used "Squash and merge" on GitHub, Git may refuse the last command. Check that the Pull Request is merged, then use `git branch -D feature/user-login`.

## Solving a merge conflict

1. `git status` lists the files with conflicts.
2. Open each file and find `<<<<<<<`, `=======` and `>>>>>>>`. Keep the correct code and delete these markers. Ask the other author if you are unsure.
3. Run `mvn clean package`.
4. Finish with `git add <file>` and `git commit`.

To stop and return to the state before the merge, run `git merge --abort`.

## Reviewing a Pull Request

- Does it do what the description says? Try it on your computer.
- Is the code in the correct layer? No SQL outside `dao/`.
- Does all SQL use `PreparedStatement` with `?` for values?
- Is user text printed with `<c:out>`?
- Can a user change another user's data? The service must check the owner.
- Are there passwords or uploaded files in the change?

Keep Pull Requests small, and try to review within one day.

## Commit messages

Start with a verb and say what changes: `Add comment form`, `Fix login redirect`, `Update database design`.

## If a password was committed

1. Change the password immediately. Deleting the file is not enough, because it stays in the Git history.
2. Tell the team.
3. Run `git rm --cached src/main/resources/db.properties` and commit.
