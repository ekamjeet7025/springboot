# DevConnect Lab 01 • Group B

Ekamjeet Singh · Section B
Based on the [Group B starter](https://github.com/ayushsharmasst/DevConnectGroupB) at a56fd3e.

## Run locally

Use JDK 17 and PostgreSQL. Create a local login and database in psql as an administrator if needed.
The password prompt keeps the password out of command history.

```sql
CREATE ROLE devconnect_b LOGIN;
\password devconnect_b
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

Set DB_PASSWORD in the IntelliJ run configuration for DevConnectApplication.
DB_USER defaults to devconnect_b and DB_URL defaults to jdbc:postgresql://localhost:5432/devconnectB.
For a different database, set both variables in that configuration. Run the main class,
or set the same variables in your shell and run `.\mvnw.cmd spring-boot:run` on Windows
(`./mvnw spring-boot:run` on Unix). Hibernate updates the schema on startup.
Check GET http://localhost:8080/health.

## API

Use JSON request bodies for POST, PUT and PATCH. Replace RESOURCE below with
`developers` or `projects`. All paths start with `/api/v1`.

| Method | Path | Result |
| --- | --- | --- |
| POST | /RESOURCE | Create, 201 |
| GET | /RESOURCE | All records, 200 |
| GET | /RESOURCE/{id} | One record, 200 |
| PUT | /RESOURCE/{id} | Full replacement, 200 |
| PATCH | /RESOURCE/{id} | Partial update, 200 |
| GET | /RESOURCE/search?skill=Java | Exact case-insensitive skill name, 200 |
| GET | /projects/developer/{developerId} | Projects owned or joined by the developer, 200 |

**Developer** requires name, email, phoneNumber and bio (nonblank strings).
Optional fields are city, yearsOfExperience (0–60), gitHubUrl, linkedInUrl and skillIds
(an array of existing skill IDs). Email, phone number and non-null profile URLs are unique.
Repeated skill IDs are treated as one.

**Project** requires title, description, status (OPEN, IN_PROGRESS, COMPLETED or CANCELLED)
and ownerId. Optional memberIds lists other developers. New members become contributors.
Retained members keep their roles and join times. A project matches the skills of
its owner or any member because Group B stores skills on developers.

POST and PUT share the same required fields. PUT clears omitted optional values and
collections. PATCH keeps omitted and null fields, replaces supplied arrays, and clears
a collection with []. Responses contain the writable fields plus developerId or projectId,
createdAt and updatedAt. Lists return arrays of these DTOs with each match once, or [].
IDs and timestamps are generated on the server. Invalid input returns 400, unknown resource
or related IDs return 404, and duplicate developer details, repeated members or an owner
listed as a member return 409.

## Reproduce the checks

Use a disposable database. After startup, connect to it as the app user and run

```sql
INSERT INTO skills (name, category) VALUES ('Java', 'Language') ON CONFLICT DO NOTHING;
SELECT id FROM skills WHERE name = 'Java';
```

From the project root, substitute the returned ID in PowerShell and run with Python 3.

```powershell
$env:JAVA_SKILL_ID = "1"
python checks/lab01.py
```

The script creates sample records and checks both modules, including PUT, PATCH,
skill hits and misses, ownership, membership, rollback on invalid IDs, conflicts and response fields.
For a different port set API_URL to the server root. Restart the app using the same database
and GET the two paths printed by the script under /api/v1. Check the updated bio, completed
status and member IDs.

Verified locally with Java 17, Spring Boot 4.1.2 and PostgreSQL 19. All 30 HTTP checks passed,
followed by three successful reads after restarting the application. The local build used
javac with cached dependencies because offline Maven lacked plugin dependencies.
