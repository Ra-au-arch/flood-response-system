# Week 1: Technical Architecture & Implementation Summary

---

## 1. Technology Stack Utilized

| Tier | Component | Technology / Framework | Key Libraries & Standards |
|---|---|---|---|
| **Mobile Client** | Android Citizen App | Java 17, XML Layouts | Material Components 1.11, ConstraintLayout 2.1, RecyclerView 1.3, CardView |
| **Backend API** | Spring Boot REST API | Java 17+, Spring Boot 3.2.4 | Spring Data JPA, Spring Validation, Springdoc OpenAPI 2.3.0, Flyway 10, Lombok |
| **Data Persistence** | Relational Database | MySQL 8.0 / H2 In-Memory | Hibernate ORM, Flyway DDL Migrations |
| **ML Microservice** | Python ML Service | Python 3.10+, FastAPI | Uvicorn, Pydantic v2, Scikit-learn ready, Joblib |
| **Containerization** | Multi-Service Dev | Docker Compose | ARM64 platform images for Apple Silicon |

---

## 2. Android Architecture & State Management

```
┌────────────────────────────────────────────────────────┐
│                   Android Citizen UI                   │
│                                                        │
│  SplashActivity ──► LoginActivity ──► MainActivity     │
│        ▲                   ▲               │           │
│        │                   │               ├─► ReportIncidentActivity
│        └───────── RegisterActivity         ├─► MyReportsActivity
│                                            └─► ReportDetailsActivity
└───────────────────────────┬────────────────────────────┘
                            │ Method Invocations
                            ▼
┌────────────────────────────────────────────────────────┐
│             DemoDataManager (Singleton)                │
│                                                        │
│  - In-Memory User State (Active Citizen Session)       │
│  - Incident Repository (Seeded & Newly Submitted)      │
│  - Simulated AI Susceptibility Scoring Engine          │
│  - Simulated Decision Support Resource Matrix          │
└────────────────────────────────────────────────────────┘
```

- **Clean Decoupling**: UI controllers (Activities) interact exclusively with the `DemoDataManager` repository layer. In Week 2, `DemoDataManager` will be backed by Retrofit/OkHttp REST API clients communicating with the Spring Boot backend without requiring UI rewrites.
- **Form Validation**: `ValidationUtil` validates email syntax, password lengths, and required multiline text descriptions before state commits.
- **Fail-Safe Fallbacks**: If GPS hardware or camera permissions are unavailable on an emulator, the user can select from a curated list of mock coordinates and sample photographic evidence.

---

## 3. Spring Boot Backend Architecture

- **Entities & DDL Mapping**: 10 clean JPA entities:
  - `User`: Citizen and Admin user management.
  - `FloodReport`: Core incident distress record with geospatial latitude/longitude coordinates.
  - `EnvironmentalData`: 1-to-1 association capturing slope, curvature, aspect, TWI, flow accumulation, drainage, and rainfall.
  - `Prediction`: 1-to-1 association storing AI susceptibility level, confidence rating, and model version tag.
  - `IncidentPriority`: 1-to-1 association storing calculated priority score, priority level enum, and plain-English explanation.
  - `Resource` & `RescueTeam`: Emergency inventory and strike units.
  - `ResourceAllocation`: Many-to-one junction recording dispatched assets.
  - `IncidentStatusHistory`: Audit log tracking transitions (`Pending` → `Assigned` → `In Progress` → `Completed`).
  - `ImageAttachment`: Photographic evidence metadata.
- **Flyway Migrations**:
  - `V1__initial_schema.sql`: Full schema creation with foreign keys and indexes.
  - `V2__seed_initial_data.sql`: Seed data for immediate runtime testing.
- **Global Error Handling**: `@RestControllerAdvice` mapping validation errors to RFC-7807 structured JSON error representations.
- **Swagger / OpenAPI**: Auto-generated documentation at `/swagger-ui.html`.

---

## 4. ML Service Architecture & Spatial Strategy

- **FastAPI Core**: Lightweight ASGI microservice running on Uvicorn.
- **Week 1 Status**: `/health` endpoint returning system runtime statistics and model state (`UNTRAINED`).
- **Week 3 Integration Strategy**:
  - Training pipeline will clean raw Excel dataset, impute missing values with training set medians, fit Scikit-learn `RandomForestClassifier`, and index `(X, Y)` coordinates with a spatial `KDTree`.
  - When Spring Boot invokes `POST /api/v1/predict`, the service will query the KDTree for nearest environmental features, execute the Random Forest classifier, and return susceptibility and confidence.
