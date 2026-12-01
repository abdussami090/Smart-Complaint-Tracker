# Smart Complaint Tracker

A Java desktop application for recording and tracking complaints. It uses a Swing interface, Spring for dependency injection and transactions, Hibernate ORM for persistence, and MySQL for storage.

## Problem statement

Complaints can be difficult to follow when they are recorded in scattered documents or informal messages. This project provides a central place to submit complaints and maintain their status and resolution remarks.

## Features

- Sign in with an explicitly provisioned citizen or administrator account.
- Citizens can submit complaints with a title, category, priority, and description, and view complaints filed under their username.
- Administrators can view all complaints, update their status and remarks, and delete complaints.
- Store user passwords as BCrypt hashes; no demo accounts are created automatically.

## Technology and architecture

Java 17, Java Swing, Spring Framework, Hibernate ORM, MySQL, and Maven.

```text
Swing GUI -> Spring service -> Hibernate DAO -> MySQL
                               | 
                         Entity models
```

The GUI collects input and displays complaints. The service coordinates operations and transactions; DAO classes access the database; model classes represent users and complaints. `com.tracker.SmartComplaintTracker` is the application entry point.

## Requirements

- JDK 17 and Maven 3.9.x
- MySQL server and a graphical desktop environment
- A dedicated MySQL account and database

## Database setup

In a MySQL administrator session, create the database and a dedicated local account. Replace the placeholder with a strong unique password; do not commit it to the repository.

```sql
CREATE DATABASE smart_complaint_db;
CREATE USER 'complaint_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_UNIQUE_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON smart_complaint_db.* TO 'complaint_app'@'localhost';
```

Hibernate currently updates the schema at startup, so this example grants schema permissions. For a production setup, manage schema migrations separately, disable `hibernate.hbm2ddl.auto`, and reduce the account's privileges. Use a certificate-verified TLS connection for a remote database.

Set these environment variables securely in the session before running the application:

- `DB_URL`: for example, `jdbc:mysql://localhost:3306/smart_complaint_db`. If XAMPP uses port **3311**, use `3311` instead.
- `DB_USER`: the dedicated MySQL username.
- `DB_PASSWORD`: its password.

No accounts are created automatically. Existing plaintext passwords are rejected; back up the database and replace old accounts before using this version. Retain the same usernames and roles when recreating them if existing complaints must remain associated with those usernames.

## Build and run

From the project root:

```powershell
mvn clean package
java -jar target/SmartComplaintTracker-1.0-SNAPSHOT.jar --create-user <username> <ADMIN|CITIZEN>
java -jar target/SmartComplaintTracker-1.0-SNAPSHOT.jar
```

The account command requires an interactive console and prompts for a password without echo. Passwords must be at least 12 characters and at most 72 UTF-8 bytes. Run it for each account before signing in. Keep the provisioning command and database access restricted to trusted operators.

## Screenshots

Add screenshots of the login screen and complaint dashboard here after removing any real user data.

## Known limitations

- The application requires a running MySQL server and a desktop environment; startup and database integration depend on local configuration.
- Role restrictions are enforced by the desktop interface; service methods do not independently authorize each operation. This should be addressed before wider deployment.
- Accounts are provisioned through a local command; there is no account recovery or password reset interface.
- Hibernate automatically updates the schema. There is no managed migration process or automated test suite in the project.

## Future improvements

- Enforce authorization in the service layer and add automated integration tests.
- Add managed database migrations and account recovery.
- Improve validation and user feedback, and provide sanitized screenshots.

## Team contributions

This was developed as a team mini-project. Add contributor names and verified responsibilities with their permission before publication.
