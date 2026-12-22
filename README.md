# Campus Community (校园兴趣社区系统)

A social website for university students: share campus life, publish posts with pictures, comment, like, bookmark and follow other students.

This is the **starting skeleton**. The homepage, health check, database connection and one example feature (the category list) are in place. The social features are still to be built.

**Technology:** Java 11, Maven, Tomcat 9, Servlet 4.0.1 (`javax.servlet`), JSP 2.3, JSTL 1.2, MySQL 8, JDBC.

## 1. Install the tools

| Tool | Version | Check |
|---|---|---|
| JDK | 11 or later (the code is compiled for Java 11) | `java -version` |
| Maven | 3.6.3 or later | `mvn -version` |
| MySQL | 8.0.16 or later | `mysql --version` |
| Tomcat | **9.x only** | see its folder name |
| Git | any recent version | `git --version` |

> Tomcat 10 and later do not work. They use `jakarta.servlet`, and this project uses `javax.servlet`.

## 2. Clone the project

```bash
git clone https://github.com/<owner>/campus-community.git
cd campus-community
```

## 3. Create the database

```bash
mysql -u root -p --default-character-set=utf8mb4 < database/schema.sql
mysql -u root -p --default-character-set=utf8mb4 < database/sample-data.sql
```

In Windows PowerShell, `<` does not work. Use Command Prompt or Git Bash, or run the files in MySQL Workbench.

Then create a MySQL account for the application. Open `mysql -u root -p` and run this with your own password:

```sql
CREATE USER 'campus_app'@'localhost' IDENTIFIED BY 'your-own-password';
GRANT SELECT, INSERT, UPDATE, DELETE ON campus_community.* TO 'campus_app'@'localhost';
```

## 4. Add your local settings

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Open `db.properties` and set `db.password` and `upload.dir`. Git ignores this file, so your password stays on your computer.

> The built WAR contains your `db.properties`. Do not send your WAR to other people.

## 5. Build

```bash
mvn clean package
```

This runs the tests and creates `target/campus-community.war`.

## 6. Run

**With Tomcat directly**

1. Copy `target/campus-community.war` into Tomcat's `webapps` folder.
2. Start Tomcat: `bin/startup.sh` (macOS, Linux) or `bin\startup.bat` (Windows). If macOS says "permission denied", run `chmod +x bin/*.sh` first.

**With IntelliJ IDEA Ultimate**

1. Open the project folder and let Maven import finish.
2. Run > Edit Configurations > + > Tomcat Server > Local, and select your Tomcat 9 folder.
3. On the Deployment tab, add the artifact `campus-community:war exploded`.
4. Set the application context to `/campus-community` and press Run.

## 7. Check that it works

| Address | Expected result |
|---|---|
| http://localhost:8080/campus-community/ | Homepage, with "Database: Connected" |
| http://localhost:8080/campus-community/health | `{"application":"UP","database":"UP"}` |
| http://localhost:8080/campus-community/categories | Ten categories, with readable Chinese text |

## Common problems

| Problem | What to do |
|---|---|
| "Database: Not connected" | Read the Tomcat log. Check that MySQL is running and `db.properties` is correct, then **rebuild and redeploy**. |
| Every page is 404 | Check that you use Tomcat 9 and that `/campus-community` is in the address. |
| `Public Key Retrieval is not allowed` | On your own computer only, add `&allowPublicKeyRetrieval=true` to `db.url`. |
| Port 8080 is in use | Stop the other program, or change the port in Tomcat's `conf/server.xml`. |
| Maven downloads are very slow in China | Add the Aliyun mirror (`https://maven.aliyun.com/repository/public`) to `~/.m2/settings.xml`. |
| Chinese text shows as `???` | Import the SQL again with `--default-character-set=utf8mb4`. Reset the database first (see `database/README.md`). |

## Where does my code go?

```text
campus-community/
├── docs/                      Project documentation
├── database/                  Schema and sample data
├── uploads/                   Uploaded images (contents not in Git)
├── pom.xml                    Maven dependencies and build
└── src/
    ├── main/java/com/campuscommunity/
    │   ├── controller/        Servlets
    │   ├── service/           Business logic and validation
    │   ├── dao/               SQL and JDBC
    │   ├── model/             JavaBeans, one per table
    │   ├── filter/            Login and administrator checks
    │   └── util/              Database, passwords, session, settings
    ├── main/resources/        db.properties.example
    ├── main/webapp/
    │   ├── index.jsp          Homepage
    │   ├── assets/            css/, js/, images/
    │   └── WEB-INF/
    │       ├── web.xml        Filters, error pages, session settings
    │       └── views/         auth/ home/ profile/ posts/ admin/ common/
    └── test/java/             Unit tests
```

To see how the layers connect, follow the category list: `CategoryListServlet` → `CategoryService` → `CategoryDao` → `views/home/categories.jsp`.

## Documentation

- [Requirements](docs/requirements.md)
- [Architecture](docs/architecture.md)
- [Database design](docs/database-design.md)
- [Team responsibilities](docs/team-responsibilities.md)
- [Team workflow: branches, Pull Requests, reviews](docs/team-workflow.md)
