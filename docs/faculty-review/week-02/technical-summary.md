# Week 2: Technical Architecture & Implementation Summary

## 1. System Architecture

```mermaid
graph TD
    A["Android Citizen App (Kotlin/Java)"] -->|"Retrofit 2 / OkHttp (JSON / Multipart)"| B["Spring Boot REST API Gateway (Port 8080)"]
    B --> C["JwtAuthenticationFilter"]
    C --> D["AuthController (/api/v1/auth)"]
    C --> E["FloodReportController (/api/v1/reports)"]
    D --> F["AuthService + BCrypt + JJWT"]
    E --> G["FloodReportService + FileStorageService"]
    F --> H[("MySQL Database / H2 Engine")]
    G --> H
    G --> I["Local Filesystem Image Storage (./uploads/images)"]
```

---

## 2. Security & Role Matrix

| Endpoint | HTTP Method | Permitted Roles | Description |
| :--- | :--- | :--- | :--- |
| `/api/v1/auth/register` | `POST` | `PUBLIC` | Register new citizen account |
| `/api/v1/auth/login` | `POST` | `PUBLIC` | Authenticate & retrieve Bearer JWT |
| `/api/v1/auth/me` | `GET` | `CITIZEN`, `ADMIN` | Retrieve current user profile |
| `/api/v1/reports` | `POST` | `CITIZEN`, `ADMIN` | Submit JSON flood distress report |
| `/api/v1/reports/submit` | `POST` | `CITIZEN`, `ADMIN` | Submit multipart report with photo |
| `/api/v1/reports/my-reports`| `GET` | `CITIZEN`, `ADMIN` | Retrieve citizen's own reports |
| `/api/v1/reports/{id}` | `GET` | `CITIZEN`, `ADMIN` | Retrieve incident details & timeline |
| `/api/v1/reports` | `GET` | `CITIZEN`, `ADMIN` | Retrieve all reports (filterable by status) |
| `/api/v1/reports/public` | `GET` | `PUBLIC` | Public warning & alert feed |
| `/api/v1/reports/images/**` | `GET` | `PUBLIC` | Serve uploaded photographic evidence |
| `/api/v1/reports/{id}/status`| `PATCH` | `ADMIN` | Update incident lifecycle status |

---

## 3. High-Precision Coordinate Mapping

For machine learning susceptibility lookup and spatial KDTree nearest-neighbor calculations (Week 3), coordinate precision is critical:

| Layer | Type | Precision / Description |
| :--- | :--- | :--- |
| **Android Sensor** | `double` | Captured via `FusedLocationProviderClient` |
| **Android DTO** | `Double` | Serialized in JSON request payload |
| **Spring DTO** | `Double` | Validated via `@DecimalMin` / `@DecimalMax` |
| **JPA Entity** | `Double` | Java 64-bit IEEE 754 float |
| **MySQL Table** | `DOUBLE` | Preserves full 15-17 decimal digits ($< 1\,\text{mm}$ physical resolution) |

---

## 4. Pre-Seeded Demonstration Accounts

| Role | Name | Email | Password | Phone |
| :--- | :--- | :--- | :--- | :--- |
| **ADMIN** | Raghul (System Administrator) | `raghul.admin@example.com` | `admin123` | `+91-9876543210` |
| **ADMIN** | Raghul | `raghul@floodguard.org` | `admin123` | `+91-9876543210` |
| **CITIZEN**| Karthik | `karthik@example.com` | `citizen123` | `+91-9876543211` |
| **CITIZEN**| John Citizen (Sample Account) | `john@example.com` | `password123` | `+1-555-0143` |
