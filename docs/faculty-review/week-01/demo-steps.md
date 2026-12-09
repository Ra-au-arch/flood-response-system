# Week 1: Step-by-Step Faculty Demonstration Guide

Follow these exact steps to demonstrate the polished, working offline Android app prototype and backend foundation to the faculty panel.

---

## Part 1: Android Citizen App Demonstration

### Step 1: Open and Run the App
1. Open **Android Studio**.
2. Select **File → Open...** and choose `/Users/raghul/.gemini/antigravity/scratch/flood-response-system/android-citizen`.
3. Start an Android Emulator (e.g. Pixel 7 / Pixel 8 running API 34).
4. Run the app (`Shift + F10`).

### Step 2: Splash & Sign In Screen
1. Observe the clean splash screen showing **FloodGuard Citizen** and **Flood Disaster Response & Decision Support**.
2. On the Sign In screen, point out:
   - Input validation on email and password.
   - **"Use Sample Account"** button for fast 1-click evaluation, or registration option.
3. Tap **"Use Sample Account"** to sign in as John Citizen (or tap **"Register"** to create a new citizen account like Alex Rivera).

### Step 3: Citizen Home Dashboard
1. Notice the personalized greeting: *"Hello, John Citizen"*.
2. Review the active **Severe Flood Warning** alert banner.
3. Point out the **Emergency Helpline (112)** tap-to-call card.
4. Tap the large blue card: **"Report Flood Incident"**.

### Step 4: Report Incident — Real Location Handling
1. **Initial State**: Observe that the location shows *"No location selected yet"* (no hardcoded coordinates).
2. **Option A: Current Device Location (GPS)**:
   - Tap **"Use Current Location"**.
   - If prompted, tap **"While using the app"** for location permission.
   - The app acquires device GPS coordinates and displays:  
     `Lat: 13.08270° N, 80.27070° E (±4.5m)`  
     `Source: Current device location • Captured: <time>`
3. **Option B: Select Location on Map (OpenStreetMap)**:
   - Tap **"Select Location on Map"**.
   - Drag or tap on the map to pin a location.
   - Observe the live coordinate updates.
   - Tap **"Confirm Location"** -> Returned and displayed with `Source: Selected on map`.
   - Alternatively, tap **"Manual Input"** to test entering custom coordinates within range.

### Step 5: Report Incident — Parameters & Photo Evidence
1. **Water Level**: Tap the dropdown and select `Chest Level (1.5m) - Severe Flood Surge`.
2. **Affected People**: Tap `+` to set `15 People Trapped / Affected`.
3. **Description**: Type: *"Ground floor apartments flooded. 15 people trapped on second floor needing boat evacuation."*
4. **Photographic Evidence**:
   - Initial state shows *"No photo attached"*.
   - Tap **"Add Photo"** -> Select **"Take Photo"** (camera) or **"Choose from Gallery"**.
   - Attach an image.
   - Observe the real thumbnail preview and actual file name displayed.
   - Note the **"Remove Photo"** button (can be clicked to test clearing attachment).
5. Tap **"Submit Flood Report"**.

### Step 6: Incident Details & Tracking
1. The app immediately displays the **Incident Tracking Details** screen for your newly submitted report.
2. Review the **Initial Incident Assessment** card:
   - Priority Rating: `CRITICAL PRIORITY`
   - Plain-English explanation: *"Critical Priority: Hazardous water depth (Chest Level) with 15 affected individuals. Immediate rescue team deployment recommended."*
   - Honest Susceptibility Notice: *"Flood susceptibility analysis will be available after environmental-data processing."*
3. Review the **Recommended Emergency Response Assets**:
   - Swiftwater Rescue Team (1 Unit)
   - Inflatable Motorized Rafts (2 Units)
   - Emergency Ambulance Support (1 Unit)
   - Food & Clean Water Supply Kits (15 Units)
4. Review the **Photographic Evidence** container showing your attached photo.
5. Review the **4-Stage Tracking Timeline**:
   - `1. Report Submitted` (Completed with green checkmark)
   - `2. Rescue Team Assigned`
   - `3. Rescue Operation In Progress`
   - `4. Mission Completed`

### Step 7: My Reports Verification
1. Tap the Back button to return to Home.
2. Tap **"My Reported Incidents"**.
3. Confirm that your newly submitted report appears at the top with its status pill and priority badge.

---

## Part 2: Setting GPS Location in Android Emulator

### Method A: One-line Terminal Command (Instant Teleport)
Run this command in your macOS terminal while the Android emulator is running:
```zsh
adb emu geo fix 79.1595 12.9716
```
*(Note: `geo fix` syntax takes `<longitude> <latitude>`, so `79.1595` Longitude and `12.9716` Latitude).*

### Method B: Emulator Extended Controls GUI
1. On the Emulator side toolbar, click the **... (Extended Controls)** button.
2. Select the **Location** tab.
3. In the coordinate fields, enter:
   - **Latitude**: `12.9716`
   - **Longitude**: `79.1595`
4. Click **Set Location** (or "Save Point").

In the Citizen App's Report screen, tapping **"Use Current Location"** will capture and display the exact raw coordinates:
```
12.97160° N, 79.15950° E (±3.8m)
Source: Current device location • Captured: <time>
```

---

## Part 3: Backend & ML Health Verification

### Backend Swagger & Health Check
```zsh
cd backend
mvn spring-boot:run
```
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health Diagnostics: `http://localhost:8080/api/v1/health`

### ML Service Health Check
```zsh
cd ml-service
source venv/bin/activate
uvicorn app.main:app --host 0.0.0.0 --port 8000
```
- Interactive Docs: `http://localhost:8000/docs`
- Health Check: `http://localhost:8000/health`
