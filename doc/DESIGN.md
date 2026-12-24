# Design & Decision Log: App A (74378 - TechCore Hardware)

## Understanding Summary
- **System:** App A (`74378`, Java 21 + Spring Boot 3.5.16) of a bidirectional Cross-Application REST API Integration with App B (`72564`, Python 3.12 + FastAPI).
- **Local Storefront:** TechCore Hardware (`products_74378` PostgreSQL table on Supabase / H2 locally).
- **External Supplier:** Calls App B's `/api/products` via backend `RestClient` (`PARTNER_API_URL`) with timeout, single retry, and non-blocking offline fallback.

## Assumptions
- Render free tier runs with `512 MB` RAM and sleeps after 15 min idle, so JVM memory is capped (`-Xmx256m`) and partner calls tolerate ~20s read timeouts.
- Zero secrets are committed; `DB_URL`, `DB_USER`, `DB_PASSWORD`, and `PARTNER_API_URL` come strictly from environment variables.

## Decision Log
| Decision | Options | Chosen & Why |
| :--- | :--- | :--- |
| Partner sync | On-demand proxy vs cache vs worker | **On-demand proxy + fallback**: live REST proof, zero stale state, resilient local CRUD. |
| Schema management | Hibernate `update` vs Flyway vs idempotent SQL | **`CREATE TABLE IF NOT EXISTS products_74378`**: coexists safely with earlier Supabase tables. |
| Cross-stack partner | Java+Java vs Java+Python | **Java (`74378`) + Python (`72564`)**: proves stack-independent REST JSON contract. |

## Design Read (antislop-ui)
- **Brand Personality:** Industrial hardware workbench, direct and factual.
- **Dials:** `ENERGY 2 (Balanced) / RHYTHM 2 (Structured asymmetric panels) / MOTION 1 (Hover & focus only)`
- **Palette (3 cores + 1 accent):** Warm paper `#f6f4ef`, crisp white `#ffffff`, deep ink `#1c1e21`, muted slate `#4a4f57`, accent terracotta `#b4432c`, secondary cobalt `#1d4d85` (for external supplier origin distinction).
- **Typography:** Georgia serif headings + Segoe UI body + Consolas monospace SKU/telemetry readouts.
