package com.floodresponse.citizen.network;

import android.util.Log;
import com.floodresponse.citizen.data.model.FloodReport;
import com.floodresponse.citizen.data.model.IncidentLocation;
import com.floodresponse.citizen.data.model.IncidentStatus;
import com.floodresponse.citizen.data.model.PriorityLevel;
import com.floodresponse.citizen.data.repository.LocalDataManager;
import com.floodresponse.citizen.network.dto.ApiResponseDto;
import com.floodresponse.citizen.network.dto.CreateReportRequestDto;
import com.floodresponse.citizen.network.dto.FloodReportResponseDto;
import com.google.gson.Gson;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ReportRepository {

    private static final String TAG = "FloodGuardNet";

    public interface ReportSubmitCallback {
        void onSuccess(FloodReport report);
        void onError(String errorMessage);
    }

    public interface ReportsListCallback {
        void onSuccess(List<FloodReport> reports);
        void onError(String errorMessage);
    }

    public interface ReportDetailsCallback {
        void onSuccess(FloodReport report);
        void onError(String errorMessage);
    }

    private static ReportRepository instance;
    private final Gson gson = new Gson();

    private ReportRepository() {}

    public static synchronized ReportRepository getInstance() {
        if (instance == null) {
            instance = new ReportRepository();
        }
        return instance;
    }

    public void submitReport(IncidentLocation location,
                             String waterLevel,
                             int affectedPeople,
                             String description,
                             String localImagePath,
                             String localImageFileName,
                             ReportSubmitCallback callback) {

        // If a local image file exists, use multipart upload
        if (localImagePath != null && !localImagePath.isEmpty()) {
            File imageFile = new File(localImagePath);
            if (imageFile.exists()) {
                submitMultipartReport(location, waterLevel, affectedPeople, description, imageFile, localImagePath, localImageFileName, callback);
                return;
            }
        }

        // Otherwise submit standard JSON
        submitJsonReport(location, waterLevel, affectedPeople, description, localImagePath, localImageFileName, callback);
    }

    private void submitMultipartReport(IncidentLocation location,
                                       String waterLevel,
                                       int affectedPeople,
                                       String description,
                                       File imageFile,
                                       String localImagePath,
                                       String localImageFileName,
                                       ReportSubmitCallback callback) {

        com.floodresponse.citizen.data.model.User currentUser = getCurrentUser();
        String cName = currentUser != null ? currentUser.getName() : "Surya";
        String cEmail = currentUser != null ? currentUser.getEmail() : "surya@gmail.com";
        String cPhone = currentUser != null ? currentUser.getPhone() : "+91-9876543210";

        CreateReportRequestDto requestDto = new CreateReportRequestDto(
                location.getLatitude(),
                location.getLongitude(),
                waterLevel,
                affectedPeople,
                description,
                null,
                cName,
                cEmail,
                cPhone
        );

        String jsonString = gson.toJson(requestDto);
        RequestBody reportBody = RequestBody.create(MediaType.parse("application/json"), jsonString);

        RequestBody fileBody = RequestBody.create(MediaType.parse("image/*"), imageFile);
        MultipartBody.Part imagePart = MultipartBody.Part.createFormData("image", imageFile.getName(), fileBody);

        Log.d(TAG, "Submitting multipart report to backend by " + cName + " (" + cEmail + "): " + jsonString);

        ApiClient.getReportApi().createReportMultipart(reportBody, imagePart).enqueue(new Callback<ApiResponseDto<FloodReportResponseDto>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<FloodReportResponseDto>> call, Response<ApiResponseDto<FloodReportResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    FloodReport report = mapDtoToReport(response.body().getData(), location, localImagePath, localImageFileName);
                    Log.i(TAG, "Backend multipart report saved successfully! ID: " + report.getId());
                    LocalDataManager.getInstance().saveBackendReport(report);
                    syncReportToFirebase(report);
                    callback.onSuccess(report);
                } else {
                    Log.w(TAG, "Backend multipart report failed with code: " + response.code() + ", falling back to local...");
                    FloodReport localReport = LocalDataManager.getInstance().submitReport(
                            location, waterLevel, affectedPeople, description, localImagePath, localImageFileName
                    );
                    syncReportToFirebase(localReport);
                    callback.onSuccess(localReport);
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<FloodReportResponseDto>> call, Throwable t) {
                Log.e(TAG, "Backend multipart network failure: " + t.getMessage(), t);
                FloodReport localReport = LocalDataManager.getInstance().submitReport(
                        location, waterLevel, affectedPeople, description, localImagePath, localImageFileName
                );
                syncReportToFirebase(localReport);
                callback.onSuccess(localReport);
            }
        });
    }

    private void submitJsonReport(IncidentLocation location,
                                 String waterLevel,
                                 int affectedPeople,
                                 String description,
                                 String localImagePath,
                                 String localImageFileName,
                                 ReportSubmitCallback callback) {

        com.floodresponse.citizen.data.model.User currentUser = getCurrentUser();
        String cName = currentUser != null ? currentUser.getName() : "Surya";
        String cEmail = currentUser != null ? currentUser.getEmail() : "surya@gmail.com";
        String cPhone = currentUser != null ? currentUser.getPhone() : "+91-9876543210";

        CreateReportRequestDto requestDto = new CreateReportRequestDto(
                location.getLatitude(),
                location.getLongitude(),
                waterLevel,
                affectedPeople,
                description,
                null,
                cName,
                cEmail,
                cPhone
        );

        Log.d(TAG, "Submitting JSON report to backend by " + cName + " (" + cEmail + "): " + gson.toJson(requestDto));

        ApiClient.getReportApi().createReportJson(requestDto).enqueue(new Callback<ApiResponseDto<FloodReportResponseDto>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<FloodReportResponseDto>> call, Response<ApiResponseDto<FloodReportResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    FloodReport report = mapDtoToReport(response.body().getData(), location, localImagePath, localImageFileName);
                    Log.i(TAG, "Backend JSON report saved successfully! ID: " + report.getId());
                    LocalDataManager.getInstance().saveBackendReport(report);
                    syncReportToFirebase(report);
                    callback.onSuccess(report);
                } else {
                    Log.w(TAG, "Backend JSON report failed with code: " + response.code() + ", falling back to local...");
                    FloodReport localReport = LocalDataManager.getInstance().submitReport(
                            location, waterLevel, affectedPeople, description, localImagePath, localImageFileName
                    );
                    syncReportToFirebase(localReport);
                    callback.onSuccess(localReport);
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<FloodReportResponseDto>> call, Throwable t) {
                Log.e(TAG, "Backend JSON network failure: " + t.getMessage(), t);
                FloodReport localReport = LocalDataManager.getInstance().submitReport(
                        location, waterLevel, affectedPeople, description, localImagePath, localImageFileName
                );
                syncReportToFirebase(localReport);
                callback.onSuccess(localReport);
            }
        });
    }

    public void getMyReports(ReportsListCallback callback) {
        com.floodresponse.citizen.data.model.User currentUser = getCurrentUser();
        String userEmail = currentUser != null ? currentUser.getEmail() : null;

        ApiClient.getReportApi().getMyReports(userEmail).enqueue(new Callback<ApiResponseDto<List<FloodReportResponseDto>>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<List<FloodReportResponseDto>>> call, Response<ApiResponseDto<List<FloodReportResponseDto>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<FloodReport> list = new ArrayList<>();
                    for (FloodReportResponseDto dto : response.body().getData()) {
                        IncidentLocation loc = new IncidentLocation(dto.getLatitude(), dto.getLongitude(), null, "GPS coordinates");
                        list.add(mapDtoToReport(dto, loc, null, null));
                    }
                    Log.i(TAG, "Fetched " + list.size() + " live reports from backend API.");
                    LocalDataManager.getInstance().cacheAllBackendReports(list);
                    callback.onSuccess(list);
                } else {
                    Log.w(TAG, "Backend getMyReports returned HTTP " + response.code() + ", using local cache...");
                    callback.onSuccess(LocalDataManager.getInstance().getMyReports());
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<List<FloodReportResponseDto>>> call, Throwable t) {
                Log.e(TAG, "Backend getMyReports network error: " + t.getMessage(), t);
                callback.onSuccess(LocalDataManager.getInstance().getMyReports());
            }
        });
    }

    public void getReportById(Long id, ReportDetailsCallback callback) {
        ApiClient.getReportApi().getReportById(id).enqueue(new Callback<ApiResponseDto<FloodReportResponseDto>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<FloodReportResponseDto>> call, Response<ApiResponseDto<FloodReportResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    FloodReportResponseDto dto = response.body().getData();
                    IncidentLocation loc = new IncidentLocation(dto.getLatitude(), dto.getLongitude(), null, "GPS coordinates");
                    callback.onSuccess(mapDtoToReport(dto, loc, null, null));
                } else {
                    callback.onSuccess(LocalDataManager.getInstance().getReportById(id));
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<FloodReportResponseDto>> call, Throwable t) {
                callback.onSuccess(LocalDataManager.getInstance().getReportById(id));
            }
        });
    }

    private FloodReport mapDtoToReport(FloodReportResponseDto dto, IncidentLocation location, String localImagePath, String localImageFileName) {
        IncidentStatus status = IncidentStatus.PENDING;
        try {
            if (dto.getStatus() != null) {
                status = IncidentStatus.valueOf(dto.getStatus());
            }
        } catch (Exception ignored) {}

        String imagePath = localImagePath;
        if (imagePath == null && dto.getImageUrl() != null && !dto.getImageUrl().isEmpty()) {
            imagePath = dto.getImageUrl();
        }

        FloodReport report = new FloodReport(
                dto.getId(),
                dto.getCitizenId(),
                dto.getCitizenEmail(),
                dto.getCitizenName(),
                location,
                dto.getWaterLevel(),
                dto.getAffectedPeople() != null ? dto.getAffectedPeople() : 1,
                dto.getDescription(),
                imagePath,
                localImageFileName,
                status,
                dto.getCreatedAt() != null ? dto.getCreatedAt() : "Today"
        );

        if (dto.getPriorityLevel() != null) {
            try {
                report.setInitialPriorityLevel(PriorityLevel.valueOf(dto.getPriorityLevel()));
            } catch (Exception ignored) {}
        }
        if (dto.getPriorityScore() != null) {
            report.setInitialPriorityScore(dto.getPriorityScore());
        }
        if (dto.getPriorityExplanation() != null) {
            report.setInitialAssessmentExplanation(dto.getPriorityExplanation());
        }
        if (dto.getSusceptibilityLevel() != null) {
            report.setSusceptibilityLevel(dto.getSusceptibilityLevel());
        }
        if (dto.getPredictionConfidence() != null) {
            report.setPredictionConfidence(dto.getPredictionConfidence());
        }

        if (dto.getAssignedTeamName() != null) {
            report.setAssignedTeamName(dto.getAssignedTeamName());
        }
        if (dto.getAssignedTeamMembers() != null) {
            report.setAssignedTeamMembers(dto.getAssignedTeamMembers());
        }
        if (dto.getAssignedResourcesSummary() != null) {
            report.setAssignedResourcesSummary(dto.getAssignedResourcesSummary());
        }

        return report;
    }

    public void syncReportToFirebase(FloodReport report) {
        if (report == null) return;
        try {
            com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
            java.util.Map<String, Object> doc = new java.util.HashMap<>();
            doc.put("id", report.getId() != null ? report.getId() : System.currentTimeMillis());
            doc.put("citizenId", report.getCitizenId());
            doc.put("userName", report.getCitizenName() != null ? report.getCitizenName() : "Citizen");
            doc.put("userEmail", report.getCitizenEmail() != null ? report.getCitizenEmail() : "");
            
            com.floodresponse.citizen.data.model.User currentUser = getCurrentUser();
            doc.put("userPhone", currentUser != null ? currentUser.getPhone() : "+91-9876543210");

            if (report.getLocation() != null) {
                doc.put("latitude", report.getLocation().getLatitude());
                doc.put("longitude", report.getLocation().getLongitude());
                doc.put("address", report.getLocation().getFormattedDisplay());
            }
            doc.put("waterLevel", report.getWaterLevel());
            doc.put("affectedPeople", report.getAffectedPeople());
            doc.put("description", report.getDescription());

            // Seamless Cloud Photo Storage inside Firestore Document (100% Free, zero billing/storage bucket required)
            String photoData = null;
            if (report.getLocalImagePath() != null && !report.getLocalImagePath().isEmpty()) {
                photoData = com.floodresponse.citizen.util.PhotoHelper.encodeImageToBase64(report.getLocalImagePath());
            } else if (report.getImageUrl() != null && !report.getImageUrl().isEmpty()) {
                photoData = report.getImageUrl();
            }
            if (photoData != null) {
                doc.put("photoUrl", photoData);
            }

            doc.put("timestamp", System.currentTimeMillis());
            doc.put("status", report.getStatus() != null ? report.getStatus().name() : "SUBMITTED");

            if (report.getInitialPriorityScore() > 0) {
                doc.put("priorityScore", report.getInitialPriorityScore());
            } else {
                doc.put("priorityScore", 2.0);
            }
            if (report.getInitialPriorityLevel() != null) {
                doc.put("priorityLevel", report.getInitialPriorityLevel().name());
            } else {
                doc.put("priorityLevel", "MODERATE");
            }
            if (report.getSusceptibilityLevel() != null) {
                doc.put("susceptibilityLevel", report.getSusceptibilityLevel());
            } else {
                doc.put("susceptibilityLevel", "HIGH");
            }

            doc.put("reportSource", (report.getDescription() != null && report.getDescription().contains("[OFFLINE SMS]")) ? "OFFLINE_SMS" : "MOBILE_APP");
            doc.put("isOfflineSms", (report.getDescription() != null && report.getDescription().contains("[OFFLINE SMS]")));

            String docId = String.valueOf(report.getId());
            db.collection("incidents").document(docId).set(doc)
                    .addOnSuccessListener(aVoid -> Log.i(TAG, "🔥 Firebase Firestore sync success for Incident #" + docId))
                    .addOnFailureListener(e -> Log.w(TAG, "Firebase sync warning: " + e.getMessage()));
        } catch (Throwable e) {
            Log.w(TAG, "Firebase Firestore unavailable or not yet configured: " + e.getMessage());
        }
    }

    public void sendSmsFallbackToBackend(String rawSms, String senderPhone, FloodReport report) {
        syncReportToFirebase(report);

        com.floodresponse.citizen.network.dto.SmsFallbackRequestDto requestDto =
                new com.floodresponse.citizen.network.dto.SmsFallbackRequestDto(rawSms, senderPhone);

        ApiClient.getReportApi().sendSmsFallback(requestDto).enqueue(new Callback<ApiResponseDto<FloodReportResponseDto>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<FloodReportResponseDto>> call, Response<ApiResponseDto<FloodReportResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    Log.i(TAG, "Backend ingested emergency SMS successfully! ID #" + response.body().getData().getId());
                } else {
                    Log.w(TAG, "Backend SMS fallback response code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<FloodReportResponseDto>> call, Throwable t) {
                Log.w(TAG, "Backend SMS fallback call deferred/queued (offline network): " + t.getMessage());
            }
        });
    }

    private com.floodresponse.citizen.data.model.User getCurrentUser() {
        com.floodresponse.citizen.data.model.User u = SessionManager.getInstance().getUser();
        if (u == null) {
            u = LocalDataManager.getInstance().getCurrentUser();
        }
        return u;
    }
}
