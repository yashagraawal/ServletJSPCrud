# ServletJSPCrud

Simple POC CRUD application using **Jakarta Servlet + JSP + JDBC** (no Spring/Hibernate). It manages `users` records and is packaged as a WAR for **JBoss EAP 8.1**.

## Key Files and Purpose

- `pom.xml`: Maven build config and WAR packaging.
  - `dependencies`: Servlet/JSP APIs and MySQL JDBC driver.
  - `maven-compiler-plugin properties`: Java source/target version (17).
  - `maven-war-plugin`: WAR artifact creation.

- `src/main/webapp/WEB-INF/web.xml`: Servlet app descriptor.
  - `servlet (crudController)`: Registers `CrudController`.
  - `init-param (dataSourceJndi)`: JNDI datasource name used for DB connections.
  - `servlet-mapping`: Maps `/users` and `/users/*` routes.
  - `welcome-file-list`: Opens `/users` by default.

- `src/main/webapp/WEB-INF/jboss-web.xml`: JBoss deployment descriptor.
  - `context-root`: Application URL path (`/ServletJSPCrud`).

- `src/main/java/org/servletjspcrud/CrudController.java`: Front controller servlet.
  - `init`: Looks up `DataSource` from JNDI.
  - `doGet`: Loads user list/edit user and forwards to JSP.
  - `doPost`: Handles create/update/delete then redirects.

- `src/main/java/org/servletjspcrud/UserService.java`: JDBC service layer.
  - `getAll/getById/create/update/delete`: SQL CRUD operations.

- `src/main/java/org/servletjspcrud/Users.java`: Plain model/DTO class for user data.

- `src/main/webapp/WEB-INF/views/index.jsp`: UI page with user form + table.

## Notes on Reference Files

This project is intentionally raw Servlet/JSP. Files like `dispatch-servlet.xml` and `persistence.xml` are **not used** here.
Transactions use JDBC default auto-commit because no `setAutoCommit(false)`, `commit()`, or `rollback()` is implemented in `UserService`.
Each write (`INSERT`/`UPDATE`/`DELETE`) commits as a single independent transaction, so there is no multi-step transactional boundary in application code.

## Required Local Changes (for your machine)

1. Configure JBoss datasource with JNDI name:
   - `java:jboss/datasources/MysqlDS`
2. Ensure JBoss runs on Java 17 (or compile target must match server Java version).
3. Update DB host/user/password inside JBoss datasource config.
4. If you use a different datasource JNDI name, update:
   - `src/main/webapp/WEB-INF/web.xml` -> `dataSourceJndi` value.

## DB Queries Required

```sql
CREATE DATABASE IF NOT EXISTS servlet_jsp_crud;
USE servlet_jsp_crud;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  age INT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  location VARCHAR(150) NULL
);
```

Optional sample data:

```sql
INSERT INTO users (name, age, email, location)
VALUES ('Demo User', 28, 'demo@example.com', 'Bangalore');
```

## Build and Deploy

```bash
mvn clean package
```

Deploy generated WAR to JBoss EAP 8.1 deployments folder.
