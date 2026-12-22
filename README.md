# Chubb Claims API

A Spring Boot modular-monolith application for submitting, tracking, assigning, and settling insurance claims.

The application is one Spring Boot project, but its Java code is grouped into modules:

- `claim` - claim lifecycle, staff queue, timeline, and decisions
- `info` - claimant/staff information requests
- `exposure` - market liability and workload summary
- `config` - OpenAPI/Swagger configuration

## Requirements

- Java 25 (LTS)
- Maven Wrapper included in the project (`mvnw.cmd`)
- VS Code with the Java extension pack is recommended

No external database or Kafka service is required. The application uses an in-memory H2 database and a logging event publisher.

## Start the application

### Option 1: VS Code

1. Open the project folder:

   ```text
   C:\Users\hp\Downloads\chubb (1)\chubb
   ```

2. Open [ClaimsApplication.java](src/main/java/com/chubb/claims/ClaimsApplication.java).
3. Click **Run** above the `main` method, or press **F5**.
4. Select the **ClaimsApplication** launch configuration if VS Code asks.

The launch configuration is already available in [.vscode/launch.json](.vscode/launch.json).

### Option 2: Terminal

```powershell
cd "C:\Users\hp\Downloads\chubb (1)\chubb"
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-25.0.0.36-hotspot'
.\mvnw.cmd spring-boot:run
```

When startup finishes, the application is available at:

- API base: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- H2 console: `http://localhost:8080/h2-console`

## Start the Angular UI

The Angular dashboard is in the `angular-ui` folder.

```powershell
cd "C:\Users\hp\Downloads\chubb (1)\chubb\angular-ui"
npm start
```

Open:

- Angular dashboard: http://localhost:4200

The dashboard calls the Spring Boot API on port 8080. Keep both applications running.

The dashboard includes:

- New claim submission
- Claim tracking and timeline
- Staff queue filters
- Claim assignment with optimistic-lock version
- Information request and claimant answer flow
- Settle/reject decisions
- Market exposure and workload summary
- Links to Swagger and H2 Console

## Application URLs

| Purpose | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI document | http://localhost:8080/v3/api-docs |
| H2 console | http://localhost:8080/h2-console |
| Exposure summary | http://localhost:8080/api/v1/exposure/summary |

## H2 console login

Open the H2 console and use:

| Field | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:chubb_claims` |
| User Name | `sa` |
| Password | Leave blank |

The configured URL includes `MODE=PostgreSQL`, which makes it easier to move the application to PostgreSQL later without rewriting the SQL logic.

## API overview

All endpoints start with `/api/v1`.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/v1/claims` | Submit a new claim |
| `GET` | `/api/v1/claims/{claimNumber}` | Track a claim and view timeline/pending questions |
| `GET` | `/api/v1/claims` | View the claims queue |
| `PATCH` | `/api/v1/claims/{claimNumber}/assign` | Assign a claim to an officer |
| `POST` | `/api/v1/claims/{claimNumber}/info-requests` | Request more information |
| `POST` | `/api/v1/claims/{claimNumber}/info-requests/{requestId}/answer` | Answer an information request |
| `POST` | `/api/v1/claims/{claimNumber}/decision` | Settle or reject a claim |
| `GET` | `/api/v1/exposure/summary` | View market exposure and workload |

## Claim status flow

The claim lifecycle is:

```text
SUBMITTED
   |
   | PATCH /assign
   v
UNDER_REVIEW
   |
   | POST /info-requests
   v
AWAITING_INFO
   |
   | POST /answer
   v
UNDER_REVIEW
   |
   +------------------------+
   |                        |
   | POST /decision         | POST /decision
   v                        v
SETTLED                  REJECTED
```

Rules:

- A claim starts in `SUBMITTED`.
- Only a `SUBMITTED` claim can be assigned.
- Assignment changes the claim to `UNDER_REVIEW`.
- An officer can request information only while the claim is `UNDER_REVIEW`.
- Requesting information changes the claim to `AWAITING_INFO`.
- When all pending questions are answered, the claim returns to `UNDER_REVIEW`.
- A decision can be made only while the claim is `UNDER_REVIEW`.
- A decision changes the claim to `SETTLED` or `REJECTED`.

## Complete demo flow

This walkthrough uses Swagger UI. For every request, click **Try it out**, enter the request body, and click **Execute**.

### Step 1: Submit a claim

Call:

```text
POST /api/v1/claims
```

Request body:

```json
{
  "market": "MY",
  "policyType": "MOTOR",
  "claimantName": "Aiman Hakim",
  "claimantEmail": "aiman@example.com",
  "incidentDate": "2026-12-20",
  "estimatedAmount": 8500.00,
  "description": "Rear-end collision at Federal Highway junction"
}
```

Expected result:

- HTTP `201 Created`
- A generated `claimNumber`, for example `CHB-ABC1234567`
- Status `SUBMITTED`
- A `CLAIM_SUBMITTED` timeline event
- Reserve amount increased
- Open claim count increased

Save the returned `claimNumber`. It is needed for every following request.

Valid markets:

```text
SG, MY, TH, ID, PH, HK
```

Valid policy types:

```text
MOTOR, PROPERTY
```

### Step 2: View the claim

Call:

```text
GET /api/v1/claims/{claimNumber}
```

The response includes:

- Claim details
- Current status
- Assigned officer
- Optimistic-lock `version`
- Timeline events
- Pending information requests

### Step 3: Assign the claim

Call:

```text
PATCH /api/v1/claims/{claimNumber}/assign
```

Request body:

```json
{
  "officerId": "officer-1",
  "version": 0
}
```

Expected result:

- HTTP `200 OK`
- Status changes to `UNDER_REVIEW`
- `assignedOfficerId` becomes `officer-1`
- `version` increases
- A `CLAIM_ASSIGNED` timeline event is added

The `version` is optimistic locking. If another request changes the claim after you read it, the old version will be rejected with HTTP `409 Conflict`.

### Step 4: Request more information

Call:

```text
POST /api/v1/claims/{claimNumber}/info-requests
```

Request body:

```json
{
  "officerId": "officer-1",
  "question": "Please share repair workshop quotation."
}
```

Expected result:

- HTTP `201 Created`
- A generated information request `id`
- Status `PENDING`
- Claim status changes to `AWAITING_INFO`
- An `INFO_REQUESTED` timeline event is added

Save the returned information request `id`.

### Step 5: Answer the information request

Call:

```text
POST /api/v1/claims/{claimNumber}/info-requests/{requestId}/answer
```

Request body:

```json
{
  "response": "Police report attached; dashcam clip uploaded."
}
```

Expected result:

- HTTP `200 OK`
- Information request status changes to `ANSWERED`
- Claim status returns to `UNDER_REVIEW` when no pending requests remain
- An `INFO_PROVIDED` timeline event is added

### Step 6: Make a decision

To settle:

```text
POST /api/v1/claims/{claimNumber}/decision
```

Request body:

```json
{
  "officerId": "officer-1",
  "decision": "SETTLE",
  "settledAmount": 7800.00,
  "notes": "Approved within policy limit"
}
```

Expected result:

- HTTP `200 OK`
- Status changes to `SETTLED`
- `settledAmount` is stored
- Estimated reserve is removed
- Settled amount is added to market exposure
- Open claim count decreases
- A `CLAIM_SETTLED` timeline event is added

To reject, use:

```json
{
  "officerId": "officer-1",
  "decision": "REJECT",
  "notes": "Not covered by policy"
}
```

Expected result:

- HTTP `200 OK`
- Status changes to `REJECTED`
- Estimated reserve is removed
- Open claim count decreases
- A `CLAIM_REJECTED` timeline event is added

## Queue and workload endpoints

### View the claims queue

Call:

```text
GET /api/v1/claims
```

Optional query parameters:

```text
market=MY
status=SUBMITTED
assignedTo=officer-1
```

Example:

```text
GET /api/v1/claims?market=MY&status=SUBMITTED&assignedTo=officer-1
```

The response contains a compact queue view with:

- Claim number
- Market and policy type
- Claimant name
- Incident date
- Estimated amount
- Status
- Assigned officer
- Optimistic-lock version

### View exposure summary

Call:

```text
GET /api/v1/exposure/summary
```

The response contains all six markets and both policy types. For every market/policy combination it shows:

- `openClaimsCount`
- `reserveAmount`
- `settledAmount`

It also shows workload counts:

- `submittedCount`
- `inReviewCount`
- `awaitingInfoCount`

Use this endpoint to verify that `market_exposure` balances match the open claims.

## Error responses

The application returns RFC-style `application/problem+json` responses.

| HTTP status | Meaning |
|---|---|
| `400 Bad Request` | Invalid JSON or validation error |
| `404 Not Found` | Claim or information request does not exist |
| `409 Conflict` | Stale version, invalid state transition, or request/claim mismatch |

Example validation response:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "errors": {
    "claimantEmail": "must be a well-formed email address"
  }
}
```

## Seed data

The application creates seed claims across:

- `SG`
- `MY`
- `HK`

It also creates exposure rows for all six markets and both policy types.

Seed data is created only when the claims table is empty.

## Database tables

| Table | Purpose |
|---|---|
| `claims` | Claim source of truth and optimistic-lock version |
| `claim_info_requests` | Staff questions and claimant answers |
| `claim_timeline` | Audit trail and claimant tracking feed |
| `market_exposure` | Liability reserve and settled amount by market/policy |

## Event publisher

The application exposes an internal `ClaimEventPublisher` interface.

The default `LoggingClaimEventPublisher` logs claim events to the application console. This gives the application a future Kafka integration point without requiring Kafka to run locally.

## Verification checklist

1. Start the application.
2. Open Swagger UI.
3. Submit a claim.
4. Copy the returned `claimNumber`.
5. Assign the claim using version `0`.
6. Request information.
7. Copy the returned information request `id`.
8. Answer the information request.
9. Settle the claim.
10. Call `/api/v1/exposure/summary`.
11. Open the H2 console and inspect `claims`, `claim_info_requests`, `claim_timeline`, and `market_exposure`.

Expected final state:

- Claim status: `SETTLED`
- Open claim count decreased
- Reserve amount decreased
- Settled amount increased
- Timeline contains the complete workflow
