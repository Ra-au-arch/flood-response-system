# Flood Susceptibility ML Microservice (`ml-service/`)

FastAPI-powered machine learning and spatial nearest-neighbor prediction service for flood susceptibility evaluation.

## Current Stage: Week 1 (Health-Check Skeleton)
- **Status**: Foundation & Health Check Skeleton active.
- **Model Status**: `UNTRAINED` (Pipeline & training scheduled for **Week 3**).
- **Available Endpoints**:
  - `GET /`: Service metadata and welcome.
  - `GET /health`: Detailed system health status, Python runtime, uptime, and model availability.
  - `GET /docs`: OpenAPI / Swagger interactive documentation.
  - `GET /redoc`: ReDoc API documentation.

## Running Locally (macOS)
```zsh
cd ml-service
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

## Running Tests
```zsh
pytest
```
