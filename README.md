# SmartCollect — Smart Waste Collection System

A Spring Boot REST API for managing smart waste collection operations.  
The system coordinates **bins**, **trucks**, and **collection routes** through a unified API built on top of a generic Object model.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.0.6 |
| Database | MongoDB (via Docker Compose) |
| Build Tool | Gradle 9 |
| API Docs | OpenAPI / Swagger UI |
| Testing | JUnit 5 · AssertJ · TestContainers |

---

## Getting Started

### Prerequisites
- Docker Desktop (running)
- JDK 25

### Run the application

Start MongoDB:
```bash
docker compose up -d
```

Start the server:
```bash
./gradlew bootRun
```

The server starts on **port 8084**.  
Swagger UI: `http://localhost:8084/swagger-ui.html`

### Run the tests
```bash
./gradlew test
```

Tests use TestContainers — Docker must be running. The test suite spins up its own isolated MongoDB container automatically.

---

## API Overview

All endpoints require the `API-Version: 1.3` header.  
Base path: `/ambient-invisible-intelligence`

### Users — `/users`

| Method | Path | Description |
|---|---|---|
| POST | `/users` | Register a new user |
| GET | `/users/login/{systemID}/{userEmail}?password=` | Login |
| PUT | `/users/{systemID}/{userEmail}?password=` | Update user profile |

### Objects — `/objects`

| Method | Path | Description |
|---|---|---|
| POST | `/objects` | Create an object (Bin / Truck / Route) |
| GET | `/objects/{systemID}/{objectId}` | Get object by ID |
| GET | `/objects` | Get all objects |
| PUT | `/objects/{systemID}/{objectId}` | Update an object |
| PUT | `/objects/{parentSystemID}/{parentObjectId}/children` | Bind child to parent |
| GET | `/objects/{parentSystemID}/{parentObjectId}/children` | Get children of an object |
| GET | `/objects/{childSystemID}/{childObjectId}/parents` | Get parents of an object |

### Commands — `/commands`

| Method | Path | Description |
|---|---|---|
| POST | `/commands` | Invoke a command on a target object |

### Admin — `/admin`

| Method | Path | Description |
|---|---|---|
| DELETE | `/admin/users` | Delete all users |
| DELETE | `/admin/objects` | Delete all objects |
| DELETE | `/admin/commands` | Delete all commands |
| GET | `/admin/users` | Export all users |
| GET | `/admin/commands` | Export all commands history |

---

## Data Models

### UserWithPasswordBoundary (request — create/update)
```json
{
  "email": "user@example.com",
  "password": "Secur3!",
  "role": "END_USER",
  "username": "John Doe",
  "avatar": "J"
}
```
Roles: `ADMIN` · `OPERATOR` · `END_USER`

Password rules: minimum 5 characters, at least one digit, at least one special character.

### UserBoundary (response)
```json
{
  "userId": { "systemID": "2026b.tal.fridman", "email": "user@example.com" },
  "role": "END_USER",
  "username": "John Doe",
  "avatar": "J"
}
```

### ObjectBoundary
```json
{
  "objectId": { "systemID": "2026b.tal.fridman", "id": "<uuid>" },
  "type": "BIN",
  "alias": "Bin on Main St",
  "active": true,
  "createdTimestamp": "2026-06-09T12:00:00Z",
  "location": { "lat": 32.114, "lng": 34.796 },
  "createdBy": { "userId": { "systemID": "2026b.tal.fridman", "email": "user@example.com" } },
  "moreAttributes": {}
}
```

**BIN** `moreAttributes`:
```json
{
  "fillLevel": 0,
  "binType": "general",
  "capacity": 1100,
  "address": "123 Main St",
  "lastCollected": null,
  "status": "active",
  "errorStatus": null
}
```
`binType`: `general` · `plastic` · `paper` · `glass` · `organic`  
`errorStatus`: `null` · `damaged` · `blocked` · `missed`

**TRUCK** `moreAttributes`:
```json
{
  "plateNumber": "12-345-67",
  "driverEmail": null,
  "driverName": null,
  "status": "available",
  "currentRouteId": null,
  "collectedCount": 0,
  "totalCapacity": 8000,
  "currentLoad": 0
}
```

**ROUTE** `moreAttributes`:
```json
{
  "assignedTruckId": "truck-uuid",
  "assignedDriverEmail": "driver@example.com",
  "assignedDriverName": "Driver Name",
  "status": "planned",
  "binIds": ["bin-uuid-1", "bin-uuid-2"],
  "completedBinIds": [],
  "scheduledDate": "2026-06-08",
  "startedAt": null,
  "completedAt": null,
  "approvedAt": null
}
```
`status`: `planned` · `in_progress` · `returning` · `completed` · `cancelled`

### ObjectChildIdBoundary (request — bind child to parent)
```json
{
  "childId": {
    "systemID": "2026b.tal.fridman",
    "objectId": "<uuid>"
  }
}
```

### CommandBoundary
```json
{
  "command": "collectBin",
  "targetObject": { "objectId": { "systemID": "2026b.tal.fridman", "objectId": "<uuid>" } },
  "invokedBy": { "userId": { "systemID": "2026b.tal.fridman", "email": "user@example.com" } },
  "commandAttributes": {}
}
```

---

## Test Structure

```
src/test/java/smartcollect/
├── TestContainersConfiguration.java   — shared MongoDB container setup
├── users/
│   ├── UserTests.java                 — create, login, update, get all
│   └── MoreUserTests.java             — validation failures (missing fields → 4xx)
├── objects/
│   ├── ObjectTests.java               — create, get by ID, get all, update, bind/children
│   └── MoreObjectTests.java           — validation failures (missing type → 4xx)
├── commands/
│   ├── CommandTests.java              — invoke command, verify history
│   └── MoreCommandTests.java          — validation failures (missing command name → 4xx)
└── rest/                              — HTTP client interfaces and config
    ├── UserApi.java / UserApiConfig.java
    ├── ObjectApi.java / ObjectApiConfig.java
    ├── CommandApi.java / CommandApiConfig.java
    └── AdminApi.java / AdminApiConfig.java
```

18 tests · 0 failures · 100% pass rate

---

## MongoDB Configuration

```
URI: mongodb://root:secret@localhost:27017/smartCollect?authSource=admin
```

Managed via `compose.yaml`. Spring Boot auto-connects on startup.

---

## Project Info

- **Group**: `il.ac.afeka.integrative`
- **Version**: `1.3`
- **System ID**: `2026b.tal.fridman`
