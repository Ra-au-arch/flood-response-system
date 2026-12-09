# Week 1: Known Limitations & Roadmap

In adherence to the strict weekly milestone progression rules, the following capabilities are scheduled for subsequent development weeks:

---

## 1. Machine Learning Susceptibility & Spatial Feature Lookup (Week 3 Scope)
- **Current Behavior**: The Python FastAPI service exposes health and runtime metadata endpoints (`GET /health`). The Android app displays initial rule-based assessments derived directly from citizen inputs (water depth & casualty counts) and explicitly notes: *"Flood susceptibility analysis will be available after environmental-data processing."* No fake confidence scores or simulated predictions are shown.
- **Scheduled Implementation (Week 3)**:
  - Ingestion and cleaning of the raw Excel dataset.
  - Training of the Scikit-learn `RandomForestClassifier` with stratified splitting and median imputation.
  - Spatial `KDTree` nearest-neighbor lookup matching citizen GPS coordinates `(lat, lng)` to dataset `(X, Y)` environmental features (slope, curvature, aspect, TWI, flow accumulation, drainage, rainfall).
  - Integration of live ML inference endpoints with Spring Boot.

---

## 2. Mobile REST API & Firebase Storage Synchronization (Week 2 Scope)
- **Current Behavior**: The Android app operates as an offline prototype saving accounts, reports, and photos locally via `SharedPreferences` and app-private storage. The Spring Boot backend exposes initial schema, health, and Swagger endpoints.
- **Scheduled Implementation (Week 2)**:
  - Role-based Spring Security (JWT / Firebase Authentication abstraction).
  - Integration of Android Citizen App with live backend endpoints:
    - `POST /api/v1/auth/login` & `POST /api/v1/auth/register`
    - `POST /api/v1/reports` (Distress incident reporting)
    - `GET /api/v1/reports/my-reports`
    - `GET /api/v1/reports/{id}`
  - Image storage abstraction with local disk and Firebase Cloud Storage fallbacks.

---

## 3. Administrator Leaflet Decision Support Dashboard (Week 5 Scope)
- **Current Behavior**: Master data, initial emergency resources, and incident status histories are seeded in the database.
- **Scheduled Implementation (Week 5)**:
  - Responsive web dashboard using HTML5, CSS3, JavaScript, Leaflet.js, and OpenStreetMap.
  - Interactive disaster map rendering geospatial markers, heatmaps, and priority queues.
  - Emergency asset allocation console allowing administrators to dispatch and release rescue teams and boats.
