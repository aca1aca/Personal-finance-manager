# eFinance — Personal Finance Manager

A full-stack web application for managing personal finances: multiple wallets in different currencies, income and expense tracking, transfers with automatic currency conversion, recurring transactions, and an administrator dashboard for monitoring the whole system.

Built as a team university project with a **Spring Boot REST API** and a **Vue 3 + TypeScript** single-page application, secured with **JWT** and role-based access control.

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white)
![Vue](https://img.shields.io/badge/Vue-3-4FC08D?logo=vuedotjs&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-7-646CFF?logo=vite&logoColor=white)

---

## Highlights

- **Layered REST architecture**: controllers → DTOs → Spring Data JPA repositories → JPA entities, DTOs written as Java records, and a consistent `ApiResponse<T>` envelope (`success`, `message`, `data`).
- **Stateless authentication** with JWT (HS256, 1-hour expiry), a custom `OncePerRequestFilter`, BCrypt password hashing and two roles (`USER` / `ADMIN`) enforced by URL rules, `@PreAuthorize` and role guards in the Vue router. The JWT secret comes from configuration (`JWT_SECRET`).
- **Ownership checks on every user resource**, so a user can only read or modify their own wallets and transactions.
- **Multi-currency transfers** between wallets, converted through EUR as the base currency, with the two sides of a transfer linked to each other.
- **Recurring transactions** (daily / weekly / monthly) handled by a `@Scheduled` background service.
- **Automatic auditing** (`createdAt`, `updatedAt`, `createdBy`, `updatedBy`) on all core entities through Spring Data JPA auditing.
- **Admin dashboard**: total balance across all users, top 10 transactions, filtering and sorting of all transactions, account blocking and internal notes.
- **UML documentation**: 13 PlantUML diagrams (architecture, class, ER, use case, sequence, activity and state diagrams) in [`docs/diagrams`](docs/diagrams).

## Features

### Users
- Sign up, log in and log out (the session is persisted in the browser via Pinia; login errors are shown on the form).
- Create, archive and delete wallets in any supported currency.
- Record income and expenses, each linked to a category.
- Transfer money between your own wallets, with a balance check and automatic currency conversion.
- Make any transaction recurring until a chosen end date.
- Browse transactions for today, the last 7 days or a custom date range, with pagination.
- Create personal categories in addition to the predefined ones.
- **Statistics**: income, expenses and net balance for today, this week, this month, this year or a custom range; breakdown by category with bar charts; top 10 expenses; filtering by category and minimum amount.
- **Savings goals**: set a target amount and deadline for a wallet, track progress, and see how much to save per month to reach the goal.

### Administrators
- View all users and their transactions; block or unblock accounts (a blocked user cannot log in, and their existing token is rejected).
- Add internal notes to user accounts.
- Manage currencies and exchange rates.
- Manage predefined categories available to all users: add, remove (existing transactions keep their category), restore, and see how often each one is used.
- Dashboard: aggregated balance (in EUR), number of users and of active users, average balance per active user, top 10 transactions of the last month, and transaction monitoring filtered by user, category, date and type.

## Tech Stack

| Layer | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 3.5, Spring Web, Spring Data JPA (Hibernate), Spring Security, JJWT 0.11, Lombok, Maven |
| Database | H2 (in-memory), seeded from `data.sql` |
| Frontend | Vue 3 (Composition API, `<script setup>`), TypeScript, Vue Router, Pinia + persisted state, Axios, Vite |
| Docs | PlantUML |

## Architecture

![Architecture](docs/diagrams/01-architecture.png)

<details>
<summary><b>More diagrams</b></summary>

| Domain model | Database schema |
|---|---|
| ![Class diagram](docs/diagrams/02-class-diagram.png) | ![ER diagram](docs/diagrams/03-er-diagram.png) |

| Login sequence | Transfer between wallets |
|---|---|
| ![Login](docs/diagrams/05-sequence-login.png) | ![Transfer](docs/diagrams/07-sequence-transfer.png) |

All diagrams, with their PlantUML sources, are in [`docs/diagrams`](docs/diagrams).
</details>

## Getting Started

### Prerequisites
- **JDK 17+**
- **Node.js 20.19+** (or 22.12+)

### 1. Run the backend
```bash
./mvnw spring-boot:run
```
The API starts on **http://localhost:9090/api**. The H2 console is available at `/h2` (JDBC URL `jdbc:h2:mem:maindb`, user `sa`, password `admin`).

### 2. Run the frontend
```bash
cd frontend/eFinanceFront
npm install
npm run dev
```
The app opens on **http://localhost:5173**.

### Demo account
| Role | Email | Password |
|---|---|---|
| Administrator | `marko123@gmail.com` | `admin` |

To try the app as a regular user, create an account on the **Sign up** page.

> The database is in-memory, so all data is reset when the backend restarts.
>
> The JWT signing secret has a development default in `application.properties`; set the `JWT_SECRET` environment variable to override it.

## API Overview

All protected endpoints expect the JWT in the `Authorization` header (`Bearer <token>`). Every response uses the same envelope: `{ "success": true, "message": "...", "data": ... }`.

| Area | Endpoints | Access |
|---|---|---|
| Authentication | `POST /api/auth/register`, `POST /api/auth/login` | Public |
| Public stats | `GET /api/public/user-count` | Public |
| Wallets | `GET/POST /api/user/wallets`, `GET/PUT/DELETE /api/user/wallets/{id}`, `GET /{id}/transactions`, `PUT /{id}/archive`, `GET /api/user/currencies` | User |
| Transactions | `POST /api/user/transactions`, `POST /transfer`, `POST /search`, `PUT /{id}/recurrence`, `PUT /{id}/stop-recurrence` | User |
| Categories | `GET/POST /api/user/categories` | User |
| Savings goals | `GET/POST /api/user/savings-goals`, `DELETE /api/user/savings-goals/{walletId}` | User |
| Statistics | `POST /api/user/statistics` | User |
| Users | `GET /api/admin/users`, `PUT /{id}/block`, `PUT /{id}/unblock`, `GET /{id}/transactions`, `PUT /{id}/note` | Admin |
| Currencies | `GET/POST/PUT /api/admin/currencies` | Admin |
| Predefined categories | `GET/POST /api/admin/categories`, `PUT /{id}/remove`, `GET /usage` | Admin |
| Dashboard | `GET /api/admin/dashboard/total-balance`, `/user-count`, `/active-users`, `/average-balance`, `/top-month`, `/top-recent`, `POST /monitor` | Admin |

## Project Structure

```
eFinance-main/
├── src/main/java/com/eFinanceGroup10/eFinance/
│   ├── config/        # Security config, JWT filter, auditing
│   ├── controller/    # REST controllers (auth, user, admin, public)
│   ├── dto/           # Request/response records and the ApiResponse envelope
│   ├── model/         # JPA entities (User, Wallet, Transaction, Category, Currency, SavingsGoal) and enums
│   ├── repository/    # Spring Data JPA repositories with custom JPQL/SQL
│   ├── service/       # UserDetailsService, scheduler for recurring transactions
│   └── util/          # JwtUtil
├── src/main/resources/
│   ├── application.properties
│   └── data.sql       # Seed data (admin, demo user, currencies, categories, transactions)
├── frontend/eFinanceFront/
│   └── src/
│       ├── views/     # Pages (user and admin)
│       ├── components/ # TransactionTable, LoadingSpinner
│       ├── stores/    # Pinia auth store
│       ├── router/    # Routes with role guards
│       ├── api.ts     # Axios client that attaches the JWT
│       └── types.ts   # Response types and formatting helpers
└── docs/diagrams/     # UML diagrams (.puml + .png)
```

## Roadmap

- User profile page and a personalised home page
- Frontend for renaming wallets and stopping a recurrence (the API already supports both)
- Persistent database (PostgreSQL)
- Unit and integration tests for the services and controllers
