# ExpenseFlow frontend

Premium React and Vite client for the existing ExpenseFlow microservices. Requests go through the API Gateway at `http://localhost:8080`.

## Run

```bash
npm install
npm run dev
```

Open `http://localhost:5173`. Set `VITE_API_BASE_URL` in `.env` to point the client at another gateway. Build with `npm run build`.

## Backend API contract discovered in source

| Gateway route | Method | Request / response used by the client |
| --- | --- | --- |
| `/auth/register` | POST | `{ username, password }` → `{ userId, username }` |
| `/auth/login` | POST | `{ username, password }` → `{ token, userId, username }` (the login response was extended to include the existing user ID) |
| `/categories` | GET | `Category[]`, each with `categoryId`, `name` |
| `/categories` | POST | `{ name }` → saved `Category` |
| `/categories/{id}` | GET | `Category` with `categoryId`, `name` |
| `/expenses/user/{userId}` | GET | `Expense[]`, each with `expenseId`, `userId`, `amount`, `date`, `categoryId` |
| `/expenses` | POST | `{ userId, amount, date, categoryId }` → saved `Expense` |
| `/reports/user/{userId}` | GET | `Report` with `reportId`, `userId`, `totalExpense` |
| `/reports/generate/{userId}` | POST | Generates and returns the persisted all-time `Report` total |

Auth Service runs at 8081, Expense Service at 8082, Category Service at 8083, Report Service at 8084, Eureka at 8761, and API Gateway at 8080. The gateway routes `/auth/**`, `/expenses/**`, `/categories/**`, and `/reports/**` to the corresponding services. Its JWT filter exempts auth requests and requires `Authorization: Bearer <token>` for other requests. The client stores the returned bearer token and user ID locally, attaches the token to gateway calls, and clears the session after a protected 401 response.

The frontend derives monthly totals and category breakdowns from the real user-scoped expense list. The Report Service itself exposes only an all-time total, so charts are calculated from those expense records rather than invented report endpoints.

## Existing backend limits

The current API has no expense update/delete routes, category update/delete routes, profile read/update routes, preferences API, email field, or server-side date range reports. The UI therefore offers create/read for expenses and categories, read-only profile/settings, and charts derived from available expense records. Currency is presented in USD because expense records contain only a numeric amount with no currency field.
