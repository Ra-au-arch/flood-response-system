# Week 2: macOS Terminal Commands & Run Guide

All commands are macOS and zsh compatible (supporting Apple Silicon and Intel).

---

## 1. Setting up Environment on macOS

Ensure Java 17+ and Maven are in your PATH:
```zsh
# Verify Java installation
java -version

# If Maven is not installed via brew:
brew install maven
```

---

## 2. Running Backend (Spring Boot)

### Option A: Standalone In-Memory Mode (Quick Demo)
```zsh
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/backend
mvn spring-boot:run
```

### Option B: Docker MySQL + Spring Boot
```zsh
# 1. Start MySQL 8 container (ARM64 Apple Silicon compatible)
docker run -d \
  --name flood-mysql \
  -p 3306:3306 \
  -e MYSQL_DATABASE=flood_response_dev \
  -e MYSQL_USER=flood_user \
  -e MYSQL_PASSWORD=flood_pass \
  -e MYSQL_ROOT_PASSWORD=root_pass \
  mysql:8.0

# 2. Run backend with MySQL dev profile
cd /Users/raghul/.gemini/antigravity/scratch/flood-response-system/backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## 3. Running Android Citizen App

1. Open Android Studio.
2. Select **File > Open** and choose:
   `/Users/raghul/.gemini/antigravity/scratch/flood-response-system/android-citizen`
3. Launch an Android Emulator (API 33 or 34).
4. Click **Run 'app'** (`Shift + F10`).

### Teleport Emulator Location to Exact Campus Coordinates
```zsh
adb emu geo fix 79.1595 12.9716
```

---

## 4. Testing Endpoints via cURL

### 1. Login as Admin (Raghul)
```zsh
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "raghul.admin@example.com", "password": "admin123"}' | json_pp
```

### 2. Login as Citizen (Karthik)
```zsh
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "karthik@example.com", "password": "citizen123"}' | json_pp
```

### 3. Submit a Flood Report via REST API
```zsh
# Replace <TOKEN> with the JWT from login
curl -s -X POST http://localhost:8080/api/v1/reports \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 12.9716,
    "longitude": 79.1595,
    "waterLevel": "Chest Level (1.5m) - Severe Flood Surge",
    "affectedPeople": 25,
    "description": "Severe flooding near residential quarters. Water level rising rapidly."
  }' | json_pp
```

### 4. Fetch Submitted Reports
```zsh
curl -s -X GET http://localhost:8080/api/v1/reports/my-reports \
  -H "Authorization: Bearer <TOKEN>" | json_pp
```
