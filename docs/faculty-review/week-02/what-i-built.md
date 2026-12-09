# Week 2: Real Citizen Reporting, Spring Security & Backend REST APIs

## 1. Executive Summary
Week 2 establishes live client-server communication between the **FloodGuard Citizen Android Application** and the **Spring Boot Disaster Response Backend**. It introduces enterprise-grade Spring Security role-based access control (`CITIZEN` and `ADMIN`), stateless JSON Web Tokens (JWT), automated database seeding, high-precision geospatial coordinate mapping, multipart photographic evidence handling with a local filesystem storage abstraction, and Retrofit 2 networking with offline resilience.

---

## 2. Completed Deliverables

### Module 1: Authentication & Role-Based Security
- **Spring Security 6 with Stateless JWT Filter Chain**:
  - Implemented `JwtTokenProvider` using HMAC-SHA256 signatures with claims: `userId`, `email`, `name`, and `role`.
  - Configured `JwtAuthenticationFilter` and `JwtAuthenticationEntryPoint` to secure private REST endpoints while exposing public endpoints (`/api/v1/auth/**`, `/api/v1/health`, Swagger UI, and `/api/v1/reports/public`).
  - Integrated `BCryptPasswordEncoder` for cryptographic one-way password hashing.
- **Authentication REST APIs (`/api/v1/auth/...`)**:
  - `POST /api/v1/auth/register`: Creates new user account, encrypts password, and returns a Bearer JWT.
  - `POST /api/v1/auth/login`: Authenticates credentials and returns a Bearer JWT.
  - `GET /api/v1/auth/me`: Retrieves current authenticated user profile.
- **Automated Database Seeding (`DatabaseInitializer.java`)**:
  - Implemented `CommandLineRunner` that automatically seeds accounts into the database upon startup:
    - **System Administrator**: `raghul.admin@example.com` / `admin123` (`ADMIN` Role)
    - **Citizen Account 1**: `karthik@example.com` / `citizen123` (`CITIZEN` Role)
    - **Citizen Account 2 (Sample Account)**: `john@example.com` / `password123` (`CITIZEN` Role)
    - **Emergency Resource Base**: Pre-seeded Rescue Boats, Ambulances, Medical Teams, Food Kits, and Shelter spaces.

### Module 2: Flood-Reporting Workflow & High-Precision Geolocation
- **High-Precision Geolocation Persistence**:
  - `latitude` and `longitude` are mapped as 64-bit IEEE 754 `DOUBLE` in Java and `DOUBLE NOT NULL` in MySQL (`V1__initial_schema.sql`).
  - Guarantees 15–17 decimal digits of precision without rounding or truncation, fully optimized for spatial KDTree nearest-neighbor dataset matching in Week 3.
- **Flood Report REST APIs (`/api/v1/reports/...`)**:
  - `POST /api/v1/reports`: Accepts JSON report submission defaulting to `PENDING` status.
  - `POST /api/v1/reports/submit`: Accepts multipart form data combining report parameters and image file uploads.
  - `GET /api/v1/reports/my-reports`: Retrieves distress reports submitted by the logged-in citizen ordered by newest first.
  - `GET /api/v1/reports/{id}`: Retrieves full incident details including priority scoring and audit history.
  - `GET /api/v1/reports/public`: Public distress feed for citizen awareness.
  - `GET /api/v1/reports/images/{fileName}`: Serves uploaded photographic evidence via static HTTP stream.
- **Local File System Image Storage Abstraction (`FileStorageService.java`)**:
  - Stores uploaded photos into `./uploads/images/` with UUID-based unique filenames.
  - Provides a complete local alternative to cloud Firebase Storage for local and offline faculty evaluation.
- **Rule-Based Initial Incident Assessment**:
  - Automated initial priority scoring ($1.0$ to $5.0$) based on reported water depth and stranded casualties.
  - Generates initial audit trail in `IncidentStatusHistory` table.

### Module 3: Android Citizen App Integration
- **Retrofit 2 & OkHttp Networking Engine**:
  - Built `ApiClient` targeting `http://10.0.2.2:8080/api/v1/` (Android Emulator gateway to macOS host).
  - Integrated `AuthInterceptor` to automatically inject `Authorization: Bearer <token>` into authenticated requests.
  - Implemented `SessionManager` backed by private `SharedPreferences` for token persistence.
- **Connected Activities**:
  - `LoginActivity`: Authenticates via `POST /api/v1/auth/login` or one-tap Sample Account.
  - `RegisterActivity`: Registers via `POST /api/v1/auth/register`.
  - `ReportIncidentActivity`: Submits live reports via multipart or JSON to `POST /api/v1/reports`.
  - `MyReportsActivity`: Fetches live submitted reports from `GET /api/v1/reports/my-reports`.
  - `ReportDetailsActivity`: Fetches live incident tracking data from `GET /api/v1/reports/{id}`.
- **Graceful Offline Resilience**:
  - If the backend is temporarily unreachable, all operations seamlessly fallback to local cache (`LocalDataManager`) so testing is never blocked.

---

## 3. What Remains Scheduled for Future Weeks
- **Week 3 (ML Susceptibility & Spatial KDTree)**: Excel environmental dataset ingestion, Random Forest training, and geographic coordinate KDTree matching.
- **Week 4 (Decision Support Engine)**: Multi-criteria emergency resource allocation algorithms.
- **Week 5 (Admin Leaflet Web Dashboard)**: Real-time web dispatch console for emergency responders.
- **Week 6 (End-to-End Integration & Final Polish)**: Final rehearsal, performance tuning, and defense presentation preparation.
