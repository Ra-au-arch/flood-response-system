# Week 1: macOS Setup & Run Commands

Complete terminal instructions to run and test all components on macOS (Apple Silicon M1/M2/M3/M4 & Intel).

---

## 1. Prerequisites Installation (macOS Homebrew)

If not already installed on your Mac, install JDK 17+ and Maven:
```zsh
# Install OpenJDK 17 and Maven
brew install openjdk@17 maven

# Ensure Java is on your PATH (add to ~/.zshrc if needed)
export PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH"
java -version
```

---

## 2. Running the Spring Boot Backend

### Option A: Standalone Dev Mode (H2 In-Memory - Zero Setup Required)
```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/backend
mvn spring-boot:run
```
- **Backend API**: `http://localhost:8080`
- **Interactive Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **Health Check**: `http://localhost:8080/api/v1/health`
- **H2 Database Web Console**: `http://localhost:8080/h2-console`  
  *(JDBC URL: `jdbc:h2:mem:flood_response_dev`, User: `sa`, Password: empty)*

---

### Option B: Docker MySQL Mode (Production Profile)
```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system

# Start ARM64 MySQL 8.0 container
docker compose up -d mysql-db

# Run Backend with prod profile
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

---

## 3. Running the Python ML Microservice

```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/ml-service

# Create and activate virtual environment
python3 -m venv venv
source venv/bin/activate

# Install dependencies
pip install -r requirements.txt

# Start FastAPI server
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```
- **Interactive Docs**: `http://localhost:8000/docs`
- **Health Endpoint**: `http://localhost:8000/health`

---

## 4. Running the Citizen Android App in Android Studio

1. Open **Android Studio**.
2. Select **File → Open...** and navigate to:  
   `/Users/raghul/.gemini/antigravity/scratch/flood-response-system/android-citizen`
3. Wait for Gradle sync to complete.
4. Launch an Android Emulator (Pixel 6 / 7 / 8 running API 30+).
5. Click the green **Run** button (`Shift + F10`) or run via terminal:
   ```zsh
   cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/android-citizen
   ./gradlew installDebug
   ```

### Setting GPS Location in Emulator
- **Fix ADB Command Not Found on macOS**:
  Run this once in your terminal to permanently add `adb` to your PATH:
  ```zsh
  echo 'export ANDROID_HOME="$HOME/Library/Android/sdk"' >> ~/.zshrc
  echo 'export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"' >> ~/.zshrc
  source ~/.zshrc
  ```
- **Instant Terminal Teleport Command**:
  ```zsh
  adb emu geo fix 79.1595 12.9716
  ```
- **Extended Controls GUI Method**:
  1. On the Emulator side toolbar, click the **... (Extended Controls)** button.
  2. Select the **Location** tab.
  3. Enter **Latitude**: `12.9716` and **Longitude**: `79.1595`.
  4. Click **Set Location**.

---

## 5. Running Automated Tests

### Backend Unit & Integration Tests
```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/backend
mvn test
```

### ML Service Tests
```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/ml-service
source venv/bin/activate
pytest
```
