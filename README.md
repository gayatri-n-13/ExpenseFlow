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

Before starting auth-service and the gateway with a non-default `JWT_SECRET`, export the exact same value in each terminal. Configure Gmail SMTP in the prediction-service terminal before starting it. Use a Google App Password for `SMTP_PASSWORD`, not the Gmail account password:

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
