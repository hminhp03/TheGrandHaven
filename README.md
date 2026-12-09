# The Grand Haven — FAL26 · ISP392 · IS2005-EIS · Group 4

Resort and spa management system (Java Servlet/JSP on Tomcat 10.1, SQL Server). Architecture: MVC + Service + DAO
([ADR-001](03-Design/ADR-001_MVC-Pattern.md)), naming and coding rules in [Coding-Convention](03-Design/Coding-Convention.md).

| Folder | Content |
|--------|---------|
| `00-Policy/` | Phase policies (ADR, TDS, test spec) |
| `02-Requirement/` | Use cases, activity/ER diagrams, screen flow, workflows |
| `03-Design/` | ADR-001, Coding-Convention, Figma exports, **`Database/resort.sql`** (the single database script) |
| `04-Implement/` | Technical and test specifications per module (M1–M6) |
| `05-Development/TheGrandHeaven/` | The web application (NetBeans/Ant project) — see its [README](05-Development/TheGrandHeaven/README.md) |
| `07-Reports/`, `08-Document-References/` | Reports and reference material |

Quick start: run `03-Design/Database/resort.sql` (drops and recreates `TheGrandHaven`), then *Clean and Build* the project in
NetBeans and open `http://localhost:8080/TheGrandHeaven_Old/`. Details, demo accounts and module hand-overs are in the project README.
