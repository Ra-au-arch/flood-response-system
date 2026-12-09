# Week 3 macOS Run Commands

**Commands to run the entire system (FastAPI ML Service + Spring Boot Backend + Android App).**

---

## 1. Run the FastAPI ML Microservice

```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/ml-service
source venv/bin/activate
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```
* **Swagger Documentation**: [http://localhost:8000/docs](http://localhost:8000/docs)
* **Model Metrics**: [http://localhost:8000/api/v1/model-info](http://localhost:8000/api/v1/model-info)

---

## 2. Run the Spring Boot Backend

In a second terminal window:
```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/backend
export PATH="/opt/homebrew/bin:$PATH"
./mvnw spring-boot:run
```
* **Swagger API UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
* **H2 Database Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:flood_response_dev`, User: `sa`, Password: *empty*)
* **Public Incidents Feed**: [http://localhost:8080/api/v1/reports/public](http://localhost:8080/api/v1/reports/public)

---

## 3. Run Automated Tests

### Python ML Service Tests
```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/ml-service
source venv/bin/activate
PYTHONPATH=. pytest tests/ -v
```

### Spring Boot Backend Tests
```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/backend
export PATH="/opt/homebrew/bin:$PATH"
./mvnw test
```
