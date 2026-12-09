# AI-Driven Flood Disaster Response and Decision Support System Using Machine Learning

![System Status](https://img.shields.io/badge/System%20Status-Live%20Release-brightgreen)
![Platform](https://img.shields.io/badge/Platform-macOS%20%7C%20Apple%20Silicon%20%28ARM64%29-blue)
![Backend](https://img.shields.io/badge/Backend-Spring%20Boot%203.x%20%7C%20Java%2017%2B-orange)
![Mobile](https://img.shields.io/badge/Mobile-Android%20%28Java%2FXML%29-green)
![ML Microservice](https://img.shields.io/badge/ML%20Service-FastAPI%20%7C%20Python%203.10%2B-teal)

### Quick Links (Live on GitHub)
- **Live Admin Command Center (Web Dashboard):** [https://ra-au-arch.github.io/flood-response-system/](https://ra-au-arch.github.io/flood-response-system/)
  *(Syncs live citizen reports from Firebase Cloud Firestore directly in the browser. To connect full dispatch/ML actions, enter your Spring Boot backend or tunnel URL on the login screen.)*
- **Download Citizen Android App (APK v2.0.0):** [Download FloodGuard-Citizen-v2.0.0-debug.apk](https://github.com/Ra-au-arch/flood-response-system/releases/download/v2.0.0/FloodGuard-Citizen-v2.0.0-debug.apk)
  *(Android 7.0+ direct install; configure your backend server URL in app settings if connecting to a self-hosted or tunneled Spring Boot instance.)*

---

## 1. Project Overview

The **AI-Driven Flood Disaster Response and Decision Support System** is an end-to-end emergency management and public safety platform designed to streamline disaster response during catastrophic flood events. The system bridges the gap between on-ground citizen distress reporting and emergency command dispatch.

### Core Value Proposition
- **Citizen Empowerment**: Citizens report localized flooding with verified GPS coordinates, interactive map placement, water level severity, affected casualty estimations, and photo evidence.
- **Machine Learning Susceptibility Prediction**: Ingests geospatial and environmental attributes (slope, curvature, aspect, TWI, flow accumulation, drainage, rainfall) via spatial nearest-neighbor lookup and classifies regional susceptibility using a Scikit-learn Random Forest model.
- **Intelligent Decision Support**: Translates susceptibility, water severity, and casualty counts into a deterministic priority score (`Critical`, `High`, `Medium`, `Low`) and recommends emergency asset kits (Rescue Teams, Boats, Ambulances, Medical Teams, Food Kits).
- **Incident Lifecycle Command**: Enables administrators to review geospatial clusters on an OpenStreetMap dashboard, allocate available resources, and update rescue stages (`Pending` → `Assigned` → `In Progress` → `Completed`) with real-time tracking for citizens.

---

## 2. System Architecture

```
                    ┌──────────────────────────────────────────┐
                    │      Citizen Android Mobile App          │
                    │      (Java / XML / Material Design)      │
                    └─────────────────────┬────────────────────┘
                                          │ REST / JSON
                                          ▼
┌───────────────────────┐   HTTP   ┌───────────────────────────┐   Spatial   ┌───────────────────────────┐
│ Admin Web Dashboard   ├─────────►│  Spring Boot REST API     ├────────────►│  Python FastAPI Service   │
│ (HTML5/CSS3/Leaflet)  │◄─────────┤  (Java 17+, Hibernate)    │◄────────────┤  (KDTree + Random Forest) │
└───────────────────────┘          └─────────────┬─────────────┘             └───────────────────────────┘
                                                 │ JPA / Flyway
                                                 ▼
                                   ┌───────────────────────────┐
                                   │  MySQL Database 8.0       │
                                   │  (Docker Compose / H2)    │
                                   └───────────────────────────┘
```

For full architecture details, entity relationship diagrams, and sequence flows, see [docs/architecture.md](docs/architecture.md).

---

## 3. Repository Structure

```
flood-response-system/
├── README.md                          # Root project documentation
├── docker-compose.yml                 # Multi-container orchestration (ARM64)
├── .env.example                       # Environment configuration template
├── .gitignore                         # Project git ignore rules
├── data/
│   ├── raw/                           # Original Excel dataset
│   └── processed/                     # Cleaned data, model weights & metrics
├── docs/
│   ├── architecture.md                # Detailed technical architecture
│   └── faculty-review/                # Weekly faculty demonstration deliverables
│       ├── week-01/                   # Week 1 review artifacts & demo script
│       └── ...                        # Weeks 2-6
├── android-citizen/                   # Citizen Android Application (Java/XML)
│   ├── app/
│   │   ├── src/main/java/com/floodresponse/citizen/
│   │   └── src/main/res/layout/
│   └── build.gradle
├── backend/                           # Spring Boot REST API
│   ├── src/main/java/com/floodresponse/backend/
│   ├── src/main/resources/db/migration/
│   └── pom.xml
├── ml-service/                        # Python FastAPI Machine Learning Service
│   ├── app/
│   └── requirements.txt
└── admin-dashboard/                   # Admin Web Dashboard (Week 5)
    └── README.md
```

---

## 4. Target Environment & Prerequisites (macOS / Apple Silicon)

- **Operating System**: macOS (Compatible with Apple Silicon M1/M2/M3/M4 & Intel x86_64).
- **Java Development Kit**: JDK 17 or JDK 21+ (`brew install openjdk@17` or `brew install openjdk@21`).
- **Build Tool**: Maven 3.8+ (`mvn`) or bundled Maven wrapper (`./mvnw`).
- **Python**: Python 3.10+ (`python3 --version`).
- **Android Studio**: Android Studio (Ladybug / Hedgehog / Jellyfish / Koala) with Android SDK Platform 34 and an Android Virtual Device (AVD).
- **Docker & Docker Compose** (Optional for local MySQL; H2 in-memory mode supported out of the box).

---

## 5. Quick Start & Run Commands (macOS zsh)

### A. Run Spring Boot Backend
```zsh
# Navigate to backend directory
cd backend

# Option 1: Run with standalone H2 database (Zero setup required)
mvn spring-boot:run

# Option 2: Run with Docker MySQL
docker compose up -d mysql-db
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```
The Backend API will start at: `http://localhost:8080`  
Interactive Swagger API Docs: `http://localhost:8080/swagger-ui.html`  
Health Check: `http://localhost:8080/api/v1/health`

---

### B. Run Python ML Service
```zsh
# Navigate to ML service directory
cd ml-service

# Create and activate Python virtual environment
python3 -m venv venv
source venv/bin/activate

# Install dependencies
pip install -r requirements.txt

# Start FastAPI microservice
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```
FastAPI Interactive Docs: `http://localhost:8000/docs`  
ML Service Health: `http://localhost:8000/health`

---

### C. Run Citizen Android App
1. Open **Android Studio**.
2. Select **File → Open...** and choose the `android-citizen/` directory.
3. Allow Gradle to sync dependencies.
4. Launch an Android Emulator (Pixel 6 / 7 / 8 running API 30+).
5. Click **Run 'app'** (`Shift + F10`) or run via command line:
   ```zsh
   cd android-citizen
   ./gradlew installDebug
   ```

#### Setting Mock GPS Location in Android Emulator
1. On the Emulator toolbar, click the **... (Extended Controls)** button.
2. Select the **Location** tab.
3. Enter sample flood coordinates:
   - **Latitude**: `13.0827`
   - **Longitude**: `80.2707`
4. Click **Set Location**.
5. In the Citizen App "Report Incident" screen, tap **"Use Current Location"** to capture coordinates.

---

## 6. Offline Prototype Features (Week 1)

The Citizen Android App operates as a self-contained offline prototype:
- **Persistent Local Account Management**: Allows registering local accounts or using the preloaded Sample Account (`john@example.com` / `password123`) with persistent `SharedPreferences` storage.
- **Real Device GPS & Map Location Selection**: Real sensor acquisition with `FusedLocationProviderClient`, disabled-location detection, and an OpenStreetMap location picker with manual coordinate fallback.
- **Real Photo Evidence Attachment**: Secure camera capture using `FileProvider` and gallery image selection with thumbnail previews and removal support.
- **Transparent Local Assessments**: Provides rule-based initial priority assessments derived from water level and casualty counts without false claims of active ML prediction.

---

## 7. Faculty Review & Demonstration Guide

Each development week contains complete documentation, demo flows, and review artifacts in `docs/faculty-review/`:
- **Week 1**: [docs/faculty-review/week-01/what-i-built.md](docs/faculty-review/week-01/what-i-built.md)
  - 1-Minute Demonstration Script: [docs/faculty-review/week-01/one-minute-demo-script.md](docs/faculty-review/week-01/one-minute-demo-script.md)
  - Step-by-Step Demo Guide: [docs/faculty-review/week-01/demo-steps.md](docs/faculty-review/week-01/demo-steps.md)
  - UI Screen Previews: [docs/faculty-review/week-01/screenshots/](docs/faculty-review/week-01/screenshots/)
  - Technical Summary: [docs/faculty-review/week-01/technical-summary.md](docs/faculty-review/week-01/technical-summary.md)
  - API List: [docs/faculty-review/week-01/api-list.md](docs/faculty-review/week-01/api-list.md)
  - Test Results: [docs/faculty-review/week-01/test-results.md](docs/faculty-review/week-01/test-results.md)
  - Known Limitations: [docs/faculty-review/week-01/known-limitations.md](docs/faculty-review/week-01/known-limitations.md)

---

## 8. Automated Testing

### Backend Unit & Integration Tests
```zsh
cd backend
mvn test
```

### ML Service Tests
```zsh
cd ml-service
pytest
```

---

## 9. Known Limitations (Week 1 Scope)
- **ML Susceptibility Classifier**: Week 1 provides the FastAPI health-check skeleton and architecture. The Scikit-learn Random Forest model training and dataset ingestion will be implemented in **Week 3**.
- **Admin Dashboard UI**: The Leaflet/OpenStreetMap administrative dashboard will be built in **Week 5**.
- **Backend Auth Sync**: Week 1 Android app runs as an offline prototype; live backend JWT and Firebase authentication integration will be connected in **Week 2**.
