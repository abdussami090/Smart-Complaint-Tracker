# Synthetic demonstration and screenshot plan

Use a newly created, isolated test database and fictional accounts. Never capture passwords or real records. After setting DB_URL, DB_USER, and DB_PASSWORD for the test database, be aware that the committed Hibernate configuration automatically updates the schema at startup. Run `mvn clean package`, provision a citizen and an administrator using the README command, and launch the JAR. Sign in as the citizen and create a fictional complaint, then sign out and sign in as the administrator.

Capture these six views with Windows Snipping Tool, crop out unrelated windows, inspect each image for sensitive data, and save approved PNGs in `docs/screenshots/`:

1. Login screen (empty password field).
2. Citizen dashboard with fictional records.
3. Complaint registration form containing fictional text.
4. Complaint list showing fictional records.
5. Administrator dashboard with fictional records.
6. Status-update dialog with fictional remarks.

## 60–90 second demonstration script

- 0–10 seconds: Introduce the desktop complaint tracker and the problem it addresses.
- 10–25 seconds: Sign in as a fictional citizen and show the dashboard.
- 25–40 seconds: Enter and submit a fictional complaint, then show its pending status.
- 40–55 seconds: Sign out, sign in as a fictional administrator, and show the complaint list.
- 55–70 seconds: Update the complaint status and add fictional remarks.
- 70–90 seconds: Return to the citizen view to show the update, and briefly describe Java Swing, Spring, Hibernate, and MySQL. Explain that the application is a controlled academic demonstration.

## Manual verification

On an isolated database, verify account provisioning, stored BCrypt hashes, correct and incorrect login, citizen-only records, administrator status updates and deletion, nonexistent IDs, empty input, and connection errors. Do not use an existing real database. Record any failures separately; an automated unit-test pass does not verify these workflows.
