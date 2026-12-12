# Savings Account Service
Opens savings accounts, searches them, and reports how many accounts each
branch opened in a period.

## Stack
Java 17 · Spring Boot 3.3 · Spring Data JPA · Lombok · PostgreSQL 16 · Docker Compose

## Getting Started

```bash
git clone https://github.com/USERNAME/savings-account-service.git
cd savings-account-service
```

## Endpoints

| Method | Path | Purpose |
|--------|------|---------|
| POST   | `/api/accounts/create/v1` | Open an account |
| GET    | `/api/accounts/search-account` | Search by customer name, paged |
| GET    | `/api/accounts/opening-report` | Openings per branch for a period |

Report parameters, all optional:

| Parameter | Default | Meaning |
|-----------|---------|---------|
| `from`, `to` | none | Opening date range, `YYYY-MM-DD` |
| `branchCode` | none | Report a single branch |
| `latestPerBranch` | 5 | Accounts listed per branch, capped at 50 |

## Sample Requests

Open an account:

```bash
curl -X POST http://localhost:8080/api/accounts/create/v1 \
  -H 'Content-Type: application/json' \
  -d '{
        "accountNumber": "9849050915",
        "customerName": "Agus Salim",
        "branchCode": "0101",
        "savingsType": "REGULAR",
        "initialDeposit": 500000
      }'
```

```bash
curl "http://localhost:8080/api/accounts/search-account?name=Agus"
curl "http://localhost:8080/api/accounts/search-account?name=Agus&page=0&size=5"
```

Opening report — whole bank, a single month, or one branch:

```bash
curl http://localhost:8080/api/accounts/opening-report
curl "http://localhost:8080/api/accounts/opening-report?from=2026-11-01&to=2026-12-30"
curl "http://localhost:8080/api/accounts/opening-report?branchCode=0101&latestPerBranch=3"
```