# TechCore Hardware Marketplace (App A - Student 74378)

Cross-Application REST API Integration project (Team Project - IT, Vistula University).

- **Student ID:** `74378` (`vistula-team-project-74378`)
- **Partner Student ID:** `72564` (`vistula-team-project-72564`)
- **Technology Stack:** Java 21 + Spring Boot 3.5.16 (`RestClient`, Spring Data JPA, Jakarta Validation, OpenAPI/Swagger UI)
- **Local Database:** Isolated PostgreSQL table `products_74378` (H2 PostgreSQL-mode locally; Supabase PostgreSQL via IPv4 Session Pooler on Render)
- **Partner Integration:** Calls App B (`NordCampus Supply`, Python 3.12 + FastAPI) over HTTP REST

## Deployment Links

> After deploying both repositories on Render, replace the two placeholder URLs below with your live `.onrender.com` URLs, set `PARTNER_API_URL` on each Render service, commit, and submit in Platon.

- **Own Deployed Application (App A):** `[PASTE_APP_A_RENDER_URL_HERE]`
- **Partner Deployed Application (App B):** `[PASTE_APP_B_RENDER_URL_HERE]`
- **Partner GitHub Repository:** `https://github.com/vistula-team-project-72564/vistula-marketplace-integration`

## Application Description

TechCore Hardware Marketplace (`App A`) manages its own electronics and peripherals inventory (`Our Products`) backed exclusively by its own database (`products_74378`) while fetching partner catalog products (`External Supplier Products`) in real time from `App B` via backend-to-backend REST calls (`RestClient` to `{PARTNER_API_URL}/api/products`).

- **No cross-database access:** App A never connects to App B's database.
- **Cold-start resilience:** Backend requests use bounded timeouts (`8s` connect, `20s` read) and one automatic retry for Render free-tier wakes.
- **Graceful offline fallback:** When App B is unreachable or returns `5xx`, `GET /api/external/products` returns `{ "available": false, "error": "...", "products": [] }` while local CRUD (`Our Products`) continues operating without interruption.

## Architecture Diagram

```mermaid
flowchart LR
    UIA["App A Web UI (74378)<br/>TechCore Hardware"] -->|Same-origin fetch| AppA["App A Backend<br/>Java 21 + Spring Boot (:8080)"]
    UIB["App B Web UI (72564)<br/>NordCampus Supply"] -->|Same-origin fetch| AppB["App B Backend<br/>Python 3.12 + FastAPI (:8000)"]
    AppA -->|JDBC / JPA| DBA[("Supabase DB A<br/>table: products_74378")]
    AppB -->|SQLAlchemy| DBB[("Supabase DB B<br/>table: products_72564")]
    AppA -->|"GET /api/products (REST JSON)"| AppB
    AppB -->|"GET /api/products (REST JSON)"| AppA
```

![Cross-Application Architecture](doc/architecture.png)

## REST API Documentation

### Local Product CRUD & Info

| Method | Endpoint | Description | Typical Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/info` | Storefront metadata, stack, and partner URL | `200 OK` |
| `GET` | `/api/products` | List local hardware items (optional `?category=` & `?q=`) | `200 OK` |
| `GET` | `/api/products/{id}` | Get one product by ID | `200 OK`, `404` |
| `POST` | `/api/products` | Add new product to `products_74378` | `201`, `400` |
| `PUT` | `/api/products/{id}` | Update existing product | `200`, `400`, `404` |
| `DELETE` | `/api/products/{id}` | Delete product from `products_74378` | `204`, `404` |
| `GET` | `/api/external/products` | Backend proxy calling App B's `/api/products` | `200 OK` |

### Example Requests & JSON Responses

**Create a local product (`POST /api/products`):**

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "TECH-501",
    "name": "USB-C Dock Pro",
    "category": "Peripherals",
    "description": "Dual 4K HDMI gigabit dock",
    "price": 389.00,
    "stock": 12
  }'
```

**Response (`201 Created`):**

```json
{
  "id": 5,
  "sku": "TECH-501",
  "name": "USB-C Dock Pro",
  "category": "Peripherals",
  "description": "Dual 4K HDMI gigabit dock",
  "price": 389.00,
  "stock": 12,
  "supplierId": "74378",
  "supplierName": "TechCore Hardware (74378)",
  "updatedAt": "2026-12-24T20:45:00Z"
}
```

**Fetch partner supplier products via backend (`GET /api/external/products`):**

```json
{
  "available": true,
  "partnerId": "72564",
  "partnerName": "NordCampus Supply (72564)",
  "partnerBaseUrl": "https://nordcampus-72564.onrender.com",
  "fetchedAt": "2026-12-24T20:48:55Z",
  "latencyMs": 100,
  "error": null,
  "products": [
    {
      "id": 1,
      "sku": "OFF-101",
      "name": "Architect Clamp Desk Lamp",
      "category": "Lighting",
      "description": "Stepless brightness and warm-to-daylight color LED bar.",
      "price": 149.0,
      "stock": 12,
      "supplierId": "72564",
      "supplierName": "NordCampus Supply (72564)",
      "updatedAt": "2026-12-24T20:44:11.368898+00:00"
    }
  ]
}
```

**Offline Fallback Response (`GET /api/external/products` when App B is unreachable):**

```json
{
  "available": false,
  "partnerId": "72564",
  "partnerName": "NordCampus Supply (72564)",
  "partnerBaseUrl": "http://127.0.0.1:8000",
  "fetchedAt": "2026-12-24T20:49:10Z",
  "latencyMs": 9,
  "error": "External supplier temporarily unavailable: Connection refused",
  "products": []
}
```

## Running Locally

### Prerequisites
- Java 21 LTS (`java -version`)
- No external database needed locally (default profile uses H2 in `MODE=PostgreSQL`)

### 1. Run Automated Tests (5 Tests)

```bash
.\mvnw.cmd test   # Windows
./mvnw test       # macOS / Linux
```

### 2. Run Locally Integrated With Partner App B

Start App B (`72564`) on port `8000`, then run App A (`74378`) on port `8080`:

```bash
export PARTNER_API_URL="http://localhost:8000"
./mvnw spring-boot:run
```

Open `http://localhost:8080/` (or Swagger UI at `http://localhost:8080/swagger-ui.html`).

## Deploying on Render + Supabase

1. Create a Web Service on Render connected to `vistula-team-project-74378/vistula-marketplace-integration` using **Docker** runtime (`Dockerfile`).
2. Add environment variables on Render (using `74378`'s **Supabase Session Pooler** IPv4 URL from Supabase *Connect -> Session pooler*):
   - `SPRING_PROFILES_ACTIVE=postgres`
   - `DB_URL=jdbc:postgresql://<POOLER_HOST>:5432/postgres`
   - `DB_USER=postgres.<PROJECT_REF>`
   - `DB_PASSWORD=<YOUR_SUPABASE_DB_PASSWORD>`
   - `PARTNER_API_URL=https://<PARTNER_RENDER_SUBDOMAIN>.onrender.com`
3. Spring Boot automatically creates table `products_74378` (leaving existing `tasks`/`categories` untouched) and seeds 4 products if empty.

## Screenshots

### Bidirectional Integration Active (Local DB + External Partner API)
![App A Online](doc/screenshot-marketplace-online.png)

### Graceful Partner-Offline Fallback (Local CRUD Remains Operational)
![App A Offline Fallback](doc/screenshot-partner-offline.png)
