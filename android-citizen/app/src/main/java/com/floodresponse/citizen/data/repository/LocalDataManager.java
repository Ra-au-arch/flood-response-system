package com.floodresponse.citizen.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import com.floodresponse.citizen.data.model.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.*;

public class LocalDataManager {

    private static final String PREF_NAME = "floodguard_local_storage";
    private static final String KEY_USERS = "saved_users";
    private static final String KEY_ACTIVE_USER = "active_user";
    private static final String KEY_PASSWORDS = "saved_passwords";
    private static final String KEY_USER_REPORTS = "user_created_reports";

    private static LocalDataManager instance;
    private final SharedPreferences prefs;
    private final Gson gson;

    private User currentUser;
    private final Map<String, User> registeredUsers = new HashMap<>();
    private final Map<String, String> userPasswords = new HashMap<>();
    private final List<FloodReport> userReports = new ArrayList<>();
    private final List<FloodReport> sampleReports = new ArrayList<>();

    private LocalDataManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
        loadStoredData();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new LocalDataManager(context);
        }
    }

    public static synchronized LocalDataManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("LocalDataManager must be initialized with Context in Application/Activity");
        }
        return instance;
    }

    private void loadStoredData() {
        // 1. Seed the default sample account
        User sampleAccount = new User(1L, "John Citizen", "john@example.com", "+1-555-0143", "CITIZEN");
        registeredUsers.put("john@example.com", sampleAccount);
        userPasswords.put("john@example.com", "password123");

        // 2. Load custom registered users from SharedPreferences
        String usersJson = prefs.getString(KEY_USERS, null);
        if (usersJson != null) {
            Type type = new TypeToken<Map<String, User>>() {}.getType();
            Map<String, User> stored = gson.fromJson(usersJson, type);
            if (stored != null) {
                registeredUsers.putAll(stored);
            }
        }

        String passJson = prefs.getString(KEY_PASSWORDS, null);
        if (passJson != null) {
            Type type = new TypeToken<Map<String, String>>() {}.getType();
            Map<String, String> storedPass = gson.fromJson(passJson, type);
            if (storedPass != null) {
                userPasswords.putAll(storedPass);
            }
        }

        // 3. Load active user session
        String activeUserJson = prefs.getString(KEY_ACTIVE_USER, null);
        if (activeUserJson != null) {
            this.currentUser = gson.fromJson(activeUserJson, User.class);
        } else {
            this.currentUser = sampleAccount;
        }

        // 4. Seed baseline reference reports for sample account
        seedSampleReports();

        // 5. Load user-created reports from SharedPreferences
        String reportsJson = prefs.getString(KEY_USER_REPORTS, null);
        if (reportsJson != null) {
            Type type = new TypeToken<List<FloodReport>>() {}.getType();
            List<FloodReport> storedReports = gson.fromJson(reportsJson, type);
            if (storedReports != null) {
                userReports.addAll(storedReports);
            }
        }
    }

    private void seedSampleReports() {
        sampleReports.clear();

        // Sample Report 1 (Sample Account): In Progress
        IncidentLocation loc1 = new IncidentLocation(12.9716, 79.1595, 3.8f, "Current device location");
        FloodReport r1 = new FloodReport(
                101L, 1L, "john@example.com", "John Citizen",
                loc1,
                "Chest Level (1.5m) - Severe Flood Surge", 35,
                "Water surge entering residential compound. Elderly citizens stranded on ground floor apartments.",
                null, null,
                IncidentStatus.IN_PROGRESS,
                "Today, 08:30 AM"
        );
        r1.setInitialPriorityLevel(PriorityLevel.CRITICAL);
        r1.setInitialPriorityScore(4.25);
        r1.setInitialAssessmentExplanation("Critical priority: Severe water depth (Chest Level) combined with 35 affected individuals requiring urgent swiftwater extraction.");
        List<Resource> res1 = new ArrayList<>();
        res1.add(new Resource("Swiftwater Rescue Strike Team", 1, "ic_shield_24"));
        res1.add(new Resource("Inflatable Motorized Rafts", 2, "ic_report_24"));
        res1.add(new Resource("Advanced Life Support Ambulance", 1, "ic_report_24"));
        res1.add(new Resource("Emergency Food & Clean Water Kits", 35, "ic_check_circle_24"));
        r1.setInitialRecommendedResources(res1);
        sampleReports.add(r1);

        // Sample Report 2: Assigned
        IncidentLocation loc2 = new IncidentLocation(12.9698, 79.1559, 5.2f, "Selected on map");
        FloodReport r2 = new FloodReport(
                102L, 1L, "john@example.com", "John Citizen",
                loc2,
                "Submerged / Rooftop (2.0m+) - Critical Submergence", 80,
                "Commercial market intersection completely inundated. Civilians taking refuge on building rooftop.",
                null, null,
                IncidentStatus.ASSIGNED,
                "Today, 06:15 AM"
        );
        r2.setInitialPriorityLevel(PriorityLevel.CRITICAL);
        r2.setInitialPriorityScore(4.90);
        r2.setInitialAssessmentExplanation("Critical priority: Rooftop submergence depth with 80 stranded casualties requiring amphibious evacuation teams.");
        List<Resource> res2 = new ArrayList<>();
        res2.add(new Resource("Amphibious Task Force", 2, "ic_shield_24"));
        res2.add(new Resource("Heavy Duty Rescue Boats", 4, "ic_report_24"));
        r2.setInitialRecommendedResources(res2);
        sampleReports.add(r2);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean login(String email, String password) {
        String normalized = email.trim().toLowerCase();
        if (registeredUsers.containsKey(normalized)) {
            String storedPass = userPasswords.get(normalized);
            // Verify password
            if (storedPass != null && !storedPass.equals(password)) {
                return false;
            }
            this.currentUser = registeredUsers.get(normalized);
            saveActiveUser();
            return true;
        }
        return false;
    }

    public boolean loginSampleAccount() {
        this.currentUser = registeredUsers.get("john@example.com");
        saveActiveUser();
        return true;
    }

    public boolean isUserRegistered(String email) {
        if (email == null) return false;
        return registeredUsers.containsKey(email.trim().toLowerCase());
    }

    public User getUserByEmail(String email) {
        if (email == null) return null;
        return registeredUsers.get(email.trim().toLowerCase());
    }

    public void saveUserFromBackend(User user, String password) {
        if (user == null || user.getEmail() == null) return;
        String normalized = user.getEmail().trim().toLowerCase();
        registeredUsers.put(normalized, user);
        if (password != null && !password.trim().isEmpty()) {
            userPasswords.put(normalized, password);
        }
        this.currentUser = user;
        saveUsers();
        savePasswords();
        saveActiveUser();
    }

    public boolean register(String name, String email, String phone, String password) {
        String normalized = email.trim().toLowerCase();
        if (registeredUsers.containsKey(normalized)) {
            User existing = registeredUsers.get(normalized);
            if (existing != null) {
                if (name != null && !name.trim().isEmpty()) existing.setName(name.trim());
                if (phone != null && !phone.trim().isEmpty()) existing.setPhone(phone.trim());
                this.currentUser = existing;
                if (password != null && !password.trim().isEmpty()) {
                    userPasswords.put(normalized, password);
                }
                saveUsers();
                savePasswords();
                saveActiveUser();
                return true;
            }
        }
        long newId = registeredUsers.size() + 100L;
        User newUser = new User(newId, name.trim(), normalized, phone.trim(), "CITIZEN");
        registeredUsers.put(normalized, newUser);
        userPasswords.put(normalized, password);
        this.currentUser = newUser;

        // Persist users and passwords
        saveUsers();
        savePasswords();
        saveActiveUser();
        return true;
    }

    public void changePassword(String email, String newPassword) {
        if (email != null && newPassword != null) {
            String norm = email.trim().toLowerCase();
            userPasswords.put(norm, newPassword);
            savePasswords();
        }
    }

    public void logout() {
        prefs.edit().remove(KEY_ACTIVE_USER).apply();
        this.currentUser = registeredUsers.get("john@example.com");
    }

    public void updateCurrentUser(String name, String phone) {
        if (currentUser != null) {
            if (name != null && !name.trim().isEmpty()) {
                currentUser.setName(name.trim());
            }
            if (phone != null) {
                currentUser.setPhone(phone.trim());
            }
            registeredUsers.put(currentUser.getEmail().trim().toLowerCase(), currentUser);
            saveUsers();
            saveActiveUser();
        }
    }

    public void deleteAccount(String email) {
        if (email != null) {
            String norm = email.trim().toLowerCase();
            registeredUsers.remove(norm);
            userPasswords.remove(norm);
            saveUsers();
            savePasswords();
            // remove user's reports from local storage
            userReports.removeIf(r -> r.getCitizenEmail() != null && r.getCitizenEmail().equalsIgnoreCase(norm));
            saveUserReports();
            logout();
        }
    }

    private void saveUsers() {
        String json = gson.toJson(registeredUsers);
        prefs.edit().putString(KEY_USERS, json).apply();
    }

    private void savePasswords() {
        String json = gson.toJson(userPasswords);
        prefs.edit().putString(KEY_PASSWORDS, json).apply();
    }

    private void saveActiveUser() {
        if (currentUser != null) {
            String json = gson.toJson(currentUser);
            prefs.edit().putString(KEY_ACTIVE_USER, json).apply();
        }
    }

    private void saveUserReports() {
        String json = gson.toJson(userReports);
        prefs.edit().putString(KEY_USER_REPORTS, json).apply();
    }

    public List<FloodReport> getMyReports() {
        List<FloodReport> list = new ArrayList<>();
        if (currentUser == null) return list;

        String currentEmail = currentUser.getEmail().trim().toLowerCase();

        // 1. Add user-created reports matching active user
        for (FloodReport r : userReports) {
            if (r.getCitizenEmail() != null && r.getCitizenEmail().equalsIgnoreCase(currentEmail)) {
                list.add(r);
            }
        }

        // 2. If logged in as the sample account (john@example.com), also include baseline sample reports
        if ("john@example.com".equalsIgnoreCase(currentEmail)) {
            for (FloodReport sr : sampleReports) {
                // Avoid duplicating if already present
                boolean exists = false;
                for (FloodReport existing : list) {
                    if (existing.getId().equals(sr.getId())) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    list.add(sr);
                }
            }
        }

        return list;
    }

    public FloodReport getReportById(Long id) {
        for (FloodReport r : userReports) {
            if (r.getId().equals(id)) return r;
        }
        for (FloodReport r : sampleReports) {
            if (r.getId().equals(id)) return r;
        }
        return null;
    }

    public synchronized void saveBackendReport(FloodReport report) {
        if (report == null || report.getId() == null) return;
        userReports.removeIf(r -> r.getId().equals(report.getId()));
        userReports.add(0, report);
        saveUserReports();
    }

    public synchronized void cacheAllBackendReports(List<FloodReport> reports) {
        if (reports == null) return;
        String currentEmail = currentUser != null ? currentUser.getEmail().trim().toLowerCase() : null;
        for (FloodReport r : reports) {
            if (currentEmail != null && r.getCitizenEmail() != null && !r.getCitizenEmail().equalsIgnoreCase(currentEmail)) {
                continue;
            }
            userReports.removeIf(existing -> existing.getId().equals(r.getId()));
            userReports.add(r);
        }
        saveUserReports();
    }

    public FloodReport submitReport(IncidentLocation location, String waterLevel, int affectedPeople,
                                     String description, String localImagePath, String localImageFileName) {
        long newId = System.currentTimeMillis() % 100000L + 200L;
        String citizenName = currentUser != null ? currentUser.getName() : "Citizen Reporter";
        Long citizenId = currentUser != null ? currentUser.getId() : 1L;
        String citizenEmail = currentUser != null ? currentUser.getEmail() : "john@example.com";

        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a, MMM dd", Locale.getDefault());
        String formattedDate = "Today, " + sdf.format(new Date());

        FloodReport report = new FloodReport(
                newId, citizenId, citizenEmail, citizenName,
                location, waterLevel, affectedPeople, description,
                localImagePath, localImageFileName,
                IncidentStatus.PENDING, formattedDate
        );

        // Compute honest initial local assessment
        evaluateInitialAssessment(report, waterLevel, affectedPeople);

        // Add to front of user list & persist
        userReports.add(0, report);
        saveUserReports();

        return report;
    }

    private void evaluateInitialAssessment(FloodReport report, String waterLevel, int people) {
        double score = 1.0;

        if (waterLevel.contains("Submerged")) score += 2.5;
        else if (waterLevel.contains("Chest")) score += 2.0;
        else if (waterLevel.contains("Waist")) score += 1.4;
        else if (waterLevel.contains("Knee")) score += 0.8;
        else score += 0.3;

        if (people >= 50) score += 1.5;
        else if (people >= 20) score += 1.0;
        else if (people >= 5) score += 0.5;

        if (score > 5.0) score = 5.0;
        score = Math.round(score * 100.0) / 100.0;
        report.setInitialPriorityScore(score);

        PriorityLevel level;
        String explanation;
        List<Resource> resources = new ArrayList<>();

        if (score >= 4.0) {
            level = PriorityLevel.CRITICAL;
            explanation = String.format(Locale.US, "Critical Priority (Score %.2f/5.0): Hazardous water depth (%s) with %d affected individuals. Immediate rescue team deployment recommended.", score, waterLevel, people);
            resources.add(new Resource("Swiftwater Rescue Team", 1, "ic_shield_24"));
            resources.add(new Resource("Inflatable Motorized Rafts", Math.max(2, people / 10), "ic_report_24"));
            resources.add(new Resource("Emergency Ambulance Support", 1, "ic_report_24"));
            resources.add(new Resource("Food & Clean Water Supply Kits", Math.max(10, people), "ic_check_circle_24"));
        } else if (score >= 3.0) {
            level = PriorityLevel.HIGH;
            explanation = String.format(Locale.US, "High Priority (Score %.2f/5.0): Elevated water level (%s) with %d individuals requiring monitored extraction and shelter.", score, waterLevel, people);
            resources.add(new Resource("Disaster Response Unit", 1, "ic_shield_24"));
            resources.add(new Resource("Patrol Rescue Boats", 1, "ic_report_24"));
            resources.add(new Resource("First-Aid Medical Support", 1, "ic_report_24"));
        } else if (score >= 2.0) {
            level = PriorityLevel.MEDIUM;
            explanation = String.format(Locale.US, "Medium Priority (Score %.2f/5.0): Moderate water accumulation (%s). Municipal drainage and field assessment recommended.", score, waterLevel);
            resources.add(new Resource("Field Assessment & Pumping Team", 1, "ic_shield_24"));
        } else {
            level = PriorityLevel.LOW;
            explanation = String.format(Locale.US, "Low Priority (Score %.2f/5.0): Minor water level runoff. Local monitoring patrol advised.", score);
            resources.add(new Resource("Local Monitoring Patrol", 1, "ic_shield_24"));
        }

        report.setInitialPriorityLevel(level);
        report.setInitialAssessmentExplanation(explanation);
        report.setInitialRecommendedResources(resources);
    }
}
