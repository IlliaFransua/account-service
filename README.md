# Account Service

<p>
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" />
  <img src="https://img.shields.io/badge/Spring-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring" />
  <img src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle" />
  <img src="https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white" alt="Hibernate" />
  <img src="https://img.shields.io/badge/H2_Database-4183C4?style=for-the-badge&logo=databricks&logoColor=white" alt="H2 Database" />
  <img src="https://img.shields.io/badge/MapStruct-F58220?style=for-the-badge" alt="MapStruct" />
  <img src="https://img.shields.io/badge/Lombok-9B30FF?style=for-the-badge" alt="Lombok" />
</p>

A secure REST API for a corporate payroll service, built with Spring Boot and Spring
Security. The service manages user accounts and roles, stores and serves employee salary
records, enforces a layered security model based on OWASP ASVS (Application Security Verification Standard), and logs
security-relevant events for audit.

The project was built in seven stages, from a bare API skeleton to a fully authorized,
audited, HTTPS-secured service, and it passes the full Hyperskill test suite for every stage.
The emphasis is on security engineering. The payroll domain is intentionally minimal and is
not the focus of this document.

## Tech stack

- Java, Spring Boot (Gradle build)
- Spring Web — REST endpoints
- Spring Security — HTTP Basic, stateless
- Spring Data JPA / Hibernate — persistence
- Bean Validation — request payload constraints
- H2 — file-based database
- MapStruct — entity/DTO mapping
- Lombok — boilerplate reduction

## Security

### Authentication

- HTTP Basic authentication with no sessions. The API is stateless, so every request carries
  its own credentials.
- User credentials are persisted in the database.
- The email address is the login. It is treated case-insensitively.
- Unauthenticated access to a protected resource returns **401 Unauthorized** rather than a
  redirect, keeping the API REST-consistent.
- Registration is open to anonymous callers. Every other endpoint requires authentication.
- There is no dedicated login or logout endpoint. Credentials are supplied on every request through the HTTP Basic
  `Authorization` header, and any unmatched request is denied by default.

### Password policy

- Minimum length of 12 characters, enforced on registration and on password change.
- Submitted passwords are checked against a breached-password list. A match is rejected, and
  the user is required to choose a non-breached password.
- Passwords are salted and hashed with BCrypt at a work factor of at least 13. Plaintext is
  never stored.
- On password change the new password must differ from the current one. Because the hash is
  salted, the candidate is checked against the stored hash through verification rather than by
  comparing hashes directly.

### Authorization and role model

Access control follows least privilege and deny-by-default: a new principal starts with the
minimal role set and gains nothing until a role is explicitly assigned. Access-control
attributes cannot be manipulated by end users.

Roles split into two disjoint groups that a single user may never combine:

- **Administrative:** Administrator
- **Business:** User, Accountant, Auditor

The first user to register becomes the **Administrator**. Every subsequent user receives the
**User** role. An administrator later grants business roles as needed. An administrative user
cannot hold a business role and vice versa, and violations are rejected.

Endpoint access by role:

| Endpoint                  | Method | Anonymous | User | Accountant | Administrator | Auditor |
|---------------------------|--------|:---------:|:----:|:----------:|:-------------:|:-------:|
| `/api/auth/signup`        | POST   |     ✔     |  ✔   |     ✔      |       ✔       |    ✔    |
| `/api/auth/changepass`    | POST   |     –     |  ✔   |     ✔      |       ✔       |    –    |
| `/api/empl/payment`       | GET    |     –     |  ✔   |     ✔      |       –       |    –    |
| `/api/acct/payments`      | POST   |     –     |  –   |     ✔      |       –       |    –    |
| `/api/acct/payments`      | PUT    |     –     |  –   |     ✔      |       –       |    –    |
| `/api/admin/user`         | GET    |     –     |  –   |     –      |       ✔       |    –    |
| `/api/admin/user/{email}` | DELETE |     –     |  –   |     –      |       ✔       |    –    |
| `/api/admin/user/role`    | PUT    |     –     |  –   |     –      |       ✔       |    –    |
| `/api/admin/user/access`  | PUT    |     –     |  –   |     –      |       ✔       |    –    |
| `/api/security/events`    | GET    |     –     |  –   |     –      |       –       |    ✔    |

### Account administration guardrails

The administrator manages the user lifecycle through the admin endpoints (list users, delete
user, grant/revoke roles, lock/unlock accounts), subject to protective rules:

- The administrator cannot delete themselves or have the administrator role removed.
- The administrator account cannot be locked.
- A user must always retain at least one role, so the last role cannot be removed.
- Removing a role the user does not hold, or referencing an unknown user or role, is rejected.

### Brute-force protection

After 5 consecutive failed logins the account is locked automatically. The failure counter
resets on a successful login. The lock produces the event chain
`LOGIN_FAILED → BRUTE_FORCE → LOCK_USER`. A locked account is restored by the administrator
through the access endpoint.

### Security event logging and audit

Security-relevant actions are persisted to an event log so they can later feed a SIEM (Security Information and Event
Management). Each event records the timestamp, action, the acting subject (or `Anonymous` when unknown), the
affected object, and the request path. Logged events:

- `CREATE_USER` — a user registered successfully.
- `CHANGE_PASSWORD` — a user changed their own password.
- `ACCESS_DENIED` — an authenticated user tried to reach a resource they lack rights for.
- `LOGIN_FAILED` — an authentication attempt failed.
- `GRANT_ROLE` — a role was granted to a user.
- `REMOVE_ROLE` — a role was revoked from a user.
- `LOCK_USER` — an account was locked, by an administrator or by brute-force protection.
- `UNLOCK_USER` — an administrator unlocked an account.
- `DELETE_USER` — an administrator deleted a user.
- `BRUTE_FORCE` — repeated failed logins tripped brute-force detection.

The **Auditor** role is a read-only business role dedicated to reviewing these events.

### Transport security

The service runs over HTTPS/TLS. Traffic is terminated with a PKCS12 (Public-Key Cryptography Standards) keystore. The
training build uses a self-signed certificate. A production deployment
would replace it with a certificate from a trusted CA.

## Business functionality

The payroll domain is intentionally thin and is described here only at a high level. Its full
specification lies outside the scope of this README.

- Accountants upload payroll records and issue corrective updates. An employee is identified
  by email, a record is scoped to a pay period, and salary is stored in cents. Uploads are
  transactional — a failure rolls the batch back.
- Employees retrieve their own payroll, optionally filtered by period, with amounts formatted
  for display.

## API surface

Required roles are in the access-control table above.

**Authentication**

- `POST /api/auth/signup` — register a new user and return the created account. The first
  registrant becomes the Administrator, and everyone after becomes a User.
- `POST /api/auth/changepass` — change the authenticated user's own password.

**Business**

- `GET /api/empl/payment` — the authenticated employee retrieves their own payroll, optionally
  filtered by pay period.
- `POST /api/acct/payments` — an accountant uploads a batch of payroll records as a single
  transaction.
- `PUT /api/acct/payments` — an accountant corrects the salary on an existing record.

**Administration**

- `GET /api/admin/user` — list all users with non-sensitive fields.
- `DELETE /api/admin/user/{email}` — delete a user.
- `PUT /api/admin/user/role` — grant or revoke a role.
- `PUT /api/admin/user/access` — lock or unlock a user account.

**Audit**

- `GET /api/security/events` — the auditor reads the full security event log.

## Build and run

```
./gradlew bootRun
```

The service listens over HTTPS on port `28852`. A self-signed PKCS12 keystore (`CN=accountant_service`) ships with the
project and is loaded automatically, so no certificate setup is required to run it.

## Origin

Built as the multi-stage **Account Service** project on the Hyperskill Java backend track.
