# Database scripts

| File | Purpose |
|---|---|
| `schema.sql` | Creates the `campus_community` database and its nine tables |
| `sample-data.sql` | Adds ten post categories |

Run them in this order from the project folder:

```bash
mysql -u root -p --default-character-set=utf8mb4 < database/schema.sql
mysql -u root -p --default-character-set=utf8mb4 < database/sample-data.sql
```

Check the result:

```bash
mysql -u root -p -e "SHOW TABLES FROM campus_community; SELECT COUNT(*) FROM campus_community.categories;"
```

You should see nine tables and the number 10.

## Reset your local database

**This deletes all data in your local `campus_community` database.** Run it, then run both scripts again:

```bash
mysql -u root -p -e "DROP DATABASE campus_community;"
```

## Changing the schema

`schema.sql` uses `CREATE TABLE IF NOT EXISTS`, so running it again does **not** change a table that already exists.

1. Agree on the change with the team first.
2. In one Pull Request, update `schema.sql`, the JavaBean in `model/` and `docs/database-design.md`.
3. Put the `ALTER TABLE` statement in the Pull Request description, so teammates can update without losing data.

Never commit real user data or passwords in SQL files.
