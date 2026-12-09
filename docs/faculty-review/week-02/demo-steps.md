# Week 2: Faculty Demonstration & Testing Guide

This guide details the step-by-step procedure to demonstrate live authentication, role-based security, backend report submission, and Android client sync.

---

## Prerequisites

1. **Terminal 1**: Backend Spring Boot service running on `http://localhost:8080` (or Docker MySQL + Backend).
2. **Android Studio**: Android Citizen App deployed on Android Emulator.

---

## Step 1: Start the Backend & Database

### Option A: Standalone In-Memory Mode (Zero Config - Recommended for Quick Demo)
```zsh
cd backend
mvn spring-boot:run
```
*(Uses built-in H2 in MySQL mode with Flyway schema migration and automated account seeding).*

### Option B: Docker MySQL + Spring Boot
```zsh
# 1. Start MySQL container
docker run -d --name flood-mysql -p 3306:3306 -e MYSQL_DATABASE=flood_response_dev -e MYSQL_USER=flood_user -e MYSQL_PASSWORD=flood_pass -e MYSQL_ROOT_PASSWORD=root_pass mysql:8.0

# 2. Run backend with MySQL profile
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## Step 2: Test Authentication & APIs via Swagger UI

Open your browser to: **`http://localhost:8080/swagger-ui.html`**

### 1. Test Admin Login (`POST /api/v1/auth/login`)
- Request Body:
```json
{
  "email": "raghul.admin@example.com",
  "password": "admin123"
}
```
- Click **Execute** and verify response:
```json
{
  "success": true,
  "message": "Authentication successful",
  "data": {
    "token": "eyJhbGciOi...",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "user": {
      "id": 1,
      "name": "Raghul (System Administrator)",
      "email": "raghul.admin@example.com",
      "role": "ADMIN"
    }
  }
}
```
- Copy the `token` string, click the green **Authorize** button at the top of Swagger UI, enter `Bearer <token>`, and click **Authorize**.

### 2. Test Citizen Login (`POST /api/v1/auth/login`)
- Request Body:
```json
{
  "email": "karthik@example.com",
  "password": "citizen123"
}
```
- Verify response returns `role: "CITIZEN"`.

---

## Step 3: Test Live Reporting from Android App

1. In **Android Studio**, click **Run 'app'** (`Shift + F10`) to deploy to your Android emulator.
2. On the **Login Screen**:
   - Tap **"Use Sample Account"** (or sign in with `karthik@example.com` / `citizen123`).
   - Notice the instant authentication and transition to the **Home Screen** displaying *"Hello, Karthik"*.
3. Tap **"Report Flood Incident"**:
   - Tap **"Use Current Location"** (or run `adb emu geo fix 79.1595 12.9716`).
   - Select Water Level: **Chest Level (1.5m)**.
   - Set Affected Casualties: **15**.
   - Enter Description: `Flooding near university residential block. Ground floor inundated.`
   - (Optional) Tap **"Add Photo"** to take a picture or attach an image.
   - Tap **"Submit Incident Report"**.
4. The report is submitted directly to the Spring Boot REST API (`POST /api/v1/reports`).
5. Verify on the **Report Details Screen**:
   - Status badge shows: **PENDING**
   - Coordinates: `12.97160° N, 79.15950° E`
   - Initial Assessment: **CRITICAL / HIGH PRIORITY**
   - Timeline Step 1: **Report Submitted**
6. Return to Home and open **"My Submitted Reports"**:
   - Verify the newly submitted live report appears dynamically in the list.

---

## Step 4: Verify Backend Database & Stored Images

### Check Report in Backend REST API
In terminal or browser:
```zsh
# Using the token from login:
curl -X GET http://localhost:8080/api/v1/reports \
  -H "Authorization: Bearer <TOKEN>"
```

### Check Image Stored in Local File Storage Abstraction
Inspect the local directory:
```zsh
ls -la backend/uploads/images/
```
*(You will see the stored image with a unique filename such as `FLOOD_1724653200000_a1b2c3d4.jpg` which is served at `http://localhost:8080/api/v1/reports/images/<filename>`)*.
