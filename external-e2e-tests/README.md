# SmartCollect External E2E Tests

Independent black-box HTTP test suite for the SmartCollect REST API v1.4.
Zero Spring context. Zero shared code with the main project.
This entire directory can be deleted without affecting the main project.

---

## What This Tests

| Area | What is verified |
|---|---|
| Users | Create, login, update; server-assigned systemID; immutable email |
| User validation | Password rules, blank fields, duplicate email, wrong credentials |
| Objects | CRUD, active/inactive filtering, pagination (410 on deprecated form) |
| Object search | byAlias, byAliasPattern, byType, byStatus, byLocation |
| Object authorization | OPERATOR creates; END_USER reads active-only; ADMIN blocked |
| Object relationships | Bind parent→child; get children/parents (paginated) |
| Commands | Invocation (END_USER only), stored in history, attributes preserved |
| Command validation | Null/blank name, wrong role (→ 403), inactive target (→ 404) |
| Admin users | Export (paginated, 410 deprecated), delete, role enforcement |
| Admin commands | Export (paginated, 410 deprecated), delete, role enforcement |

---

## Prerequisites

1. **JDK 25** — install and add to `PATH`, or configure `JAVA_HOME`.
   Gradle's toolchain support will attempt to auto-download it if absent.

2. **SmartCollect server running on port 8084.**
   From the main project root:
   ```
   docker compose up -d        # start PostgreSQL
   ./gradlew bootRun           # start the server (wait for "Started Application")
   ```

---

## Quick Start

**Windows:**
```bat
run-tests.bat
```

**Unix / macOS:**
```bash
./run-tests.sh
```

---

## Manual Run

```bash
./gradlew test                              # run all tests against localhost:8084
./gradlew test --info                       # verbose output
./gradlew test -Dbase.url=http://host:8084  # custom server URL
```

Override the server URL with the `BASE_URL` environment variable when using the scripts:
```bat
set BASE_URL=http://192.168.1.10:8084
run-tests.bat
```

---

## Test Reports

| Format | Path |
|---|---|
| HTML (human-readable) | `build/reports/tests/test/index.html` |
| XML (CI-compatible) | `build/test-results/test/` |

---

## Structure

```
src/test/java/e2e/
  TestConstants.java         — Base URL, system ID, test user credentials
  BaseTest.java              — Admin setup (@BeforeEach) and teardown (@AfterEach)
  model/                     — Plain Java POJOs mirroring the JSON wire format
  client/                    — Thin HTTP wrappers (UserApiClient, ObjectApiClient, ...)
  users/                     — User CRUD and validation tests
  objects/                   — Object CRUD, search, relationships, validation
  commands/                  — Command invocation and validation
  admin/                     — Admin export, delete, and role enforcement
```

---

## Teardown Order

Each test cleans the database via the ADMIN role in this order to avoid FK violations:
1. `DELETE /admin/commands`
2. `DELETE /admin/objects`
3. `DELETE /admin/users`

---

## Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `Connection refused` | Server not running | Start with `./gradlew bootRun` |
| All tests fail with 4xx | Wrong API-Version header | Tests hardcode `1.4`; ensure server is v1.4 |
| `testDeleteAllUsers_asAdmin_returns200` is the only failure | Admin teardown skipped intentionally | Expected — the test itself deletes users |
| Flaky failures on first run | Stale admin user from a crashed run | BaseTest handles this via login fallback |
| `401` where you expect success | Test password does not meet rules | All test passwords satisfy: ≥5 chars, ≥1 digit, ≥1 special char |

---

## Notes on API Version

Tests cover API version **1.4**.
Paginated GET endpoints called **without** `?size=` and `?page=` return **410 Gone** —
this is the intentional "deprecated form" behavior and several tests explicitly verify it.
