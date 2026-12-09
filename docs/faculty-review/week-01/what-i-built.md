# Week 1 Review: What I Built (Polished Offline Prototype)

**Project**: AI-Driven Flood Disaster Response and Decision Support System Using Machine Learning  
**Milestone**: Week 1 - Citizen App Prototype and Foundation  
**Status**: Completed, Verified & Faculty-Demo Ready  

---

## 1. Executive Summary

During Week 1, I established a robust, credible, and fully working **Citizen Android Application Offline Prototype** paired with a **Spring Boot REST Backend Foundation** and a **Python FastAPI ML Microservice Skeleton**.

The Android mobile client delivers genuine device sensor and interactive location handling, real camera and gallery photographic evidence attachment, transparent local incident assessments, persistent account management, and strict form validation. All development/mock labels have been removed from the visible UI to ensure a professional, production-grade presentation.

---

## 2. Real vs. Local Functionality Breakdown

### Real Functionality Implemented
- **Real Android GPS Location Handling**:
  - Runtime permission management (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`).
  - Detection of disabled device location services with an actionable prompt to open Location Settings.
  - GPS fix acquisition using `FusedLocationProviderClient` with `LocationManager` fallback.
  - Displays real latitude, longitude, accuracy in metres (e.g. `±4.5m`), location source (`Current device location`), and capture timestamp.
  - Zero hardcoded coordinates — never displays location before acquisition.
- **Interactive OpenStreetMap Location Picker (`MapLocationPickerActivity`)**:
  - Free, open-source Android map powered by `osmdroid`.
  - Panning, zooming, and dynamic pin placement based on map center.
  - Manual coordinate entry fallback with strict validation ranges (`Latitude: -90 to 90`, `Longitude: -180 to 180`).
  - Tracks location sources: `Current device location`, `Selected on map`, `Entered manually`.
- **Real Local Photographic Evidence Attachment**:
  - Secure camera capture using `FileProvider` and app-private storage (`Pictures/`).
  - Gallery selection using modern Activity Result Contracts (`GetContent` for `image/*`).
  - Real thumbnail preview loading via memory-safe sampled decoding.
  - Displays actual file names with a working `Remove Photo` button.
  - Renders attached photos inside the Incident Details tracking screen.
- **Strict Report Submission Validation**:
  - Requires acquired/selected location, valid water depth selection, casualty count $> 0$, and situation description $\ge 10$ characters.
  - Photographic evidence remains optional.
- **Functional Local Authentication & Persistent Storage**:
  - Local citizen account registration and login backed by `SharedPreferences` JSON persistence.
  - Sample Account (`john@example.com` / `password123`) for fast faculty demonstration.
  - Separate reports per user account.
- **Honest Incident Assessment Presentation**:
  - Labeled `Initial Incident Assessment` based strictly on submitted parameters.
  - No fake ML percentage confidence.
  - Clear notice: *"Flood susceptibility analysis will be available after environmental-data processing."*

---

## 3. What Remains Local / Scheduled for Future Weeks
- **Backend REST Sync (Week 2)**: Mobile reporting currently persists to local app storage; live HTTP transmission to Spring Boot (`POST /api/v1/reports`) begins in Week 2.
- **ML Susceptibility Classifier & Spatial KDTree (Week 3)**: Ingestion of the raw Excel dataset, Random Forest training, and spatial feature matching will be implemented in Week 3.
- **Admin Leaflet Web Dashboard (Week 5)**: The web command console and emergency resource allocation will be built in Week 5.
