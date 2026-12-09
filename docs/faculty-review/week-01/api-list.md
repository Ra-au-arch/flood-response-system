# Week 1: REST API Specification & Endpoints

---

## 1. Spring Boot Backend APIs (`http://localhost:8080`)

| HTTP Method | Endpoint | Description | Auth Required | Request Body | Response Status |
|---|---|---|---|---|---|
| `GET` | `/` | Root service info & swagger links | None | None | `200 OK` |
| `GET` | `/api/v1/health` | System health & DB diagnostics | None | None | `200 OK` |
| `GET` | `/swagger-ui.html` | Interactive Swagger UI | None | None | `200 OK` (HTML) |
| `GET` | `/v3/api-docs` | OpenAPI 3.0 JSON specification | None | None | `200 OK` (JSON) |
| `GET` | `/h2-console` | H2 In-Memory Database Web Console | None | None | `200 OK` (Dev profile) |

### Sample Response: `GET /api/v1/health`
```json
{
  "success": true,
  "message": "System health status retrieved successfully",
  "data": {
    "status": "UP",
    "application": "flood-response-backend",
    "version": "1.0.0 (Week 1 Foundation)",
    "environment": "[dev]",
    "timestamp": "2026-08-20T10:45:00",
    "database": {
      "status": "UP",
      "databaseProduct": "H2 2.2.224",
      "totalReports": 3,
      "totalUsers": 3,
      "totalResources": 5
    },
    "systemMetrics": {
      "availableProcessors": 8,
      "freeMemoryBytes": 134217728,
      "totalMemoryBytes": 268435456,
      "maxMemoryBytes": 4294967296
    }
  }
}
```

---

## 2. Python FastAPI ML Microservice APIs (`http://localhost:8000`)

| HTTP Method | Endpoint | Description | Auth Required | Request Body | Response Status |
|---|---|---|---|---|---|
| `GET` | `/` | Microservice info & health links | None | None | `200 OK` |
| `GET` | `/health` | Runtime environment & model readiness | None | None | `200 OK` |
| `GET` | `/docs` | FastAPI Swagger / OpenAPI Docs | None | None | `200 OK` (HTML) |
| `GET` | `/redoc` | FastAPI ReDoc API Documentation | None | None | `200 OK` (HTML) |

### Sample Response: `GET /health`
```json
{
  "status": "UP",
  "service": "Flood Susceptibility ML Prediction Service",
  "version": "1.0.0",
  "environment": "development",
  "timestamp": "2026-08-20T10:45:00.000000",
  "model_status": "UNTRAINED (Week 1 Foundation Skeleton - Training scheduled for Week 3)",
  "model_loaded": false,
  "system_info": {
    "python_version": "3.13.7",
    "platform": "macOS",
    "processor": "arm",
    "architecture": "arm64"
  }
}
```
