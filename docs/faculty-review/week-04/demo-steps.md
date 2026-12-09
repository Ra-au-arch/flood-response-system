# Week 4 Faculty Review: Demonstration Steps

Follow these exact steps to present the **Week 4 Emergency Command Center & Live Dispatching Engine** to faculty.

---

### Step 1: Open the Admin Command Web Dashboard
1. Open your browser and navigate to:
   ```
   http://localhost:8080/dashboard/index.html
   ```
   *(Or open `admin-dashboard/index.html` directly in your browser)*
2. Point out:
   * **Live Telemetry & Clock**: Continuous UTC/Local clock and live system status.
   * **Top KPI Cards**: Real-time counter of Active Incidents, Critical Alerts, Casualties Trapped, and Fleet Readiness.

---

### Step 2: Demonstrate the Real-Time GIS Spatial Flood Map
1. Show the interactive Leaflet map with color-coded incident markers:
   * Point to the **🔴 Red Pulsing Marker** (Incident #1 or #2 with Critical priority and rooftop submersion).
   * Point to the **🟢 Green Marker** (Minor knee-level water logging).
2. Click on a marker to open the interactive popup card:
   * Show Reporter details (`+91-...`, email).
   * Show the matched **AI Susceptibility Zone** (`VERY HIGH`) and casualties trapped.

---

### Step 3: Demonstrate Multi-Criteria Incident Inspection & Asset Dispatch
1. Click **"⚡ Dispatch"** on an incident (or in the table).
2. The **Emergency Dispatch & Dossier Modal** opens:
   * **Citizen Dossier**: Shows GPS coordinates, water level, description, and attached photos.
   * **AI Decision Support**: Shows the mathematical multi-criteria assessment and model confidence.
   * **Assign Vehicles & Assets**:
     * Allocate `2x Inflatable Boats`
     * Allocate `1x Ambulance`
     * Allocate `50x Food Kits`
   * **Assign Strike Team**: Select `Alpha NDRF Strike Unit`.
   * **Update Status**: Set target status to `ASSIGNED` or `IN_PROGRESS`.
   * **Commander Notes**: Type `"Assigned Alpha NDRF unit with 2 motorized boats for immediate evacuation."`
3. Click **"Confirm Emergency Dispatch"**:
   * A success toast notification appears.
   * The incident status changes to `ASSIGNED` or `IN_PROGRESS`.
   * The **Vehicle Inventory stock updates and decrements automatically**.

---

### Step 4: Verify Instant Synchronization on Android Citizen App
1. Open the Android Citizen App.
2. Open the distressed incident in **My Reports**.
3. Point out that **Step 2 (Rescue Team Assigned)** or **Step 3 (In Progress)** is now highlighted with the commander's dispatch note!

---

### Step 5: Demonstrate AI Risk Analytics
1. Scroll to the lower charts on the web dashboard:
   * **Susceptibility Breakdown (Doughnut Chart)**: Shows the proportion of incidents in Very High vs High vs Moderate zones.
   * **Priority Triage (Bar Chart)**: Shows incident counts across Critical, High, Medium, Low tiers.
