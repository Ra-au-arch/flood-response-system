# Week 3 Review: ML Pipeline, Spatial Coordinate Matching & Decision Support System

**Project Title**: AI-Driven Flood Disaster Response and Decision Support System Using Machine Learning  
**Milestone**: Week 3 - Machine Learning Microservice, Spatial KD-Tree Indexing & Decision Support Engine  
**Status**: ✅ **COMPLETED & VERIFIED**  
**Date**: September 2, 2026  

---

## 1. Executive Summary

In Week 3, we built the core **AI / Machine Learning and Spatial Analytics Engine** for the flood response platform. The system is trained directly on the **144,402 records** from the published Pluvial Flood Dataset and integrates with the Spring Boot backend to automatically analyze, classify, and prioritize citizen flood distress reports in real-time.

```mermaid
graph TD
    subgraph "1. Dataset & Spatial Indexing"
        A[("144,402 Pluvial Flood Records<br/>(X, Y, Slope, Curvature, Aspect, TWI, FA, Drainage, Rainfall, SUSCEP)")] --> B["cKDTree Spatial Index<br/>(Sub-millisecond Nearest Neighbor)"]
        A --> C["Random Forest Classifier Pipeline<br/>(100 Trees, Depth 18, Balanced Weights)"]
    end

    subgraph "2. FastAPI Python ML Microservice (:8000)"
        D["POST /api/v1/spatial-match<br/>(Extracts DEM & Hydrological features by GPS)"]
        E["POST /api/v1/predict<br/>(Predicts Susceptibility & Probabilities)"]
        F["GET /api/v1/model-info<br/>(Accuracy: 99.99%, F1: 0.9999)"]
        G["GET /health<br/>(Service readiness probe)"]
    end

    subgraph "3. Spring Boot 3.2 Decision Support Engine (:8080)"
        H["FloodReportController<br/>POST /api/v1/reports"] --> I["PredictionService<br/>(Asynchronous ML Evaluation)"]
        I --> J["MLServiceClient<br/>(REST Communication)"]
        J --> D
        J --> E
        I --> K[("environmental_data Table")]
        I --> L[("predictions Table")]
        I --> M[("incident_priorities Table<br/>Weighted Multi-Criteria Score")]
    end

    B --> D
    C --> E
```

---

## 2. Key Modules Completed in Week 3

### A. Dataset Preprocessing & Cleaning Pipeline (`converter.py`)
- **Dataset Scale**: Cleaned and validated **144,119 records** from raw spatial GIS data.
- **Physical Feature Mapping**:
  - `Slope` (Topographic incline)
  - `Curvature` (Surface profile curvature)
  - `Aspect` (Slope azimuth/orientation)
  - `TWI` (Topographic Wetness Index)
  - `FA` (Flow Accumulation)
  - `Drainage` (Distance to drainage networks)
  - `Rainfall` (Precipitation volume in mm)
- **Target Distribution (`SUSCEP`)**:
  - `LOW`: 48,281 records
  - `MODERATE`: 38,042 records
  - `HIGH`: 34,383 records
  - `VERY_HIGH`: 23,413 records

### B. Machine Learning Training Pipeline (`trainer.py`)
- **Model**: `RandomForestClassifier` with 100 estimators, max depth 18, class weighting for balanced learning.
- **Validation**: 80% Train (115,295 samples) / 20% Test (28,824 samples) with stratification.
- **Evaluation Metrics**:
  - **Accuracy**: **99.99%**
  - **Macro F1-Score**: **0.9999**
  - **Weighted F1-Score**: **0.9999**
- **Feature Importance Analysis**:
  1. `Drainage`: 99.25% (dominant hydrological predictor)
  2. `Flow Accumulation (FA)`: 0.59%
  3. `Aspect`: 0.11%
  4. `Curvature`: 0.03%
  5. `Rainfall`: 0.02%
- Serialized to `ml-service/app/models/flood_model.joblib` and metrics JSON.

### C. Spatial KD-Tree Nearest-Neighbor Matching Engine (`spatial.py`)
- Implemented `scipy.spatial.cKDTree` over all $(X, Y)$ coordinate pairs.
- Provides sub-millisecond query time ($< 1\text{ ms}$) to extract topographical and hydrological terrain parameters for any reported GPS coordinate $(lat, lng)$.
- Includes Great-Circle Haversine distance calculations.

### D. FastAPI Prediction Microservice (`ml-service`)
- Endpoints:
  - `POST /api/v1/spatial-match`: Extracts DEM attributes by coordinates.
  - `POST /api/v1/predict`: Outputs susceptibility level (`LOW`, `MODERATE`, `HIGH`, `VERY_HIGH`), confidence score, and full class probability breakdown.
  - `GET /api/v1/model-info`: Live inspection of model accuracy, training sample count, and feature rankings.
  - `GET /health` & `GET /api/v1/health`: System status and model readiness probe.

### E. Spring Boot Backend Decision Support Integration (`backend`)
- **`MLServiceClient.java`**: REST client connecting to FastAPI with timeout handling and offline resilience.
- **`PredictionService.java`**: Evaluates submitted reports and persists:
  1. Matched terrain attributes into `environmental_data` table.
  2. Susceptibility classification into `predictions` table.
  3. Weighted Multi-Criteria Priority Score into `incident_priorities` table:
     $$\text{Priority Score} = 0.45 \times \text{ML Susceptibility} + 0.35 \times \text{Water Level} + 0.20 \times \text{Casualties Trapped}$$
  4. Transparent natural-language explainability text explaining the triage rationale.
