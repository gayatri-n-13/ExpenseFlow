# ExpenseFlow

> **Track your expenses before your expenses track you.** 🗿

A **Spring Boot Microservices** project for tracking expenses, managing categories, and generating reports — because apparently checking your bank balance isn't enough. 😭

## 🧠 What it does

* 🔐 **Auth Service** — JWT said *no unauthorized access*
* 💸 **Expense Service** — tracks where the money disappeared
* 🏷️ **Category Service** — Food? Travel? *Financial mistakes?*
* 📊 **Report Service** — turns spending into numbers you don't wanna see
* 🌐 **API Gateway** — traffic controller fr
* 🔎 **Eureka Server** — "Where is bro's service?" → *found it*
* ⚖️ **Load Balancing** — sharing the suffering
* 🧪 **Testing** — trust issues, but make it automated

## 🏗️ Architecture

```text
                 👤 Client
                    │
                    ▼
             🌐 API Gateway
                    │
       ┌────────────┼────────────┐
       ▼            ▼            ▼
   🔐 Auth      💸 Expense    🏷️ Category
   Service       Service       Service
                    │
                    ▼
               📊 Report
                Service

             🔎 Eureka Server
          "I know where everyone is."
```

## 🛠️ Tech Stack

`Java` • `Spring Boot` • `Spring Cloud` • `JWT` • `Spring Security` • `Eureka` • `PostgresSQL` • `Maven`

## 🚀 Run It

```bash
mvn clean install
mvn spring-boot:run
```

Then pray everything registers with Eureka. 🙏💀

---

⭐ Star the repo if your money also mysteriously disappears.

## Expense Prediction

`prediction-service` is a separate Spring Boot service on port `8085`, registered in Eureka as `PREDICTION-SERVICE`. Requests go through the gateway at `http://localhost:8080/predictions/**`. It loads the authenticated user's real expense rows through Eureka's `expense-service` client, aggregates the `amount` values by the `date` month, and predicts January–December of the next calendar year.

The forecast fits ordinary least-squares linear regression to the monthly totals. Missing months between the first and current expense month contribute zero recorded expense. One month of history uses that month's total as a flat estimate; no history returns twelve zero estimates. Negative regression results are clamped to zero. The forecast is an estimate, not a guarantee. The only stored prediction is the latest JSON snapshot for each user in the prediction service's `prediction_record` table; no expense tables are created or modified.

### Email and account setup

The auth service previously had no email field. New React registrations now ask for an email address and send it as `email` to `POST /auth/register`. The auth database adds a nullable, unique `email` column via the existing Hibernate `ddl-auto=update` behavior. Existing accounts can set an address from **Profile → Save email**; the profile update validates the bearer JWT and only allows changing the account matching its token subject. The read endpoint returns a profile only to that authenticated account.

Set these environment variables in the shell or IDE run configuration that starts prediction-service. Do not put real values in source control:

| Variable | Used by | Meaning |
| --- | --- | --- |
| `JWT_SECRET` | auth-service, api-gateway, prediction-service | Shared HMAC key for signing and validating JWTs. Must be at least 32 bytes. Keep this the same for all three services. |
| `SPRING_DATASOURCE_URL` | prediction-service | Optional JDBC URL; defaults to the existing `expense_tracker_db` |
| `SPRING_DATASOURCE_USERNAME` | prediction-service | Optional database username; defaults to `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | prediction-service | Optional database password; defaults to `root` to match the current expense-service local config |
| `EUREKA_SERVER_URL` | prediction-service | Optional Eureka URL; defaults to `http://localhost:8761/eureka/` |
| `SMTP_HOST` | prediction-service | Gmail SMTP host; defaults to `smtp.gmail.com`. |
| `SMTP_PORT` | prediction-service | Gmail SMTP port; defaults to `587` with STARTTLS. |
| `SMTP_USERNAME` | prediction-service | Gmail account used to authenticate with SMTP. |
| `SMTP_PASSWORD` | prediction-service | Gmail app password. Keep it secret and out of source control. |
| `SMTP_FROM` | prediction-service | Sender address; set to `aarueedu67@gmail.com`. |

Prediction emails use Gmail SMTP with authentication and STARTTLS. The recipient comes from the authenticated user's Auth Service profile and the existing HTML forecast is sent as the email body. Set `SMTP_FROM=aarueedu67@gmail.com`; email is attempted only by `POST /predictions/user/{userId}`, and GET never sends mail. The response is marked `SENT` only after JavaMailSender completes the send successfully. SMTP errors are returned as `FAILED` with a useful message; logs never include the SMTP password or JWT.

`No servers available for service: auth-service` means Eureka returned no currently registered instances for the `auth-service` client lookup. Start Eureka first, then auth-service, and confirm `AUTH-SERVICE` is `UP` on the Eureka dashboard before invoking prediction endpoints. If the services are in separate containers, set each client's `EUREKA_SERVER_URL` to the Eureka address reachable from that container instead of `localhost`.

### Build and start

Run each command in its own terminal from the repository root (Java 17 is required; the Maven wrapper downloads/uses Maven):

```bash
cd eureka-server && ./mvnw spring-boot:run
cd auth-service && ./mvnw spring-boot:run
cd category-service && ./mvnw spring-boot:run
cd expense-service && ./mvnw spring-boot:run
cd report-service && ./mvnw spring-boot:run
cd prediction-service && ./mvnw spring-boot:run
cd api-gateway && ./mvnw spring-boot:run
cd frontend && npm run dev
```

Before starting auth-service, the gateway, and prediction-service, export the same `JWT_SECRET` value in each terminal (at least 32 bytes). Configure Gmail SMTP in the prediction-service terminal before starting it. Use a Google App Password for `SMTP_PASSWORD`, not the Gmail account password:

```bash
export SMTP_HOST=smtp.gmail.com
export SMTP_PORT=587
export SMTP_USERNAME=aarueedu67@gmail.com
export SMTP_PASSWORD=your_google_app_password
export SMTP_FROM=aarueedu67@gmail.com
cd prediction-service && ./mvnw spring-boot:run
```

Build the new service with `cd prediction-service && ./mvnw clean package`; build the UI with `cd frontend && npm run build`.

### Prediction API (Postman)

First register an account with a real recipient address and sign in:

```http
POST http://localhost:8080/auth/register
Content-Type: application/json

{"username":"maya","password":"secret123","email":"maya@example.com"}
```

```http
POST http://localhost:8080/auth/login
Content-Type: application/json

{"username":"maya","password":"secret123"}
```

Copy the returned `token`. Set `Authorization: Bearer <token>` on both requests below. The authenticated JWT identity must match `{userId}`.

Existing accounts can add/update their email using:

```http
PUT http://localhost:8080/auth/profile/1
Authorization: Bearer <token>
Content-Type: application/json

{"email":"maya@example.com"}
```

Generate and email the forecast (no request body is required):

```http
POST http://localhost:8080/predictions/user/1
Authorization: Bearer <token>
```

Retrieve the latest saved forecast without sending another email:

```http
GET http://localhost:8080/predictions/user/1
Authorization: Bearer <token>
```

Example response (amounts depend on actual expense history):

```json
{
  "userId": 1,
  "predictionYear": 2027,
  "monthlyPredictions": [
    {"month": 1, "monthName": "January", "predictedAmount": 450.0},
    {"month": 2, "monthName": "February", "predictedAmount": 450.0},
    {"month": 3, "monthName": "March", "predictedAmount": 450.0},
    {"month": 4, "monthName": "April", "predictedAmount": 450.0},
    {"month": 5, "monthName": "May", "predictedAmount": 450.0},
    {"month": 6, "monthName": "June", "predictedAmount": 450.0},
    {"month": 7, "monthName": "July", "predictedAmount": 450.0},
    {"month": 8, "monthName": "August", "predictedAmount": 450.0},
    {"month": 9, "monthName": "September", "predictedAmount": 450.0},
    {"month": 10, "monthName": "October", "predictedAmount": 450.0},
    {"month": 11, "monthName": "November", "predictedAmount": 450.0},
    {"month": 12, "monthName": "December", "predictedAmount": 450.0}
  ],
  "predictedAnnualTotal": 5400.0,
  "algorithmUsed": "Ordinary least-squares linear regression on monthly expense totals",
  "generatedAt": "2026-11-28T12:00:00Z",
  "emailDeliveryStatus": "SENT",
  "emailDeliveryMessage": "Gmail SMTP send completed successfully."
}
```

This example uses a flat estimate for readability. Actual responses always contain all twelve months. `emailDeliveryStatus` is `SENT`, `FAILED`, or `NOT_SENT`.

### Test the email and frontend

To test delivery, set all five `SMTP_*` variables in the prediction-service environment, then generate a forecast with `POST /predictions/user/{userId}`. The authenticated user's registered email in Auth Service is the recipient. A successful JavaMailSender call returns `emailDeliveryStatus: "SENT"`; SMTP setup or delivery errors return `FAILED` with a useful message. Check the recipient inbox, including spam. Do not use GET for email testing.

Start the frontend with `cd frontend && npm run dev`, sign in, and open **Expense Prediction** in the sidebar. Select **Predict Next Year** to view the chart and table and request the email. The frontend gets `userId` from its authenticated session and Axios adds the JWT automatically. A missing saved forecast is normal until the first generation.

## Docker Compose

### Prerequisites

Install Docker Desktop, or Docker Engine with the Docker Compose v2 plugin. The images build Java 17 services and the React/Vite frontend.

### Environment setup

From the repository root, copy the example variables and edit the local secrets:

```bash
cp .env.example .env
```

Set a strong `POSTGRES_PASSWORD`, a random `JWT_SECRET` of at least 32 characters, and a Gmail App Password in `SMTP_PASSWORD`. The Gmail account username and sender default to `aarueedu67@gmail.com`. The Compose network uses the service name `postgres` and the existing database name `expense_tracker_db`; the username and password come from `POSTGRES_USER` and `POSTGRES_PASSWORD`. Do not commit `.env`.

`VITE_API_BASE_URL` is compiled into the frontend and must be reachable by the browser. The default `http://localhost:8080` works when opening the app on the same machine as Docker. For a remote deployment, set it to the public browser-accessible gateway URL and set `CORS_ALLOWED_ORIGINS` to the frontend's exact origin before building.

### Build and start

```bash
docker compose up --build -d
docker compose ps
```

Compose waits for PostgreSQL, Eureka, and application health checks before starting dependent services. Spring services expose only the Actuator health endpoint; the readiness URL is used by their container health checks. Applications discover Eureka at `http://eureka-server:8761/eureka/` and connect to PostgreSQL at `postgres:5432` on the private Compose network. The gateway waits for its routed backend services to report healthy.

### Access

- Frontend: [http://localhost:5173](http://localhost:5173)
- API Gateway: [http://localhost:8080](http://localhost:8080)
- Eureka dashboard: [http://localhost:8761](http://localhost:8761)
- PostgreSQL: `localhost:5433` by default for local database tools (set `POSTGRES_PUBLISHED_PORT` in `.env` to change the host port; containers always connect to `postgres:5432`)

### Logs and shutdown

```bash
docker compose logs -f
docker compose logs -f prediction-service
docker compose down
```

PostgreSQL data is stored in the named `postgres_data` volume and survives `docker compose down` and container rebuilds. To intentionally remove the persisted database volume as well, run `docker compose down --volumes`; this permanently deletes the Compose database contents.

The Docker PostgreSQL volume is separate from any PostgreSQL instance already running on the host. If existing local data must be used in the container, export it from the host database and restore it into the Compose database after the first startup; Compose does not automatically migrate host database contents.

## Railway deployment

Railway deployment uses one Railway service per application plus Railway's managed PostgreSQL service. Keep all services in the same Railway project and environment so private DNS and service variable references work. Railway private networking uses service names under `railway.internal`; public browser traffic must use a generated public domain instead. See [Railway private networking](https://docs.railway.com/networking/private-networking) and [variable references](https://docs.railway.com/variables).

### Create the services and set their build roots

Connect the same Git repository to eight Railway application services. Set each Root Directory and Dockerfile path as below. The Dockerfile path is relative to that Root Directory. Use the exact lowercase service names in the table so the variable references later match:

Railway may suggest variables from the repository's root `.env.example`; do not bulk import its local placeholders into production. Enter Railway references and secrets as described below.

| Railway service name | Root Directory | Dockerfile | `PORT` value | Public networking |
| --- | --- | --- | --- | --- |
| `eureka-server` | `/eureka-server` | `Dockerfile` | `8761` | Private |
| `auth-service` | `/auth-service` | `Dockerfile` | `8081` | Private |
| `category-service` | `/category-service` | `Dockerfile` | `8083` | Private |
| `expense-service` | `/expense-service` | `Dockerfile` | `8082` | Private |
| `report-service` | `/report-service` | `Dockerfile` | `8084` | Private |
| `prediction-service` | `/prediction-service` | `Dockerfile` | `8085` | Private |
| `api-gateway` | `/api-gateway` | `Dockerfile` | Do not set manually; Railway supplies `PORT` when its domain is generated | Public |
| `frontend` | `/frontend` | `Dockerfile` | Do not set manually; Railway supplies `PORT` when its domain is generated | Public |

The Java services bind to `0.0.0.0` and use `PORT` when set, with their existing local ports as defaults. Set the listed fixed `PORT` values on the six private Spring services so Eureka and the other private services have stable ports. The gateway is the only public Spring service and uses Railway's injected port. The frontend Nginx container also listens on Railway's injected port. Railway requires public services to listen on `0.0.0.0:$PORT`; see [Railway port configuration](https://docs.railway.com/networking/troubleshooting/application-failed-to-respond).

Add a Railway-managed PostgreSQL service named exactly `postgres`. Do not enable public networking or a TCP Proxy for PostgreSQL. Generate public domains only for `api-gateway` and `frontend`; leave Eureka and all other backend services private.

### Configure shared and service variables

In Project Settings → Shared Variables, create one strong random `JWT_SECRET` (at least 32 characters) and share it with **auth-service**, **api-gateway**, and **prediction-service**. All three must receive the identical value. Never store it in this repository.

On `eureka-server`, set:

```text
PORT=8761
```

On every Eureka client (**auth-service**, **category-service**, **expense-service**, **report-service**, **prediction-service**, and **api-gateway**), add this reference variable:

```text
EUREKA_SERVER_URL=http://${{eureka-server.RAILWAY_PRIVATE_DOMAIN}}:${{eureka-server.PORT}}/eureka/
```

Also set the client's registered hostname to its own generated private DNS name. This ensures load-balanced calls such as Prediction → Auth/Expense, Expense → Category, and Report → Expense resolve over Railway's private network:

| Client service | Variable |
| --- | --- |
| `auth-service` | `EUREKA_INSTANCE_HOSTNAME=${{auth-service.RAILWAY_PRIVATE_DOMAIN}}` |
| `category-service` | `EUREKA_INSTANCE_HOSTNAME=${{category-service.RAILWAY_PRIVATE_DOMAIN}}` |
| `expense-service` | `EUREKA_INSTANCE_HOSTNAME=${{expense-service.RAILWAY_PRIVATE_DOMAIN}}` |
| `report-service` | `EUREKA_INSTANCE_HOSTNAME=${{report-service.RAILWAY_PRIVATE_DOMAIN}}` |
| `prediction-service` | `EUREKA_INSTANCE_HOSTNAME=${{prediction-service.RAILWAY_PRIVATE_DOMAIN}}` |
| `api-gateway` | `EUREKA_INSTANCE_HOSTNAME=${{api-gateway.RAILWAY_PRIVATE_DOMAIN}}` |

On each database-backed service (**auth-service**, **category-service**, **expense-service**, **report-service**, and **prediction-service**), add reference variables to the `postgres` service:

```text
PGHOST=${{postgres.PGHOST}}
PGPORT=${{postgres.PGPORT}}
PGUSER=${{postgres.PGUSER}}
PGPASSWORD=${{postgres.PGPASSWORD}}
PGDATABASE=${{postgres.PGDATABASE}}
```

The datasource configuration builds a JDBC URL from those Railway `PG*` variables. The same `PG*` settings can be supplied directly when running outside Railway; `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` can also explicitly override them.

Set these service-specific variables:

| Service | Variables |
| --- | --- |
| `prediction-service` | `SMTP_HOST=smtp.gmail.com`, `SMTP_PORT=587`, `SMTP_USERNAME`, `SMTP_PASSWORD` (Google App Password), and `SMTP_FROM=aarueedu67@gmail.com`. Enter the username and App Password in Railway's Variables UI; do not commit them. |
| `api-gateway` | After generating the frontend domain, set `CORS_ALLOWED_ORIGINS=https://${{frontend.RAILWAY_PUBLIC_DOMAIN}}`. |
| `frontend` | After generating the gateway domain, set `VITE_API_BASE_URL=https://${{api-gateway.RAILWAY_PUBLIC_DOMAIN}}`. This is a build-time variable and the frontend Dockerfile declares it as `ARG`, so Railway embeds the generated Gateway URL into the Vite bundle. |

Do not set a production URL in source code. The frontend's `localhost` fallback is enabled only in Vite development; the container build fails if `VITE_API_BASE_URL` is missing.

### Deploy order and health checks

Deploy PostgreSQL, then Eureka, then the five backend services, then API Gateway. Eureka clients use its Railway private domain and can retry registration while Eureka starts. In each Spring service's Settings → Deploy, set Healthcheck Path to `/actuator/health/readiness`. The application exposes only the Actuator health endpoint; the gateway and Auth Service permit unauthenticated access to that status endpoint for health checks while JWT protection remains on application routes.

Generate a public domain for `api-gateway`, then set `VITE_API_BASE_URL` on the frontend service using the generated `RAILWAY_PUBLIC_DOMAIN` reference and deploy `frontend`. Once Railway generates the frontend domain, set `CORS_ALLOWED_ORIGINS` on `api-gateway` using the frontend's `RAILWAY_PUBLIC_DOMAIN` reference and redeploy the gateway. Set the frontend Healthcheck Path to `/`. Do not copy a guessed or hardcoded Railway domain. Open the generated frontend domain to use the app.

Railway private DNS and reference variables are environment-scoped. Create these services in the same Railway environment, and adjust the service-name portion of any `${{service.variable}}` reference if you choose different Railway service names.

Railway's managed database starts separately from the Docker Compose `postgres_data` volume and does not automatically import local data. If existing expenses must be migrated, export the current PostgreSQL database and import it into Railway PostgreSQL before switching users to the deployed application.
