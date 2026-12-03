# subscription-service

MediTrack microservice for the **Subscription** bounded context, added in Sprint 4.

## Responsibilities
- Catalog of plans: **Free**, **Premium** and **Enterprise** (US08, US09, US10), created when the service starts.
- Subscription of a user to a plan: subscribe, change plan and cancel.
- Features enabled for a user by its plan, so the web application can adapt the dashboard (US40).

## Design
- Own Spring Boot application (`SubscriptionServiceApplication`) on port **8087**.
- Own database: `meditrack_subscriptions` (database per service).
- Aggregate `Plan`: type, name, description and the features it enables (`EPlanFeature`).
- Aggregate `Subscription`: keeps only the `userId` of the IAM Service (no foreign key to another database), the plan, its status (`ACTIVE` → `CANCELLED`) and its validity (paid plans: one month; Free: no end date).
- Rules: a user has at most one active subscription; a cancelled subscription cannot change plan; a user with no active subscription gets the Free features.
- The catalog of plans is public (visitors see it before registering); the rest of the endpoints need a JWT issued by `iam-service`.

## Endpoints (through the API Gateway, http://localhost:8080)
| Method | Path | Description |
|---|---|---|
| GET | `/api/v1/plans` | Catalog of plans (public) |
| GET | `/api/v1/plans/{planType}` | One plan: FREE, PREMIUM or ENTERPRISE (public) |
| POST | `/api/v1/subscriptions` | Subscribe a user to a plan |
| GET | `/api/v1/subscriptions?userId={id}` | Active subscription of a user (all subscriptions without `userId`) |
| GET | `/api/v1/subscriptions/{id}` | One subscription |
| PATCH | `/api/v1/subscriptions/{id}/plan` | Change the plan |
| PATCH | `/api/v1/subscriptions/{id}/cancel` | Cancel the subscription |
| GET | `/api/v1/subscriptions/users/{userId}/features` | Features enabled for the user (US40) |

## Run
With Docker Compose from the repository root (`docker compose up -d --build`), or alone with MySQL running:
```bash
./mvnw spring-boot:run
```
Swagger UI: http://localhost:8087/swagger-ui/index.html (also in the unified Swagger UI of the gateway).
