package com.floodresponse.citizen.ui.report;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.floodresponse.citizen.R;
import com.floodresponse.citizen.data.model.FloodReport;
import com.floodresponse.citizen.data.model.IncidentLocation;
import com.floodresponse.citizen.data.repository.LocalDataManager;
import com.floodresponse.citizen.network.ApiClient;
import com.floodresponse.citizen.network.AuthRepository;
import com.floodresponse.citizen.network.ReportRepository;
import com.floodresponse.citizen.ui.details.ReportDetailsActivity;
import com.floodresponse.citizen.util.LocationHelper;
import com.floodresponse.citizen.util.PhotoHelper;
import com.floodresponse.citizen.util.SmsEmergencyHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;

public class ReportIncidentActivity extends AppCompatActivity {

    // Views
    private ImageButton btnBack;
    private View layoutLocationContainer;
    private ImageView ivLocationIcon;
    private TextView tvLocationStatus;
    private Button btnUseCurrentLocation;
    private Button btnSelectOnMap;
    private TextView tvLocationError;

    private Spinner spinnerWaterLevel;
    private TextView tvWaterError;

    private View layoutReportServerStatus;
    private ImageView ivReportSyncIcon;
    private TextView tvReportServerStatus;
    private TextView btnReportConfigIp;

    private com.google.android.material.chip.ChipGroup chipGroupAffected;
    private com.google.android.material.chip.Chip chipAffectedSelf;
    private com.google.android.material.chip.Chip chipAffectedFamily;
    private com.google.android.material.chip.Chip chipAffectedStreet;
    private com.google.android.material.chip.Chip chipAffectedBuilding;
    private com.google.android.material.chip.Chip chipAffectedBlock;
    private com.google.android.material.chip.Chip chipAffectedMass;
    private TextView tvAffectedCategoryScope;

    private Button btnPeopleMinus;
    private Button btnPeoplePlus;
    private TextView tvAffectedCount;
    private TextView tvAffectedError;

    private TextInputLayout tilDescription;
    private TextInputEditText etDescription;

    private ImageView ivPhotoThumbnail;
    private TextView tvPhotoFilename;
    private Button btnAddPhoto;
    private Button btnRemovePhoto;

    private Button btnSubmit;
    private com.google.android.material.button.MaterialButton btnSmsFallback;

    // Form State
    private IncidentLocation currentLocation = null;
    private int affectedPeople = 1;
    private String localImagePath = null;
    private String localImageFileName = null;
    private File tempCameraFile = null;
    private Uri tempCameraUri = null;

    private final String[] waterLevels = new String[]{
            "-- Select Observed Water Level --",
            "Ankle Level (0.2m) - Minor Runoff",
            "Knee Level (0.5m) - Moderate Waterlogging",
            "Waist Level (1.0m) - Hazardous Inundation",
            "Chest Level (1.5m) - Severe Flood Surge",
            "Submerged / Rooftop (2.0m+) - Critical Submergence"
    };

    // Activity Result Launchers
    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean fineGranted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION));
                boolean coarseGranted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                if (fineGranted || coarseGranted) {
                    acquireCurrentGpsLocation();
                } else {
                    showLocationPermissionDeniedNotice();
                }
            });

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (Boolean.TRUE.equals(isGranted)) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "Camera permission is required to take a live photo.", Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (Boolean.TRUE.equals(success) && tempCameraFile != null && tempCameraFile.exists() && tempCameraFile.length() > 0) {
                    onPhotoAttached(tempCameraFile.getAbsolutePath(), tempCameraFile.getName());
                } else {
                    if (tempCameraFile != null && tempCameraFile.exists()) {
                        tempCameraFile.delete();
                    }
                    tempCameraFile = null;
                }
            });

    private final ActivityResultLauncher<String> pickGalleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    try {
                        File copiedFile = PhotoHelper.copyGalleryImageToAppStorage(this, uri);
                        onPhotoAttached(copiedFile.getAbsolutePath(), copiedFile.getName());
                    } catch (Exception e) {
                        Toast.makeText(this, "Failed to load selected image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> mapPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    IncidentLocation loc = (IncidentLocation) result.getData().getSerializableExtra(MapLocationPickerActivity.EXTRA_RESULT_LOCATION);
                    if (loc != null) {
                        onLocationSelected(loc);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        initViews();
        setupSpinner();
        setupListeners();
        updateAffectedPeopleDisplay();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_report);
        layoutLocationContainer = findViewById(R.id.layout_location_container);
        ivLocationIcon = findViewById(R.id.iv_location_icon);
        tvLocationStatus = findViewById(R.id.tv_location_status);
        btnUseCurrentLocation = findViewById(R.id.btn_use_current_location);
        btnSelectOnMap = findViewById(R.id.btn_select_on_map);
        tvLocationError = findViewById(R.id.tv_location_error);

        spinnerWaterLevel = findViewById(R.id.spinner_water_level);
        tvWaterError = findViewById(R.id.tv_water_error);

        layoutReportServerStatus = findViewById(R.id.layout_report_server_status);
        ivReportSyncIcon = findViewById(R.id.iv_report_sync_icon);
        tvReportServerStatus = findViewById(R.id.tv_report_server_status);
        btnReportConfigIp = findViewById(R.id.btn_report_config_ip);

        chipGroupAffected = findViewById(R.id.chip_group_affected);
        chipAffectedSelf = findViewById(R.id.chip_affected_self);
        chipAffectedFamily = findViewById(R.id.chip_affected_family);
        chipAffectedStreet = findViewById(R.id.chip_affected_street);
        chipAffectedBuilding = findViewById(R.id.chip_affected_building);
        chipAffectedBlock = findViewById(R.id.chip_affected_block);
        chipAffectedMass = findViewById(R.id.chip_affected_mass);
        tvAffectedCategoryScope = findViewById(R.id.tv_affected_category_scope);

        btnPeopleMinus = findViewById(R.id.btn_people_minus);
        btnPeoplePlus = findViewById(R.id.btn_people_plus);
        tvAffectedCount = findViewById(R.id.tv_affected_count);
        tvAffectedError = findViewById(R.id.tv_affected_error);

        tilDescription = findViewById(R.id.til_description);
        etDescription = findViewById(R.id.et_report_description);

        ivPhotoThumbnail = findViewById(R.id.iv_photo_thumbnail);
        tvPhotoFilename = findViewById(R.id.tv_photo_filename);
        btnAddPhoto = findViewById(R.id.btn_add_photo);
        btnRemovePhoto = findViewById(R.id.btn_remove_photo);

        btnSubmit = findViewById(R.id.btn_submit_incident);
        btnSmsFallback = findViewById(R.id.btn_sms_fallback);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.item_spinner_selected,
                waterLevels
        );
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerWaterLevel.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        if (btnReportConfigIp != null) {
            btnReportConfigIp.setOnClickListener(v -> showServerIpConfigDialog());
        }
        if (layoutReportServerStatus != null) {
            layoutReportServerStatus.setOnClickListener(v -> showServerIpConfigDialog());
        }

        if (chipAffectedSelf != null) chipAffectedSelf.setOnClickListener(v -> setAffectedPeopleCount(1));
        if (chipAffectedFamily != null) chipAffectedFamily.setOnClickListener(v -> setAffectedPeopleCount(3));
        if (chipAffectedStreet != null) chipAffectedStreet.setOnClickListener(v -> setAffectedPeopleCount(7));
        if (chipAffectedBuilding != null) chipAffectedBuilding.setOnClickListener(v -> setAffectedPeopleCount(15));
        if (chipAffectedBlock != null) chipAffectedBlock.setOnClickListener(v -> setAffectedPeopleCount(30));
        if (chipAffectedMass != null) chipAffectedMass.setOnClickListener(v -> setAffectedPeopleCount(50));

        btnUseCurrentLocation.setOnClickListener(v -> acquireCurrentGpsLocation());

        btnSelectOnMap.setOnClickListener(v -> {
            Intent intent = new Intent(ReportIncidentActivity.this, MapLocationPickerActivity.class);
            if (currentLocation != null) {
                intent.putExtra(MapLocationPickerActivity.EXTRA_INITIAL_LAT, currentLocation.getLatitude());
                intent.putExtra(MapLocationPickerActivity.EXTRA_INITIAL_LNG, currentLocation.getLongitude());
            }
            mapPickerLauncher.launch(intent);
        });

        btnPeopleMinus.setOnClickListener(v -> {
            if (affectedPeople > 1) {
                affectedPeople--;
                updateAffectedPeopleDisplay();
            }
        });

        btnPeoplePlus.setOnClickListener(v -> {
            affectedPeople++;
            updateAffectedPeopleDisplay();
        });

        btnAddPhoto.setOnClickListener(v -> showPhotoPickerDialog());

        btnRemovePhoto.setOnClickListener(v -> onPhotoRemoved());

        btnSubmit.setOnClickListener(v -> validateAndSubmitReport());
        if (btnSmsFallback != null) {
            btnSmsFallback.setOnClickListener(v -> validateAndPromptSmsFallback());
        }
    }

    private void acquireCurrentGpsLocation() {
        tvLocationError.setVisibility(View.GONE);

        if (!LocationHelper.hasLocationPermissions(this)) {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
            return;
        }

        if (!LocationHelper.isLocationServiceEnabled(this)) {
            showLocationServicesDisabledDialog();
            return;
        }

        tvLocationStatus.setText("Acquiring GPS fix from device sensors...");
        layoutLocationContainer.setBackgroundResource(R.drawable.bg_status_pending);
        ivLocationIcon.setColorFilter(ContextCompat.getColor(this, R.color.status_pending_text));

        LocationHelper.requestCurrentLocation(this, new LocationHelper.LocationCallbackListener() {
            @Override
            public void onLocationReceived(IncidentLocation location) {
                onLocationSelected(location);
                Toast.makeText(ReportIncidentActivity.this, getString(R.string.location_acquired_success), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onLocationServicesDisabled() {
                showLocationServicesDisabledDialog();
            }

            @Override
            public void onPermissionRequired() {
                showLocationPermissionDeniedNotice();
            }

            @Override
            public void onLocationFailed(String errorMessage) {
                tvLocationError.setText(errorMessage);
                tvLocationError.setVisibility(View.VISIBLE);
                tvLocationStatus.setText(R.string.no_location_selected);
            }
        });
    }

    private void onLocationSelected(IncidentLocation location) {
        this.currentLocation = location;
        tvLocationError.setVisibility(View.GONE);

        tvLocationStatus.setText(location.getFormattedDisplay());
        layoutLocationContainer.setBackgroundResource(R.drawable.bg_status_assigned);
        ivLocationIcon.setColorFilter(ContextCompat.getColor(this, R.color.status_assigned_text));
    }

    private void showLocationServicesDisabledDialog() {
        tvLocationError.setText(R.string.location_off_error);
        tvLocationError.setVisibility(View.VISIBLE);

        new AlertDialog.Builder(this)
                .setTitle("Device Location Disabled")
                .setMessage(R.string.location_off_error)
                .setPositiveButton("Open Settings", (dialog, which) -> {
                    startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                })
                .setNegativeButton("Select on Map", (dialog, which) -> {
                    btnSelectOnMap.performClick();
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void showLocationPermissionDeniedNotice() {
        tvLocationError.setText(R.string.location_permission_denied);
        tvLocationError.setVisibility(View.VISIBLE);

        new AlertDialog.Builder(this)
                .setTitle("Location Permission Needed")
                .setMessage(R.string.location_permission_denied)
                .setPositiveButton("Select on Map", (dialog, which) -> {
                    btnSelectOnMap.performClick();
                })
                .setNegativeButton("OK", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkServerConnection();
    }

    private void checkServerConnection() {
        if (tvReportServerStatus == null) return;
        String currentHost = ApiClient.getServerHost();
        tvReportServerStatus.setText("Checking server: " + currentHost);
        AuthRepository.getInstance().checkServerHealth(currentHost, new AuthRepository.PingCallback() {
            @Override
            public void onResult(boolean isOnline, String message) {
                if (isOnline) {
                    tvReportServerStatus.setText("Server Online (" + currentHost + ")");
                    layoutReportServerStatus.setBackgroundResource(R.drawable.bg_status_completed);
                    tvReportServerStatus.setTextColor(ContextCompat.getColor(ReportIncidentActivity.this, R.color.status_completed_text));
                    ivReportSyncIcon.setColorFilter(ContextCompat.getColor(ReportIncidentActivity.this, R.color.status_completed_text));
                } else {
                    tvReportServerStatus.setText("Local Mode (" + currentHost + " offline)");
                    layoutReportServerStatus.setBackgroundResource(R.drawable.bg_status_in_progress);
                    tvReportServerStatus.setTextColor(ContextCompat.getColor(ReportIncidentActivity.this, R.color.status_in_progress_text));
                    ivReportSyncIcon.setColorFilter(ContextCompat.getColor(ReportIncidentActivity.this, R.color.status_in_progress_text));
                }
            }
        });
    }

    private void showServerIpConfigDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Server IP Configuration");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        TextView hint = new TextView(this);
        hint.setText("Enter the Laptop / Server URL running Spring Boot:");
        hint.setTextSize(13);
        layout.addView(hint);

        final EditText etIp = new EditText(this);
        etIp.setText(ApiClient.getServerHost());
        layout.addView(etIp);

        builder.setView(layout);

        builder.setPositiveButton("Save & Connect", (dialog, which) -> {
            String newHost = etIp.getText().toString().trim();
            if (!newHost.isEmpty()) {
                ApiClient.setServerHost(ReportIncidentActivity.this, newHost);
                Toast.makeText(ReportIncidentActivity.this, "Set server host to " + newHost, Toast.LENGTH_SHORT).show();
                checkServerConnection();
            }
        });

        builder.setNeutralButton("Reset Default", (dialog, which) -> {
            ApiClient.setServerHost(ReportIncidentActivity.this, ApiClient.DEFAULT_HOST);
            checkServerConnection();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void setAffectedPeopleCount(int count) {
        this.affectedPeople = count;
        updateAffectedPeopleDisplay();
    }

    private void updateAffectedPeopleDisplay() {
        String countText = (affectedPeople == 1) ? "1 Person Estimated" : (affectedPeople + " People Estimated");
        tvAffectedCount.setText(countText);
        tvAffectedError.setVisibility(View.GONE);

        String scopeText;
        if (affectedPeople <= 1) {
            scopeText = "Scope: Individual / Self (Casualty Weight: 1.0x)";
            if (chipGroupAffected != null && chipAffectedSelf != null) chipGroupAffected.check(R.id.chip_affected_self);
        } else if (affectedPeople <= 4) {
            scopeText = "Scope: Household / Family (Casualty Weight: 1.5x)";
            if (chipGroupAffected != null && chipAffectedFamily != null) chipGroupAffected.check(R.id.chip_affected_family);
        } else if (affectedPeople <= 9) {
            scopeText = "Scope: Street Cluster (Casualty Weight: 2.0x)";
            if (chipGroupAffected != null && chipAffectedStreet != null) chipGroupAffected.check(R.id.chip_affected_street);
        } else if (affectedPeople <= 19) {
            scopeText = "Scope: Building / Complex (Casualty Weight: 3.0x)";
            if (chipGroupAffected != null && chipAffectedBuilding != null) chipGroupAffected.check(R.id.chip_affected_building);
        } else if (affectedPeople < 50) {
            scopeText = "Scope: Subdivision Block (Casualty Weight: 4.0x)";
            if (chipGroupAffected != null && chipAffectedBlock != null) chipGroupAffected.check(R.id.chip_affected_block);
        } else {
            scopeText = "Scope: Mass Evacuation (Casualty Weight: 5.0x)";
            if (chipGroupAffected != null && chipAffectedMass != null) chipGroupAffected.check(R.id.chip_affected_mass);
        }

        if (tvAffectedCategoryScope != null) {
            tvAffectedCategoryScope.setText(scopeText);
        }
    }

    private void showPhotoPickerDialog() {
        String[] options = new String[]{
                getString(R.string.take_photo),
                getString(R.string.choose_gallery)
        };

        new AlertDialog.Builder(this)
                .setTitle("Attach Photographic Evidence")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        checkCameraPermissionAndLaunch();
                    } else {
                        pickGalleryLauncher.launch("image/*");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void checkCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCamera() {
        try {
            tempCameraFile = PhotoHelper.createCameraImageFile(this);
            tempCameraUri = PhotoHelper.getCameraImageUri(this, tempCameraFile);
            takePictureLauncher.launch(tempCameraUri);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to initialize camera capture: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void onPhotoAttached(String filePath, String fileName) {
        this.localImagePath = filePath;
        this.localImageFileName = fileName;

        Bitmap bitmap = PhotoHelper.loadScaledBitmap(filePath, 200, 200);
        if (bitmap != null) {
            ivPhotoThumbnail.setImageBitmap(bitmap);
            ivPhotoThumbnail.setVisibility(View.VISIBLE);
        }

        tvPhotoFilename.setText(fileName);
        btnAddPhoto.setText("Change Photo");
        btnRemovePhoto.setVisibility(View.VISIBLE);
    }

    private void onPhotoRemoved() {
        this.localImagePath = null;
        this.localImageFileName = null;
        ivPhotoThumbnail.setVisibility(View.GONE);
        tvPhotoFilename.setText(R.string.no_photo_attached);
        btnAddPhoto.setText(R.string.btn_add_photo);
        btnRemovePhoto.setVisibility(View.GONE);
    }

    private void validateAndSubmitReport() {
        boolean isValid = true;

        // 1. Validate Location
        if (currentLocation == null) {
            tvLocationError.setText("Please acquire GPS location or select a location on the map.");
            tvLocationError.setVisibility(View.VISIBLE);
            isValid = false;
        } else {
            tvLocationError.setVisibility(View.GONE);
        }

        // 2. Validate Water Level
        int waterPosition = spinnerWaterLevel.getSelectedItemPosition();
        if (waterPosition <= 0) {
            tvWaterError.setVisibility(View.VISIBLE);
            isValid = false;
        } else {
            tvWaterError.setVisibility(View.GONE);
        }

        // 3. Validate Affected People
        if (affectedPeople <= 0) {
            tvAffectedError.setVisibility(View.VISIBLE);
            isValid = false;
        } else {
            tvAffectedError.setVisibility(View.GONE);
        }

        // 4. Validate Description
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        if (description.length() < 10) {
            tilDescription.setError("Please describe the incident in at least 10 characters");
            isValid = false;
        } else {
            tilDescription.setError(null);
        }

        if (!isValid) {
            Toast.makeText(this, "Please complete all required fields correctly.", Toast.LENGTH_SHORT).show();
            return;
        }

        String waterLevel = waterLevels[waterPosition];

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Submitting Report...");

        // Submit via ReportRepository (handles live backend API with seamless local fallback)
        ReportRepository.getInstance().submitReport(
                currentLocation,
                waterLevel,
                affectedPeople,
                description,
                localImagePath,
                localImageFileName,
                new ReportRepository.ReportSubmitCallback() {
                    @Override
                    public void onSuccess(FloodReport report) {
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText(R.string.submit_report_button);
                        Toast.makeText(ReportIncidentActivity.this, "Flood Report #" + report.getId() + " submitted successfully.", Toast.LENGTH_LONG).show();

                        // Navigate to Report Details
                        Intent intent = new Intent(ReportIncidentActivity.this, ReportDetailsActivity.class);
                        intent.putExtra(ReportDetailsActivity.EXTRA_REPORT_ID, report.getId());
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText(R.string.submit_report_button);

                        // Seamless offline fallback: save report locally on device
                        FloodReport localReport = LocalDataManager.getInstance().submitReport(
                                currentLocation,
                                waterLevel,
                                affectedPeople,
                                description,
                                localImagePath,
                                localImageFileName
                        );

                        Toast.makeText(ReportIncidentActivity.this,
                                "Report saved locally on device. Synced with local storage.",
                                Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(ReportIncidentActivity.this, ReportDetailsActivity.class);
                        intent.putExtra(ReportDetailsActivity.EXTRA_REPORT_ID, localReport.getId());
                        startActivity(intent);
                        finish();
                    }
                }
        );
    }

    private void validateAndPromptSmsFallback() {
        if (currentLocation == null) {
            tvLocationError.setText("Please acquire GPS location or select on map before sending SMS.");
            tvLocationError.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Acquire GPS coordinates to include in the emergency SMS.", Toast.LENGTH_SHORT).show();
            return;
        }

        int waterPosition = spinnerWaterLevel.getSelectedItemPosition();
        if (waterPosition <= 0) {
            tvWaterError.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Please select observed water depth.", Toast.LENGTH_SHORT).show();
            return;
        }

        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        if (description.isEmpty()) {
            description = "Stranded casualties need immediate flood extraction assistance.";
        }

        String waterLevel = waterLevels[waterPosition];
        promptOfflineSmsDialog(waterLevel, affectedPeople, description, "Cellular mobile data (4G/5G) is unavailable in this flood sector.");
    }

    private void promptOfflineSmsDialog(String waterLevel, int affectedPeople, String description, String reasonMessage) {
        if (currentLocation == null) {
            Toast.makeText(this, "GPS coordinates required for offline SMS beacon.", Toast.LENGTH_SHORT).show();
            return;
        }

        String coordsStr = String.format(java.util.Locale.US, "%.4f°N, %.4f°E", currentLocation.getLatitude(), currentLocation.getLongitude());

        new AlertDialog.Builder(this)
                .setTitle("Emergency Offline SMS Fallback")
                .setMessage(reasonMessage + "\n\nWould you like to transmit an emergency distress beacon via Offline SMS to the State Disaster Control Room Gateway (8825877036)?\n\n• Coordinates: " + coordsStr +
                        "\n• Water Hazard: " + waterLevel +
                        "\n• Stranded Casualties: " + affectedPeople)
                .setPositiveButton("Transmit via SMS (8825877036)", (dialog, which) -> {
                    com.floodresponse.citizen.data.model.User user = LocalDataManager.getInstance().getCurrentUser();
                    String phone = user != null ? user.getPhone() : "+91-9876543210";

                    String smsPayload = SmsEmergencyHelper.encodeDisasterTelemetry(
                            currentLocation.getLatitude(),
                            currentLocation.getLongitude(),
                            waterLevel,
                            affectedPeople,
                            phone,
                            description
                    );

                    // Automatically copy exact 160B disaster protocol string to phone clipboard
                    try {
                        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Disaster SMS Payload", smsPayload));
                        }
                    } catch (Exception ignored) {}

                    boolean dispatched = SmsEmergencyHelper.dispatchViaSmsApp(
                            ReportIncidentActivity.this,
                            SmsEmergencyHelper.DEFAULT_DISASTER_HELPLINE,
                            smsPayload
                    );

                    if (dispatched) {
                        FloodReport localReport = LocalDataManager.getInstance().submitReport(
                                currentLocation,
                                waterLevel,
                                affectedPeople,
                                "[OFFLINE SMS DISPATCH] " + description,
                                localImagePath,
                                localImageFileName
                        );

                        // Broadcast wirelessly to Firebase & Backend in background if connected
                        ReportRepository.getInstance().sendSmsFallbackToBackend(smsPayload, phone, localReport);

                        Toast.makeText(ReportIncidentActivity.this,
                                "SMS pre-filled! Please tap the SEND button in your Messaging app.",
                                Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(ReportIncidentActivity.this, ReportDetailsActivity.class);
                        intent.putExtra(ReportDetailsActivity.EXTRA_REPORT_ID, localReport.getId());
                        startActivity(intent);
                        finish();
                    }
                })
                .setNeutralButton("Save Locally Only", (dialog, which) -> {
                    FloodReport localReport = LocalDataManager.getInstance().submitReport(
                            currentLocation,
                            waterLevel,
                            affectedPeople,
                            description,
                            localImagePath,
                            localImageFileName
                    );
                    Toast.makeText(ReportIncidentActivity.this, "Distress report saved locally on device.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(ReportIncidentActivity.this, ReportDetailsActivity.class);
                    intent.putExtra(ReportDetailsActivity.EXTRA_REPORT_ID, localReport.getId());
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
