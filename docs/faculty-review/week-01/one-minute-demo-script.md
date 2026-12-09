# Week 1: 1-Minute Faculty Demonstration Script

**Objective**: Deliver a sharp, compelling, 60-second walkthrough showing the working prototype and architectural foundation to the faculty panel.

---

## ⏱️ Timeline & Script

### 0:00 - 0:10 | System Overview & Architecture
> *"Good morning, Professors. For our AI-Driven Flood Disaster Response and Decision Support System, we have completed the Week 1 milestone. We have built a native Android citizen application prototype in Java and XML, a Spring Boot REST backend with 10 JPA entities and Flyway migrations, and a FastAPI machine learning microservice skeleton."*

### 0:10 - 0:25 | Citizen Authentication & Home Dashboard
- **Action**: Launch Android App on the Emulator.
- **Action**: On the Login screen, point to the `Demo Mode` badge and tap **"Quick Demo Login"**.
- **Display**: The Home Dashboard loads.
> *"The app launches in Demo Mode. With one tap, we authenticate as John Citizen. On the Home Dashboard, citizens receive live flood warning advisories, emergency helpline access, and can view their active incident submissions."*

### 0:25 - 0:45 | Reporting a Flood Incident
- **Action**: Tap the big blue card: **"Report Flood Incident"**.
- **Action**: Tap **"Select Mock Location"** -> Choose `Sector 4 - Central Basin`.
- **Action**: Select water depth `Chest Level (1.5m)`.
- **Action**: Tap `+` on Affected People to set `15 People Trapped`.
- **Action**: Tap **"Take Photo / Select Image"** -> Select sample flood evidence.
- **Action**: Tap the red button: **"Submit Distress Report"**.
> *"When reporting a disaster, the citizen captures verified GPS coordinates, water level severity, estimated trapped casualties, situational details, and photo evidence. Upon submission, the incident is recorded and evaluated."*

### 0:45 - 1:00 | AI Assessment & Live Rescue Tracking
- **Display**: The Report Details screen loads immediately.
- **Action**: Scroll through AI Susceptibility, Calculated Priority, Recommended Assets, and Tracking Timeline.
> *"Here in Report Details, the system presents the AI Susceptibility rating, the calculated priority score with a plain-English explanation, the recommended rescue assets such as swiftwater teams and boats, and a live 4-stage tracking timeline so the citizen knows help is on the way."*

---

## 💡 Quick Faculty Q&A Responses

- **Q: How does the backend store this data?**  
  *A: "Our Spring Boot backend defines 10 JPA entities covering Users, Reports, Environmental attributes, Predictions, Priorities, Resources, and Status History with Flyway database migrations and OpenAPI documentation."*

- **Q: Is the ML model trained yet?**  
  *A: "As per the 6-week roadmap, Week 1 delivers the FastAPI health skeleton. In Week 3, we ingest the environmental dataset, train the Scikit-learn Random Forest model, and connect nearest-neighbor KDTree spatial lookups."*
