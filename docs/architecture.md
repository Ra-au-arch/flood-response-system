# System Architecture & Technical Specifications

**Project Title**: AI-Driven Flood Disaster Response and Decision Support System Using Machine Learning  
**Document Version**: 1.0 (Week 1 Foundation)

---

## 1. High-Level Architecture Overview

The system is designed as a distributed, service-oriented disaster management platform comprising four core tiers:
1. **Citizen Tier**: Native Android Application (Java/XML) empowering citizens to submit geolocated flood incident reports, capture real-time parameters, attach photographic evidence, view AI predictions, and track rescue operations in real time.
2. **Backend API & Orchestration Tier**: Java Spring Boot 3 REST API managing business workflows, database persistence (JPA/Hibernate on MySQL), role-based security, audit logging, and coordination between the spatial search engine and ML service.
3. **Machine Learning & Spatial Engine Tier**: Python FastAPI microservice utilizing Scikit-learn (Random Forest Classifier) for susceptibility classification and KDTree spatial indexing for nearest-neighbor environmental attribute retrieval.
4. **Emergency Decision Support & Admin Tier**: Responsive web dashboard equipped with OpenStreetMap / Leaflet GIS mapping for emergency commanders to review incidents, evaluate AI resource recommendations, and allocate rescue teams.

```mermaid
graph TD
    subgraph Client Tier
        AndroidApp["Citizen Android App (Java/XML)"]
        AdminWeb["Admin Decision Dashboard (HTML/CSS/JS/Leaflet)"]
    end

    subgraph Backend Orchestration Tier
        Gateway["Spring Boot REST API (:8080)"]
        AuthModule["Role Security & Auth"]
        ReportService["Incident Service"]
        DecisionEngine["Decision Support & Priority Engine"]
        ResourceService["Resource Allocation Manager"]
    end

    subgraph Data & Storage Tier
        MySQL[(MySQL 8.0 Database)]
        Flyway["Flyway Schema Migrations"]
        Storage["Storage Abstraction (Firebase/Local)"]
    end

    subgraph AI & Spatial Tier
        FastAPIService["Python FastAPI ML Service (:8000)"]
        KDTreeIndex["KDTree Spatial Index (X, Y)"]
        RFModel["Random Forest Susceptibility Classifier"]
    end

    AndroidApp -->|REST / JSON| Gateway
    AdminWeb -->|REST / JSON| Gateway

    Gateway --> AuthModule
    Gateway --> ReportService
    Gateway --> DecisionEngine
    Gateway --> ResourceService

    ReportService -->|JPA / Hibernate| MySQL
    ResourceService -->|JPA / Hibernate| MySQL
    Flyway --> MySQL

    ReportService -->|HTTP JSON (Lat, Lng)| FastAPIService
    FastAPIService --> KDTreeIndex
    KDTreeIndex -->|Environmental Features| RFModel
    RFModel -->|Susceptibility Level & Confidence| FastAPIService
    FastAPIService -->|Prediction & Env Data| ReportService

    DecisionEngine -->|Calculates Priority & Recommendations| ReportService
```

---

## 2. End-to-End Incident Lifecycle

```mermaid
sequenceDiagram
    autonumber
    actor Citizen as Citizen User
    participant App as Android Citizen App
    participant API as Spring Boot Backend
    participant ML as FastAPI ML Service
    participant DB as MySQL Database
    actor Admin as Emergency Commander
    participant Dashboard as Admin Dashboard

    Citizen->>App: Launch App (Demo / Auth)
    Citizen->>App: Fill Flood Report (GPS, Water Level, Affected People, Photo)
    Citizen->>App: Tap "Submit Report"
    App->>API: POST /api/v1/reports
    API->>DB: Save Initial FloodReport (Status: PENDING)
    API->>ML: POST /api/v1/predict (Latitude, Longitude)
    ML->>ML: KDTree lookup for nearest (X, Y) environmental attributes
    ML->>ML: Random Forest model predicts Susceptibility (Very_Low .. Very_High)
    ML-->>API: Return Susceptibility, Confidence, Environmental Features
    API->>API: Evaluate Decision Engine (Compute Priority Score, Level, & Recommended Resources)
    API->>DB: Save EnvironmentalData, Prediction, and IncidentPriority
    API-->>App: Return Full Report Details with AI Assessment
    App-->>Citizen: Display AI Susceptibility, Priority Badge, Tracking Timeline

    Admin->>Dashboard: Open Emergency Console
    Dashboard->>API: GET /api/v1/admin/reports
    API-->>Dashboard: Return Pending Incidents + Spatial Coordinates
    Dashboard-->>Admin: Render Map Markers & Priority Queue
    Admin->>Dashboard: Inspect Report & Select Rescue Team / Boats / Medical
    Dashboard->>API: POST /api/v1/admin/reports/{id}/allocate
    API->>DB: Validate Resource Availability & Save ResourceAllocation
    API->>DB: Update FloodReport Status -> ASSIGNED / IN_PROGRESS
    API->>DB: Log IncidentStatusHistory

    App->>API: GET /api/v1/reports/{id}/timeline
    API-->>App: Return Updated Status (Assigned / In Progress)
    App-->>Citizen: Update Live Tracking Progress
```

---

## 3. Database Entity Relationship Model

```mermaid
erDiagram
    USERS ||--o{ FLOOD_REPORTS : submits
    USERS {
        bigint id PK
        varchar name
        varchar email
        varchar password_hash
        varchar role "CITIZEN | ADMIN"
        timestamp created_at
    }

    FLOOD_REPORTS ||--|| ENVIRONMENTAL_DATA : contains
    FLOOD_REPORTS ||--|| PREDICTIONS : receives
    FLOOD_REPORTS ||--|| INCIDENT_PRIORITIES : calculated_for
    FLOOD_REPORTS ||--o{ RESOURCE_ALLOCATIONS : receives
    FLOOD_REPORTS ||--o{ INCIDENT_STATUS_HISTORY : tracks
    FLOOD_REPORTS ||--o{ IMAGE_ATTACHMENTS : includes

    FLOOD_REPORTS {
        bigint id PK
        bigint citizen_id FK
        double latitude
        double longitude
        varchar water_level
        int affected_people
        text description
        varchar image_url
        varchar status "PENDING | ASSIGNED | IN_PROGRESS | COMPLETED"
        timestamp created_at
        timestamp updated_at
    }

    ENVIRONMENTAL_DATA {
        bigint id PK
        bigint report_id FK
        double matched_x
        double matched_y
        double match_distance
        double slope
        double curvature
        double aspect
        double twi
        double flow_accumulation
        double drainage
        double rainfall
    }

    PREDICTIONS {
        bigint id PK
        bigint report_id FK
        varchar susceptibility_level "VERY_LOW | LOW | MODERATE | HIGH | VERY_HIGH"
        double confidence
        varchar model_version
        timestamp prediction_date
    }

    INCIDENT_PRIORITIES {
        bigint id PK
        bigint report_id FK
        double priority_score
        varchar priority_level "LOW | MEDIUM | HIGH | CRITICAL"
        text explanation
    }

    RESOURCES ||--o{ RESOURCE_ALLOCATIONS : allocated_as
    RESOURCES {
        bigint id PK
        varchar resource_type "RESCUE_TEAM | BOAT | AMBULANCE | MEDICAL_TEAM | FOOD_KIT"
        int total_quantity
        int available_quantity
    }

    RESCUE_TEAMS {
        bigint id PK
        varchar team_name
        text members
        varchar availability "AVAILABLE | DEPLOYED | STANDBY"
    }

    RESOURCE_ALLOCATIONS {
        bigint id PK
        bigint report_id FK
        bigint resource_id FK
        int quantity_allocated
        varchar allocated_by
        timestamp allocated_at
    }

    INCIDENT_STATUS_HISTORY {
        bigint id PK
        bigint report_id FK
        varchar old_status
        varchar new_status
        varchar changed_by
        timestamp changed_at
        text note
    }

    IMAGE_ATTACHMENTS {
        bigint id PK
        bigint report_id FK
        varchar image_url
        varchar file_name
        bigint file_size
        timestamp uploaded_at
    }
```

---

## 4. Decision Support & Resource Recommendation Matrix

The priority scoring algorithm transparently integrates:
1. **Predicted Flood Susceptibility** (Weight: 40%) - Very_Low (1), Low (2), Moderate (3), High (4), Very_High (5).
2. **Citizen-Observed Water Level** (Weight: 35%) - Ankle (1), Knee (2), Waist (3), Chest (4), Submerged/Roof (5).
3. **Human Impact / Affected People Count** (Weight: 25%) - 0-5 (1), 6-20 (2), 21-50 (3), 51-100 (4), 100+ (5).

$$\text{Priority Score} = 0.40 \cdot S + 0.35 \cdot W + 0.25 \cdot P$$

| Score Range | Priority Level | Recommended Resources |
|---|---|---|
| $4.0 - 5.0$ | **CRITICAL** | Quick Response Rescue Team, Inflatable Boats, Ambulance, Emergency Medical Team, High-Priority Food/Ration Kits |
| $3.0 - 3.9$ | **HIGH** | Rescue Team, Motorized Boats, First Aid Support, Food Kits |
| $2.0 - 2.9$ | **MEDIUM** | Field Assessment Team, Sandbag Deployment, Standby Boat Support |
| $1.0 - 1.9$ | **LOW** | Local Monitoring Patrol, Citizen Advisory Broadcast |

---

## 5. Security & Error Handling Standard
- **Bean Validation**: All API inputs validated via `@Valid` annotations (`@NotNull`, `@Size`, `@Min`, `@Max`).
- **Global Error Handling**: Standardized RFC-7807 compliant error format (`timestamp`, `status`, `error`, `message`, `path`, `fieldErrors`).
- **Role Isolation**:
  - `CITIZEN`: Submit reports, view own submitted reports, view report tracking status.
  - `ADMIN`: View all incidents across region, allocate emergency assets, update incident lifecycle status.
- **Fail-Safe Fallbacks**: Local Demo Mode in Android and H2 In-Memory mode in Spring Boot allow complete offline evaluation without external network dependencies.
