## What does this change?

## How did you test it?

## Checklist

- [ ] `mvn clean package` succeeds
- [ ] I opened the affected pages in Tomcat 9
- [ ] No passwords, `db.properties` or uploaded images are included
- [ ] SQL is only in `dao/` and uses `PreparedStatement`
- [ ] User text in JSPs is printed with `<c:out>`
- [ ] If the schema changed, `schema.sql`, the JavaBean and `docs/database-design.md` are updated
