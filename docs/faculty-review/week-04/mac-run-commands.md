# Week 4: macOS Run & Launch Commands

Here are the terminal commands to run all three services simultaneously on macOS.

---

### Terminal 1: Start FastAPI Python AI Microservice (:8000)
```bash
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/ml-service
source venv/bin/activate
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```
* **API Documentation**: `http://localhost:8000/docs`

---

### Terminal 2: Start Spring Boot Backend (:8080)
```bash
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/backend
export PATH="/opt/homebrew/bin:$PATH"
./mvnw spring-boot:run
```
* **Admin Command Web Dashboard**: `http://localhost:8080/dashboard/index.html`
* **Swagger REST API UI**: `http://localhost:8080/swagger-ui.html`
* **H2 Database Console**: `http://localhost:8080/h2-console` (`jdbc:h2:mem:flood_response_dev`, User: `sa`)

---

### Terminal 3: Open Admin Dashboard in Browser
```bash
# Option A: View directly through Spring Boot server (Recommended)
open http://localhost:8080/dashboard/index.html

# Option B: Or open local standalone HTML file
open /Users/raghul/.gemini/antigravity/scratch/flood-response-system/admin-dashboard/index.html
```

---

### Terminal 4: Android Citizen App (Android Studio)
* Open `/Users/raghul/.gemini/antigravity/scratch/flood-response-system/android-citizen` in **Android Studio**.
* Press **Run (▶️)** to launch on the emulator.
