# PathoLab · Pathology Mini-Module

A small, demo-ready pathology lab workflow built for a Java Developer Intern assignment. Lab staff can maintain a test catalog, create numbered lab requests for patients, enter results (which completes the order), and download a PDF report.

**Contents:** [Features](#features) · [Tech stack](#tech-stack) · [Project structure](#project-structure) · [Setup](#setup-and-run) · [Functional flow](#functional-flow) · [Code flow](#code-flow) · [API](#api-reference) · [Assumptions](#assumptions) · [Demo script](#demo-script) · [Troubleshooting](#troubleshooting)

---

## Features

| Module | What it does |
|---|---|
| **Test Master** | Add tests (name, unique code, sample type, normal range, price > 0). List all tests. Debounced, case-insensitive partial search by name. |
| **Test Orders** | Create an order for a patient (name, 10-digit phone, one test, order date defaulting to today). Auto-generates a unique order number such as `ORD-20261209-0001`. List today's orders and filter by status. |
| **Result Entry** | Searchable queue of pending orders. Enter a result value and optional technician notes, confirm, and the order becomes **COMPLETED**. Each result is flagged NORMAL / ABNORMAL / UNKNOWN against the test's normal range. |
| **Reports** | View completed results and download a PDF report for any completed order. |
| **Dashboard** | Today's orders, pending, completed, and total tests. |

## Tech stack

- **Backend:** Java 17, Spring Boot 3, Spring MVC, Spring Data JPA (Hibernate), Bean Validation, Lombok, OpenPDF, Maven
- **Frontend:** Angular 20 (standalone components), Reactive Forms, HttpClient, RxJS, Angular Material, SCSS
- **Database:** MySQL 8 (InnoDB)
- **Testing:** JUnit 5, Mockito

## Project structure

```
pathology-module/
├── README.md
├── database/schema.sql              Reference DDL
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/example/pathology/
│       ├── config/                  CORS, data seeder
│       ├── controller/              REST endpoints
│       ├── dto/                     Request / response records
│       ├── entity/                  LabTest, TestOrder, TestResult, enums
│       ├── exception/               Global error handling
│       ├── repository/              Spring Data repositories
│       ├── service/                 Business logic, PDF report
│       └── util/                    Order number generator, result flag evaluator
└── frontend/
    └── src/app/
        ├── core/                    Models, API services, HTTP interceptor
        ├── layout/                  Sidebar + toolbar shell
        ├── shared/                  Status chip, empty state, confirm dialog
        └── features/                dashboard, test-master, test-orders, result-entry
```

## Setup and run

### Prerequisites

- Java 17 JDK and Maven 3.8+
- MySQL 8
- Node.js (a version supported by Angular 20, e.g. 20.19+, 22.12+ or 24) and npm

### 1. Start MySQL

With Docker:

```sh
docker run --name patholab-db -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=pathology_db \
  -p 127.0.0.1:3306:3306 -d mysql:8.0
```

Wait until MySQL accepts connections. With an existing server, create `pathology_db` and grant your user create/alter/read/write rights on it. Hibernate creates the tables on startup; `database/schema.sql` holds the equivalent DDL for reference.

### 2. Run the backend (http://localhost:8080)

```sh
cd backend
mvn -q test
mvn spring-boot:run
```

| Environment variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/pathology_db?createDatabaseIfNotExist=true` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | `root` |

### 3. Run the frontend (http://localhost:4200)

```sh
cd frontend
npm install
npx ng serve
```

The API base URL is set in `frontend/src/environments/environment.ts`. CORS on the backend allows `http://localhost:4200`.

Production builds: `mvn package` (backend) and `npx ng build` (frontend).

## Functional flow

1. On first start with an empty catalog, the app seeds **8 tests** and **3 sample orders** for today (one already completed).
2. Staff pick a catalog test and register a patient. The system generates the order number and the order starts as **PENDING**.
3. In Result Entry, staff select a pending order, enter the result and notes, and confirm.
4. Saving creates the result and moves the order to **COMPLETED** in a single transaction. Saving again returns **409 Conflict**.
5. The completed result can be viewed with its flag and downloaded as a PDF.

```
PENDING ──(save result)──▶ COMPLETED
```

## Code flow

```
Angular component → API service → REST controller → transactional service → repository → MySQL
```

- Controllers accept validated request records and return response records. Entities are never exposed.
- Mapping to DTOs happens inside the service transaction, so lazy relations stay internal.
- A global exception handler returns one JSON error shape. The Angular HTTP interceptor shows those messages to the user.
- **Order numbers:** an atomic InnoDB upsert on a per-date counter row. The row lock is held until the order transaction commits, so concurrent requests cannot receive the same number, and a failed order rolls the counter back. The 4-digit sequence supports 9,999 orders per date.
- **Single result per order:** the completion service locks the order row before checking its status, and a unique foreign key on the result table enforces it at the database level.
- **Result flag:** `ResultFlagEvaluator` parses ranges like `70 - 110 mg/dL`. Both endpoints are inclusive. Ranges it cannot parse (for example multi-analyte panels) return UNKNOWN.

## API reference

Base path: `/api`. Creates return `201`, reads return `200`, missing resources `404`, invalid input `400`, uniqueness or lifecycle conflicts `409`.

| Method | Route | Description |
|---|---|---|
| POST | `/tests` | Create a test |
| GET | `/tests?name=gluc` | List tests, optional name search |
| POST | `/orders` | Create an order (starts PENDING) |
| GET | `/orders/today` | Today's orders, newest first |
| GET | `/orders?status=PENDING` | All orders, optional status filter |
| GET | `/orders/{id}` | Order with its test |
| POST | `/orders/{id}/result` | Save result and complete the order |
| GET | `/orders/{id}/result` | Result with order and test details |
| GET | `/results` | Completed results, newest first |
| GET | `/orders/{id}/report.pdf` | PDF report for a completed order |
| GET | `/dashboard/summary` | Dashboard counts |

**Create test**

```json
{"name":"Calcium","code":"CA","sampleType":"Serum","normalRange":"8.6 - 10.2 mg/dL","price":180}
```
```json
{"id":9,"name":"Calcium","code":"CA","sampleType":"Serum","normalRange":"8.6 - 10.2 mg/dL","price":180,"createdAt":"2026-12-09T09:10:00"}
```

**Create order**

```json
{"patientName":"Demo Patient","phone":"9000000004","testId":9,"orderDate":"2026-12-09"}
```

**Save result**

```json
{"resultValue":"11.4","technicianNotes":"Value verified for demo."}
```

**Dashboard summary (fresh seed)**

```json
{"today":3,"pending":2,"completed":1,"totalTests":8}
```

**Validation error**

```json
{"timestamp":"2026-12-09T09:10:00Z","status":400,"error":"Bad Request","message":"Check the submitted fields.","fieldErrors":{"phone":"must be exactly 10 digits"}}
```

## Assumptions

- "Today" is the server's local calendar date. Order numbers follow the requested order date.
- Each order has exactly one test.
- Prices are shown in INR. Normal ranges are illustrative demo values, not clinical references.
- Results are entered in the unit shown in the normal range. Technician notes are optional.

## Tests

`mvn -q test` runs unit tests for interval boundaries, unknown or unparseable ranges, daily order numbering, and rejection of an unknown test.

## Demo script

1. Open the **Dashboard** and show the seeded workload.
2. In **Test Master**, add Calcium using the sample above, then search for `calc`.
3. In **Test Orders**, create an order for Demo Patient with Calcium. Point out the generated order number and the PENDING chip.
4. In **Result Entry**, find the patient, enter `11.4`, add notes, and confirm.
5. Open **Completed Results**, show the ABNORMAL flag against the range, and download the PDF.
6. Return to the Dashboard to show the updated counts.
7. Explain how the daily counter and order-row locking handle simultaneous requests, then show the unit tests.

## Troubleshooting

| Problem | Fix |
|---|---|
| `Access denied for user` on backend start | Set `DB_USER` / `DB_PASSWORD` to match your MySQL credentials. |
| `Communications link failure` | MySQL isn't running yet or the port differs. Check `DB_URL`. |
| Port 8080 or 4200 already in use | Stop the other process, or run `npx ng serve --port 4300` and update the CORS origin. |
| Frontend shows network errors | Make sure the backend is running and `environment.ts` points to it. |
| Want a clean database | Drop and recreate `pathology_db`, then restart the backend to re-seed. |
