# LogiTrack — B2B SaaS Logistics Shipment Tracking Platform

A production-grade logistics platform featuring real-time shipment lifecycle tracking, role-based access control, background delay detection, and analytics dashboards.

## Architecture

```
┌─────────────┐     ┌─────────────────┐     ┌──────────┐
│  React SPA  │────▶│  Spring Boot    │────▶│ Postgres │
│  (Vite)     │◀────│  REST + WS API  │────▶│  Redis   │
└─────────────┘     └─────────────────┘     └──────────┘
```

| Layer      | Technology                                    |
|------------|-----------------------------------------------|
| Frontend   | React 18, Redux Toolkit, Tailwind CSS, Recharts |
| Backend    | Java 17, Spring Boot 3, Spring Security, JPA  |
| Database   | PostgreSQL 16                                 |
| Cache      | Redis 7                                       |
| Auth       | JWT (JJWT 0.12)                               |
| Real-time  | STOMP over WebSocket                          |
| Docs       | Swagger / OpenAPI 3                           |
| Deploy     | Docker Compose                                |

## Features

- **JWT Authentication** with role-based access (Admin / Operations / Customer)
- **Shipment Lifecycle** with state machine validation (Created → Picked Up → In Transit → Delivered)
- **Real-time Updates** via WebSocket (STOMP)
- **Delay Detection** background scheduler (auto-flags overdue shipments)
- **Analytics Dashboard** with Redis-cached KPIs and Recharts visualizations
- **Delay Alert System** with resolve workflow
- **Multi-tenant Architecture** — company-scoped data

## Quick Start (Docker)

```bash
# Clone and start all services
docker-compose up --build

# Access
# Frontend: http://localhost:3000
# Backend API: http://localhost:8080/api
# Swagger Docs: http://localhost:8080/swagger-ui.html
```

### Seed Accounts

| Email               | Password      | Role       |
|---------------------|---------------|------------|
| admin@logitrack.com | password123   | ADMIN      |
| ops@acme.com        | password123   | OPERATIONS |
| customer@swift.com  | password123   | CUSTOMER   |

## Local Development (without Docker)

### Prerequisites
- Java 17+, Maven 3.9+
- Node.js 20+, npm
- PostgreSQL 16, Redis 7

### Backend

```bash
# Set environment variables
export DB_URL=jdbc:postgresql://localhost:5432/logistics_db
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=<your-base64-secret>

# Run
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev   # → http://localhost:5173
```

The Vite dev server proxies `/api/*` and `/ws` to `localhost:8080`.

## API Reference

### Auth
| Method | Endpoint              | Access   | Description       |
|--------|-----------------------|----------|-------------------|
| POST   | `/api/auth/register`  | Public   | Create account    |
| POST   | `/api/auth/login`     | Public   | Get JWT token     |

### Shipments
| Method | Endpoint                         | Access          | Description           |
|--------|----------------------------------|-----------------|-----------------------|
| GET    | `/api/shipments`                 | Authenticated   | List (paginated)      |
| POST   | `/api/shipments`                 | Admin/Ops       | Create shipment       |
| GET    | `/api/shipments/{id}`            | Authenticated   | Get by ID             |
| PATCH  | `/api/shipments/{id}/status`     | Admin/Ops       | Update status         |
| GET    | `/api/shipments/track/{number}`  | Authenticated   | Get by tracking #     |

### Tracking & Alerts
| Method | Endpoint                       | Access        | Description            |
|--------|--------------------------------|---------------|------------------------|
| GET    | `/api/tracking/{shipmentId}`   | Authenticated | Tracking history       |
| GET    | `/api/alerts`                  | Admin/Ops     | List alerts (paginated)|
| PATCH  | `/api/alerts/{id}/resolve`     | Admin/Ops     | Resolve alert          |

### Analytics
| Method | Endpoint                             | Access | Description        |
|--------|--------------------------------------|--------|--------------------|
| GET    | `/api/analytics`                     | Admin  | Global analytics   |
| GET    | `/api/analytics/company/{companyId}` | Auth'd | Company analytics  |

## State Machine

```
CREATED → PICKED_UP → IN_TRANSIT → DELIVERED
                  ↕          ↕
               DELAYED ←─────┘
```

Any active status can transition to `DELAYED`. `DELAYED` can resume to `IN_TRANSIT` or skip to `DELIVERED`.

## Project Structure

```
├── src/main/java/com/logistics/platform/
│   ├── config/          # Security, JWT, Redis, WebSocket, OpenAPI
│   ├── controller/      # REST endpoints
│   ├── dto/             # Request/Response DTOs
│   ├── entity/          # JPA entities + enums
│   ├── event/           # Application events + listeners
│   ├── exception/       # Custom exceptions + global handler
│   ├── repository/      # Spring Data JPA repos
│   ├── scheduler/       # Delay detection cron job
│   └── service/         # Business logic
├── frontend/src/
│   ├── api/             # Axios instance with JWT interceptor
│   ├── components/      # Reusable UI (Sidebar, KpiCard, Timeline, etc.)
│   ├── pages/           # Route pages (Dashboard, Shipments, Analytics, Alerts)
│   └── store/           # Redux Toolkit slices
├── docker-compose.yml
├── seed.sql
└── README.md
```

## Testing

```bash
# Backend tests
mvn test

# Frontend tests
cd frontend && npm test
```

## License

MIT
