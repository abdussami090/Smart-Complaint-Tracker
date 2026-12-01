# Smart Complaint Tracker

A Java desktop application for registering, viewing, and managing complaints. It uses **Swing** for the user interface, **Spring** for dependency injection and transactions, **Hibernate** for persistence, and **MySQL** for storage.

**Project type:** Academic team mini-project  
**Java version:** 17  
**Status:** Source published privately; application startup, database integration, and a downloadable release are pending verification.

## Problem Statement

Complaints recorded in scattered documents or informal messages can be difficult to follow up. Smart Complaint Tracker provides a centralized desktop interface to register complaints, monitor their status, and record resolution remarks.

## Features

### Citizen

- Sign in with an explicitly provisioned citizen account.
- Register a complaint with a title, category, priority, and description.
- View complaints submitted under the signed-in username.
- Check complaint status and resolution remarks.

### Administrator

- Sign in with an administrator account.
- View registered complaints.
- Update complaint status and resolution remarks.
- Delete complaint records.

### Technical Features

- Java Swing desktop UI.
- Spring dependency injection and transaction management.
- Hibernate ORM with MySQL persistence.
- Separate model, DAO, service, and GUI layers.
- BCrypt password hashing and command-line account provisioning.
- Maven build with a packaged JAR.
- Service-layer role checks backed by authenticated sessions.

## Technology Stack

| Technology | Purpose |
| --- | --- |
| Java 17 | Application logic |
| Java Swing | Desktop user interface |
| Spring Framework | Dependency injection and transactions |
| Hibernate ORM | Database persistence |
| MySQL | Relational database |
| Maven | Dependencies and packaging |
| BCrypt | Password hashing |

## Architecture

```mermaid
flowchart TD
    GUI["Swing GUI"] --> SERVICE["Spring service layer"]
    SERVICE --> DAO["Hibernate DAO layer"]
    DAO --> DB[("MySQL database")]
    SERVICE --> MODEL["User and Complaint models"]
    DAO --> MODEL
```

`com.tracker.SmartComplaintTracker` is the application entry point. The Swing GUI handles user interaction; the service layer coordinates operations and transactions; DAO classes perform database access; entity models represent users and complaints.

## Requirements

- JDK 17
- Maven 3.9.x
- MySQL server
- A desktop environment capable of running Java Swing
- A dedicated MySQL database and account

Check the installed tools:

```bash
java -version
mvn -version
```

## Local Setup

### 1. Clone the repository

```bash
git clone https://github.com/abdussami090/Smart-Complaint-Tracker.git
cd Smart-Complaint-Tracker
```

The repository is currently private, so cloning requires authorized GitHub access.

### 2. Prepare the database

In a MySQL administrator session, run:

```sql
CREATE DATABASE IF NOT EXISTS smart_complaint_db;

CREATE USER 'complaint_app'@'localhost'
IDENTIFIED BY 'REPLACE_WITH_A_STRONG_UNIQUE_PASSWORD';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON smart_complaint_db.*
TO 'complaint_app'@'localhost';
```

Replace the placeholder with a unique password. These schema-level permissions support the **current local development setup**, which lets Hibernate update the schema automatically. A production system should use managed migrations and a more restricted database account.

### 3. Set environment variables

The application reads the following values:

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC connection URL |
| `DB_USER` | MySQL username |
| `DB_PASSWORD` | MySQL password |

For example, in a Windows PowerShell session:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/smart_complaint_db"
$env:DB_USER = "complaint_app"
$env:DB_PASSWORD = Read-Host "Enter your local database password"
```

If your MySQL server uses port **3311**, replace `3306` with `3311` in `DB_URL`. Use a trusted local terminal when entering credentials. Never commit real passwords or local configuration files to Git.

### 4. Build

```bash
mvn clean package
```

The Maven build passed locally with Java 17 and generates a shaded JAR at `target/SmartComplaintTracker-1.0-SNAPSHOT.jar`. The packaged application's startup still needs to be tested with a configured database.

### 5. Provision accounts

No default user accounts are created automatically. Create an account from a trusted local terminal:

```bash
java -jar target/SmartComplaintTracker-1.0-SNAPSHOT.jar --create-user demo_citizen CITIZEN
```

Create an administrator account separately:

```bash
java -jar target/SmartComplaintTracker-1.0-SNAPSHOT.jar --create-user demo_admin ADMIN
```

The provisioning command prompts for a password without echoing it. Passwords must have **at least 12 characters** and be no more than **72 UTF-8 bytes**. Old plaintext passwords are rejected; back up and migrate existing accounts before using this version.

### 6. Run the application

```bash
java -jar target/SmartComplaintTracker-1.0-SNAPSHOT.jar
```

The Java Swing window should open after a successful database connection. Account provisioning, GUI startup, and complaint workflows have **not yet been verified end-to-end** against an isolated MySQL database. Both JAR commands were checked against an intentionally unreachable synthetic address and reached the expected connection failure.

## Screenshots

Sanitized screenshots will be added after local verification. See [the capture plan and demo script](docs/DEMO.md):

- Login screen
- Citizen dashboard and complaint form
- Administrator dashboard
- Complaint status and resolution update

Use fictional test accounts and complaints in all public screenshots.

## Testing Status

| Check | Status |
| --- | --- |
| Maven clean test | Passed: 9 tests, 0 failures, 0 errors, 0 skipped |
| Maven clean package and shaded JAR | Passed; manifest and key resources inspected |
| JAR startup with MySQL | Not yet verified |
| Citizen and administrator login | Not yet verified |
| Complaint creation, viewing, updates, and deletion | Not yet verified end-to-end |
| Database integration tests | Not yet added |

## Known Limitations

- A running MySQL server and graphical desktop are required.
- Service-layer operations check authenticated sessions and roles. These checks cannot protect against a user who controls the client or has direct database access.
- The client connects directly to MySQL; this architecture is intended for a controlled local demonstration, **not an internet-facing multi-user production deployment**.
- There is no account-recovery or password-reset interface.
- Hibernate currently updates the schema automatically; there is no managed migration process.
- Automated integration tests and a verified downloadable release are pending.

## Planned Improvements

- Add isolated MySQL integration tests and verify the desktop workflows.
- Replace automatic schema updates with managed migrations.
- Improve input validation and error feedback.
- Add account recovery and simplified desktop distribution.
- Add screenshots and a short demonstration video.

## Team Contributions

This was developed as an academic **team mini-project**. Contributor names and verified individual responsibilities will be added with the team's permission before public publication.

## Repository and Release

- **Source code:** [Smart Complaint Tracker on GitHub](https://github.com/abdussami090/Smart-Complaint-Tracker)
- **Public downloadable release:** Not yet available. A release will be created only after startup, database integration, and authorization have been tested.

---

**Smart Complaint Tracker** demonstrates desktop UI development, layered Java architecture, ORM-based persistence, and complaint-management workflows.
