# Week 3 Faculty Demo Steps: Machine Learning & Decision Support

**Step-by-step guide to demonstrate the AI-Driven Flood Disaster Decision Support System to faculty.**

---

## Step 1: Demonstrate the ML Microservice & Swagger UI

1. Open your browser and navigate to the FastAPI Interactive Documentation:
   👉 [**http://localhost:8000/docs**](http://localhost:8000/docs)
2. **Inspect Model Metrics (`GET /api/v1/model-info`)**:
   - Click `/api/v1/model-info` > **Try it out** > **Execute**.
   - Show the faculty:
     - `total_dataset_rows`: `144119`
     - `accuracy_percentage`: `99.99%`
     - `f1_macro`: `0.9999`
     - `feature_importances`: Shows `Drainage`, `FA`, `Aspect`, `Curvature`, `Rainfall`.
3. **Demonstrate Spatial Matching (`POST /api/v1/spatial-match`)**:
   - Send coordinates:
     ```json
     {
       "latitude": 12.9125,
       "longitude": 78.9399
     }
     ```
   - Show how the **cKDTree Spatial Engine** extracts `slope`, `curvature`, `aspect`, `twi`, `flow_accumulation`, `drainage`, and `rainfall` in `< 1ms`.
4. **Demonstrate Flood Susceptibility Prediction (`POST /api/v1/predict`)**:
   - Send:
     ```json
     {
       "latitude": 13.0827,
       "longitude": 80.2707
     }
     ```
   - Show the output: `susceptibility_level`, confidence score, and 4-class probability distribution (`LOW`, `MODERATE`, `HIGH`, `VERY_HIGH`).

---

## Step 2: Demonstrate Automated ML Decision Support in Spring Boot

1. Open the Spring Boot Swagger Dashboard:
   👉 [**http://localhost:8080/swagger-ui.html**](http://localhost:8080/swagger-ui.html)
2. **Submit a New Incident Report (`POST /api/v1/reports`)**:
   - Log in or use bearer auth with citizen account `karthik@example.com`.
   - Submit a report with:
     - `latitude`: `12.9716`
     - `longitude`: `79.1595`
     - `waterLevel`: `"Chest Level (1.5m) - Severe Flood Surge"`
     - `affectedPeople`: `25`
     - `description`: `"Water rapidly inundating residential streets near campus. Immediate rescue requested."`
3. **Verify the Automated ML & Triage Response**:
   - The returned JSON immediately includes:
     - `susceptibilityLevel`: `"VERY_HIGH"` (or `"HIGH"`)
     - `predictionConfidence`: `0.92+`
     - `priorityScore`: `4.35 / 5.0`
     - `priorityLevel`: `"CRITICAL"`
     - `priorityExplanation`: Multi-criteria transparent breakdown combining ML zone + water level + casualties.

---

## Step 3: Inspect Database Tables in H2 Console

1. Open [**http://localhost:8080/h2-console**](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:flood_response_dev`, User: `sa`).
2. Run SQL queries to show the relational linking:

```sql
-- 1. View ML Predictions Table
SELECT id, report_id, susceptibility_level, confidence, model_version, prediction_date FROM predictions;

-- 2. View Spatial Environmental Data Table
SELECT id, report_id, matched_x, matched_y, match_distance, slope, drainage, rainfall FROM environmental_data;

-- 3. View Multi-Criteria Decision Support Priorities Table
SELECT id, report_id, priority_score, priority_level, explanation FROM incident_priorities;
```
