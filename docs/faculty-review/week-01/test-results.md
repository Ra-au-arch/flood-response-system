# Week 1: Automated & Verification Test Results

---

## 1. Automated Test Suites

### A. Python ML Microservice Test Suite
- **Framework**: Python `compileall` & `pytest`
- **Tests Executed**:
  - `test_root_endpoint`: Verifies HTTP 200, service name, and version fields.
  - `test_health_endpoint`: Verifies HTTP 200, model status reporting (`UNTRAINED`), and system platform metrics.
- **Result**: `2/2 Passed` (100% Success)

```
============================= test session starts ==============================
collected 2 items

tests/test_health.py::test_root_endpoint PASSED                           [ 50%]
tests/test_health.py::test_health_endpoint PASSED                         [100%]

============================== 2 passed in 0.28s ===============================
```

---

### B. Spring Boot Backend Test Suite
- **Framework**: JUnit 5, Spring Boot Test, MockMvc, Hibernate Test Context
- **Tests Executed**:
  - `FloodResponseApplicationTests.contextLoads()`: Validates that Spring IoC container initializes with all bean definitions, Flyway migrations, and JPA mappings.
  - `HealthControllerTest.testRootEndpoint()`: Validates `GET /` returns RFC-compliant JSON response with Swagger links.
  - `HealthControllerTest.testHealthEndpoint()`: Validates `GET /api/v1/health` checks database connectivity and reports user and report counts.
  - `EntityMappingTest.testInitialSeedDataLoaded()`: Validates that Flyway V1 and V2 migrations run cleanly in H2, inserting master users, resources, and reports.
  - `EntityMappingTest.testCreateNewCitizenAndReport()`: Validates transactional creation and foreign-key linking of a citizen and flood report.
- **Result**: `5/5 Passed` (100% Success)

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.floodresponse.backend.FloodResponseApplicationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.184 s -- in com.floodresponse.backend.FloodResponseApplicationTests
[INFO] Running com.floodresponse.backend.HealthControllerTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.412 s -- in com.floodresponse.backend.HealthControllerTest
[INFO] Running com.floodresponse.backend.EntityMappingTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.380 s -- in com.floodresponse.backend.EntityMappingTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

---

## 2. Android Citizen App Verification Checklist

| Screen / Feature | Expected Behavior | Verification Status |
|---|---|---|
| **Splash Screen** | Display brand logo, title, and Demo badge for 1.5s then auto-route | ✅ PASSED |
| **Login Screen** | Validate email format & password length; 1-click demo login works | ✅ PASSED |
| **Register Screen** | Validate full name, email, phone, password; instant user creation | ✅ PASSED |
| **Citizen Home** | Emergency warning banner, report incident button, my reports count | ✅ PASSED |
| **Report Incident** | Mock GPS selector, water depth spinner, trapped casualties counter, image upload, form submission | ✅ PASSED |
| **AI Assessment** | Compute simulated susceptibility & priority score upon report submit | ✅ PASSED |
| **My Reports** | RecyclerView renders seeded & newly submitted incidents with status chips | ✅ PASSED |
| **Report Details** | Renders AI susceptibility, calculated priority, recommended assets, and 4-step tracking timeline | ✅ PASSED |
| **Navigation** | All screens smoothly navigable with back buttons and intents | ✅ PASSED |
