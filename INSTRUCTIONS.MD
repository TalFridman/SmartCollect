# SmartCollect — Production Deployment Instructions

These instructions are for anyone who receives this project as a zip file and needs to bring it up in a production environment for the first time.

All changes are made exclusively in:
```
src/main/resources/application.properties
```

---

## Background: DDL-Auto Modes

| Mode | What it does | When to use |
|---|---|---|
| `create-drop` | Drops and recreates all tables on every startup. All data is lost on shutdown. | Development / testing only |
| `create` | Creates tables on first startup. Does **not** drop them on shutdown. Data survives restart. | **First production run** — to initialize the schema |
| `update` | Updates the schema to match entities without dropping existing data. | Re-deployments when the schema may have changed |
| `validate` | Only checks that the schema matches the entities. Throws an error if there is a mismatch. Does not modify anything. | **Stable production** — once the schema is confirmed correct |

---

## Step 1 — First Run (create schema + seed demo data)

**No changes required.** The file as received is already configured for the first run:

```properties
spring.profiles.active=default,initDemoes
#spring.profiles.active=default

#spring.jpa.hibernate.ddl-auto=create-drop
#spring.jpa.hibernate.ddl-auto=update
spring.jpa.hibernate.ddl-auto=create
#spring.jpa.hibernate.ddl-auto=validate
```

- `initDemoes` is active → demo data will be seeded automatically on startup
- `create` is active → the database schema will be created on first startup and data will persist after shutdown

**Start the server.** Verify it started correctly and the data is present before continuing.

---

## Step 2 — Subsequent Runs (preserve data, validate schema)

Once the server has run once and the schema and data are in place, make the following two changes in `application.properties` before restarting:

**1. Disable demo data initialization** (prevents re-seeding on every restart):
```properties
# Comment out this line:
#spring.profiles.active=default,initDemoes

# Uncomment this line:
spring.profiles.active=default
```

**2. Switch from `create` to `validate`** (schema is no longer modified on startup):
```properties
# Comment out this line:
#spring.jpa.hibernate.ddl-auto=create

# Uncomment this line:
spring.jpa.hibernate.ddl-auto=validate
```

After both changes the relevant section should look like this:
```properties
#spring.profiles.active=default,initDemoes
spring.profiles.active=default

#spring.jpa.hibernate.ddl-auto=create-drop
#spring.jpa.hibernate.ddl-auto=update
#spring.jpa.hibernate.ddl-auto=create
spring.jpa.hibernate.ddl-auto=validate
```

**Restart the server.** The data from Step 1 is preserved. The server will validate the schema on startup and refuse to start if there is a mismatch.

---

## When to use `update` instead of `validate`

Use `update` if you re-deploy a new version of the code that changes an entity (adds a column, renames a field, etc.). It will migrate the schema without dropping data. Once you have confirmed the migration is correct, switch back to `validate`.

---

## Summary

| Step | `spring.profiles.active` | `ddl-auto` | Purpose |
|---|---|---|---|
| First run | `default,initDemoes` | `create` | Create schema + seed data |
| Production | `default` | `validate` | Preserve data, verify schema |
| Re-deploy with schema change | `default` | `update` | Migrate schema, preserve data |
