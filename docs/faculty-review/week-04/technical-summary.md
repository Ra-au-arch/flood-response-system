# Week 4 Faculty Review: Technical Architecture Summary

## 🏗️ Multi-Tier Architecture & Data Flow

```
[ Citizen Android App ] 📱
       │  (POST /api/v1/reports with GPS & Photo)
       ▼
[ Spring Boot Backend (:8080) ] ☕ ────────────► [ FastAPI ML Service (:8000) ] 🧠
       │                                              • cKDTree Spatial Query
       │                                              • Random Forest (99.99% Acc)
       │  (Saves Report, DEM Data, ML Prediction, Priority)
       ▼
[ H2 / PostgreSQL Database ] 🗄️
       ▲
       │  (Live Polling / WebSockets REST Telemetry)
       │
[ Admin Command Web Dashboard ] 💻
  ├── Leaflet.js GIS Spatial Map (OpenStreetMap Tiles)
  ├── Multi-Criteria Emergency Asset & Vehicle Allocation Engine
  ├── Rescue Strike Team Roster Management
  └── Chart.js Real-Time Risk Analytics
```

---

## ⚙️ Backend REST APIs Implemented in Week 4

| HTTP Method | Endpoint | Description | Security / Role |
|:---|:---|:---|:---|
| `GET` | `/api/v1/resources` | List all emergency equipment inventory with available vs total stock | Public / Authenticated |
| `PUT` | `/api/v1/resources/{id}` | Update resource stock counts | Admin |
| `GET` | `/api/v1/rescue-teams` | List NDRF strike teams with live availability status | Public / Authenticated |
| `PATCH` | `/api/v1/rescue-teams/{id}/status` | Update strike team availability (`AVAILABLE`, `ASSIGNED`, `DEPLOYED`, `STANDBY`) | Admin |
| `POST` | `/api/v1/reports/{reportId}/allocate` | Allocate vehicles/teams to an incident, validate inventory, decrement stock, and update lifecycle status | Citizen / Admin |
| `GET` | `/api/v1/reports/{reportId}/allocations` | View all resources and teams allocated to a specific incident report | Citizen / Admin |
| `GET` | `/api/v1/analytics/summary` | Real-time command center summary KPIs (Total Reports, Critical Incidents, Casualties, Fleet) | Public / Authenticated |
| `GET` | `/api/v1/analytics/susceptibility-distribution` | Breakdown of incidents categorized across `VERY_HIGH`, `HIGH`, `MODERATE`, and `LOW` flood zones | Public / Authenticated |
| `GET` | `/api/v1/analytics/priority-distribution` | Count of incidents categorized across `CRITICAL`, `HIGH`, `MEDIUM`, and `LOW` priority tiers | Public / Authenticated |

---

## 🛡️ Resource Allocation & Inventory Safety Guarantees
1. **Atomic Stock Decrement**: Uses database transactions (`@Transactional`) to guarantee inventory is never double-allocated.
2. **Over-Allocation Guards**: If requested units exceed available stock, the backend throws an `HTTP 409 Conflict` exception with detailed stock quantities.
3. **Comprehensive Audit Logging**: Every allocation creates an immutable record in `incident_status_history` recording the commander name, timestamp, assigned unit, and asset quantities.
