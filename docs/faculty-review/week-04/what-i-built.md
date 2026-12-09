# Week 4 Faculty Review: What I Built

## 🌊 Emergency Command & Control Center: Admin Web Dashboard & Vehicle Allocation Engine

In **Week 4**, we implemented the **Disaster Management Command & Control Center Web Application** for emergency dispatchers, NDRF commanders, and disaster response teams. It connects the citizen mobile distress reports with an interactive GIS spatial map, live fleet management, and dynamic multi-criteria resource dispatching.

---

### 1. Key Accomplishments

#### A. Interactive Real-Time GIS Spatial Flood Map
* **Framework**: Leaflet.js + OpenStreetMap (100% open-source, no paid API keys).
* **Dynamic Priority Marker Pins**:
  * 🔴 **Critical Priority (Score $\ge 4.0$)**: Red marker with pulsing radial waves for immediate visual triage.
  * 🟠 **High Priority (Score $3.0 - 3.99$)**: Orange marker.
  * 🟡 **Medium Priority (Score $2.0 - 2.99$)**: Yellow marker.
  * 🟢 **Low Priority (Score $< 2.0$)**: Green marker.
* **Rich Interactive Popups**: Displays Reporter contact info, Water Depth, Casualties count, AI ML Susceptibility Zone, and Quick Dispatch button.

#### B. Smart Emergency Vehicle & Asset Allocation Engine
* **Vehicles & Assets Supported**:
  * 🚤 Motorized Inflatable Rescue Boats (`BOAT`)
  * 🚑 Advanced Life Support Ambulances (`AMBULANCE`)
  * 🩺 Emergency Medical Evacuation Teams (`MEDICAL_TEAM`)
  * 🥫 Emergency Food & Drinking Water Kits (`FOOD_KIT`)
  * 🦺 Life Jackets & Flotation Equipment (`LIFE_JACKET`)
  * ⛽ High-Capacity Water Extraction Pumps (`WATER_PUMP`)
  * 🚁 Reconnaissance & Surveillance Drones (`DRONE`)
* **Inventory Stock Guards**: Automatically prevents over-allocation with atomic inventory deduction.

#### C. Rescue Unit Roster & Operational Lifecycle Management
* **NDRF Strike Units**: Alpha NDRF Strike Unit, Bravo Swiftwater Rescue, Charlie Medical Evac Unit, Delta Amphibious Task Force, Echo Drone Squad.
* **Lifecycle State Machine**:
  $$\text{PENDING} \longrightarrow \text{ASSIGNED} \longrightarrow \text{IN\_PROGRESS} \longrightarrow \text{RESOLVED}$$
* **Instant Citizen App Sync**: Status transitions and commander dispatch orders immediately update the rescue lifecycle tracker in the Citizen Android App!

#### D. Situational Awareness & AI Risk Visual Analytics
* **Susceptibility Distribution (Doughnut Chart)**: Visual breakdown of incidents across `VERY_HIGH`, `HIGH`, `MODERATE`, and `LOW` flood zones.
* **Priority Triage Breakdown (Bar Chart)**: Live distribution of `CRITICAL`, `HIGH`, `MEDIUM`, and `LOW` incidents.
* **Live KPI Counters**: Active Incidents, Critical Emergency Alerts, Stranded Casualties, Fleet Availability, System Readiness Score.
