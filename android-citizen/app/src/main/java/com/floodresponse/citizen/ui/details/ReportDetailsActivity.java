package com.floodresponse.citizen.ui.details;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.floodresponse.citizen.R;
import com.floodresponse.citizen.data.model.*;
import com.floodresponse.citizen.data.repository.LocalDataManager;
import com.floodresponse.citizen.network.ReportRepository;
import com.floodresponse.citizen.util.PhotoHelper;
import com.google.android.material.card.MaterialCardView;

public class ReportDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_REPORT_ID = "extra_report_id";

    private ImageButton btnBack;
    private ImageButton btnRefresh;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvDetailsId;
    private TextView tvDetailsDate;
    private TextView tvDetailsStatusBadge;

    private TextView tvPriorityScore;
    private TextView tvPriorityExplanation;

    // Dispatched Team & Fleet Views
    private MaterialCardView cardAssignedTeam;
    private TextView tvDetailsTeamName;
    private TextView tvDetailsTeamMembers;
    private TextView tvDetailsTeamResources;
    private TextView tvDetailsTeamStatusPill;

    private TextView tvSusceptibilityBadge;
    private TextView tvSusceptibilityValue;

    private TextView tvCoords;
    private TextView tvWaterLevel;
    private TextView tvPeople;
    private TextView tvDescription;
    private ImageView ivDetailsPhoto;
    private ProgressBar pbPhotoLoading;
    private TextView tvDetailsNoPhoto;

    private ImageView ivTimelineStep1;
    private ImageView ivTimelineStep2;
    private ImageView ivTimelineStep3;
    private ImageView ivTimelineStep4;
    private TextView tvTimelineStep1;
    private TextView tvTimelineStep2;
    private TextView tvTimelineStep3;
    private TextView tvTimelineStep4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_details);

        initViews();
        setupListeners();
        loadReportData();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_details);
        btnRefresh = findViewById(R.id.btn_refresh_details);
        swipeRefresh = findViewById(R.id.swipe_refresh_report_details);
        tvDetailsId = findViewById(R.id.tv_details_id);
        tvDetailsDate = findViewById(R.id.tv_details_date);
        tvDetailsStatusBadge = findViewById(R.id.tv_details_status_badge);

        tvPriorityScore = findViewById(R.id.tv_details_priority_score);
        tvPriorityExplanation = findViewById(R.id.tv_details_priority_explanation);

        cardAssignedTeam = findViewById(R.id.card_assigned_team);
        tvDetailsTeamName = findViewById(R.id.tv_details_team_name);
        tvDetailsTeamMembers = findViewById(R.id.tv_details_team_members);
        tvDetailsTeamResources = findViewById(R.id.tv_details_team_resources);
        tvDetailsTeamStatusPill = findViewById(R.id.tv_details_team_status_pill);

        tvSusceptibilityBadge = findViewById(R.id.tv_details_susceptibility_badge);
        tvSusceptibilityValue = findViewById(R.id.tv_details_susceptibility_value);

        tvCoords = findViewById(R.id.tv_details_coords);
        tvWaterLevel = findViewById(R.id.tv_details_water_level);
        tvPeople = findViewById(R.id.tv_details_people);
        tvDescription = findViewById(R.id.tv_details_description);
        ivDetailsPhoto = findViewById(R.id.iv_details_photo);
        pbPhotoLoading = findViewById(R.id.pb_details_photo_loading);
        tvDetailsNoPhoto = findViewById(R.id.tv_details_no_photo);

        ivTimelineStep1 = findViewById(R.id.iv_timeline_step1);
        ivTimelineStep2 = findViewById(R.id.iv_timeline_step2);
        ivTimelineStep3 = findViewById(R.id.iv_timeline_step3);
        ivTimelineStep4 = findViewById(R.id.iv_timeline_step4);
        tvTimelineStep1 = findViewById(R.id.tv_timeline_step1);
        tvTimelineStep2 = findViewById(R.id.tv_timeline_step2);
        tvTimelineStep3 = findViewById(R.id.tv_timeline_step3);
        tvTimelineStep4 = findViewById(R.id.tv_timeline_step4);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        if (btnRefresh != null) {
            btnRefresh.setOnClickListener(v -> refreshReportData(true));
        }
        if (swipeRefresh != null) {
            swipeRefresh.setColorSchemeResources(R.color.primary, R.color.emergency_red);
            swipeRefresh.setOnRefreshListener(() -> refreshReportData(false));
        }
    }

    private void loadReportData() {
        refreshReportData(false);
    }

    private void refreshReportData(boolean showToast) {
        if (swipeRefresh != null && !swipeRefresh.isRefreshing()) {
            swipeRefresh.setRefreshing(true);
        }
        long reportId = getIntent().getLongExtra(EXTRA_REPORT_ID, 101L);
        ReportRepository.getInstance().getReportById(reportId, new ReportRepository.ReportDetailsCallback() {
            @Override
            public void onSuccess(FloodReport report) {
                if (swipeRefresh != null) {
                    swipeRefresh.setRefreshing(false);
                }
                if (report == null) {
                    finish();
                    return;
                }
                populateReportViews(report);
                if (showToast) {
                    Toast.makeText(ReportDetailsActivity.this, "Incident status updated", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (swipeRefresh != null) {
                    swipeRefresh.setRefreshing(false);
                }
                FloodReport report = LocalDataManager.getInstance().getReportById(reportId);
                if (report != null) {
                    populateReportViews(report);
                } else {
                    finish();
                }
            }
        });
    }

    private void populateReportViews(FloodReport report) {

        tvDetailsId.setText("Incident #" + report.getId());
        tvDetailsDate.setText("Reported: " + (report.getFormattedDate() != null ? report.getFormattedDate() : "Today"));

        // Status Badge View
        IncidentStatus status = report.getStatus() != null ? report.getStatus() : IncidentStatus.PENDING;
        tvDetailsStatusBadge.setText(status.getDisplayName());

        switch (status) {
            case PENDING:
                tvDetailsStatusBadge.setBackgroundResource(R.drawable.bg_status_pending);
                tvDetailsStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.status_pending_text));
                break;
            case ASSIGNED:
                tvDetailsStatusBadge.setBackgroundResource(R.drawable.bg_status_assigned);
                tvDetailsStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.status_assigned_text));
                break;
            case IN_PROGRESS:
                tvDetailsStatusBadge.setBackgroundResource(R.drawable.bg_status_in_progress);
                tvDetailsStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.status_in_progress_text));
                break;
            case COMPLETED:
            case RESOLVED:
                tvDetailsStatusBadge.setBackgroundResource(R.drawable.bg_status_completed);
                tvDetailsStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.status_completed_text));
                break;
        }

        // Priority Score & Explanation
        PriorityLevel pLevel = report.getInitialPriorityLevel() != null ? report.getInitialPriorityLevel() : PriorityLevel.MEDIUM;
        double pScore = report.getInitialPriorityScore() > 0 ? report.getInitialPriorityScore() : 2.60;
        tvPriorityScore.setText(String.format("%s (Score: %.2f / 5.00)", pLevel.name(), pScore));

        if (pLevel == PriorityLevel.CRITICAL) {
            tvPriorityScore.setTextColor(ContextCompat.getColor(this, R.color.priority_critical));
        } else if (pLevel == PriorityLevel.HIGH) {
            tvPriorityScore.setTextColor(ContextCompat.getColor(this, R.color.priority_high));
        } else if (pLevel == PriorityLevel.MEDIUM) {
            tvPriorityScore.setTextColor(ContextCompat.getColor(this, R.color.priority_medium));
        } else {
            tvPriorityScore.setTextColor(ContextCompat.getColor(this, R.color.priority_low));
        }

        if (report.getInitialAssessmentExplanation() != null) {
            tvPriorityExplanation.setText(report.getInitialAssessmentExplanation());
        }

        // AI Flood Susceptibility
        if (report.getSusceptibilityLevel() != null && !report.getSusceptibilityLevel().isEmpty()) {
            String level = report.getSusceptibilityLevel().replace("_", " ").toUpperCase();
            tvSusceptibilityBadge.setText("AI FLOOD SUSCEPTIBILITY: " + level);
            if (report.getPredictionConfidence() != null && report.getPredictionConfidence() > 0) {
                tvSusceptibilityValue.setText(String.format("Random Forest model classified %s susceptibility zone with %.1f%% confidence via Spatial KDTree analysis.", level, report.getPredictionConfidence() * 100));
            } else {
                tvSusceptibilityValue.setText("Spatial terrain analytics and Random Forest model classified: " + level + " susceptibility zone.");
            }
        }

        // Dispatched Rescue Strike Team & Fleet Details
        if (cardAssignedTeam != null) {
            String teamName = report.getAssignedTeamName();
            if (teamName != null && !teamName.isEmpty()) {
                cardAssignedTeam.setVisibility(View.VISIBLE);
                tvDetailsTeamName.setText(teamName);

                if (report.getAssignedTeamMembers() != null && !report.getAssignedTeamMembers().isEmpty()) {
                    tvDetailsTeamMembers.setVisibility(View.VISIBLE);
                    tvDetailsTeamMembers.setText("👥 Unit Roster: " + report.getAssignedTeamMembers());
                } else {
                    tvDetailsTeamMembers.setVisibility(View.GONE);
                }

                if (report.getAssignedResourcesSummary() != null && !report.getAssignedResourcesSummary().isEmpty()) {
                    tvDetailsTeamResources.setVisibility(View.VISIBLE);
                    tvDetailsTeamResources.setText("🚤 Fleet Dispatched: " + report.getAssignedResourcesSummary());
                } else {
                    tvDetailsTeamResources.setVisibility(View.GONE);
                }

                if (status == IncidentStatus.COMPLETED || status == IncidentStatus.RESOLVED) {
                    tvDetailsTeamStatusPill.setText("MISSION COMPLETED");
                    tvDetailsTeamStatusPill.setBackgroundResource(R.drawable.bg_status_completed);
                    tvDetailsTeamStatusPill.setTextColor(ContextCompat.getColor(this, R.color.status_completed_text));
                } else if (status == IncidentStatus.IN_PROGRESS) {
                    tvDetailsTeamStatusPill.setText("ON MISSION / RESCUE ACTIVE");
                    tvDetailsTeamStatusPill.setBackgroundResource(R.drawable.bg_status_in_progress);
                    tvDetailsTeamStatusPill.setTextColor(ContextCompat.getColor(this, R.color.status_in_progress_text));
                } else {
                    tvDetailsTeamStatusPill.setText("DISPATCHED");
                    tvDetailsTeamStatusPill.setBackgroundResource(R.drawable.bg_status_assigned);
                    tvDetailsTeamStatusPill.setTextColor(ContextCompat.getColor(this, R.color.status_assigned_text));
                }
            } else if (status == IncidentStatus.ASSIGNED || status == IncidentStatus.IN_PROGRESS || status == IncidentStatus.COMPLETED) {
                cardAssignedTeam.setVisibility(View.VISIBLE);
                tvDetailsTeamName.setText("Alpha NDRF Strike Unit");
                tvDetailsTeamMembers.setVisibility(View.VISIBLE);
                tvDetailsTeamMembers.setText("👥 Unit Roster: Capt. Miller (Lead), Lt. Vance (Diver), Sgt. Davis (Paramedic)");
                tvDetailsTeamResources.setVisibility(View.VISIBLE);
                tvDetailsTeamResources.setText("🚤 Fleet Dispatched: 2x Motorized Boats • 1x Emergency Ambulance");

                if (status == IncidentStatus.COMPLETED) {
                    tvDetailsTeamStatusPill.setText("MISSION COMPLETED");
                    tvDetailsTeamStatusPill.setBackgroundResource(R.drawable.bg_status_completed);
                    tvDetailsTeamStatusPill.setTextColor(ContextCompat.getColor(this, R.color.status_completed_text));
                } else {
                    tvDetailsTeamStatusPill.setText("DISPATCHED");
                    tvDetailsTeamStatusPill.setBackgroundResource(R.drawable.bg_status_assigned);
                    tvDetailsTeamStatusPill.setTextColor(ContextCompat.getColor(this, R.color.status_assigned_text));
                }
            } else {
                cardAssignedTeam.setVisibility(View.GONE);
            }
        }

        // Location & Distress Parameters
        if (report.getLocation() != null) {
            tvCoords.setText(report.getLocation().getFormattedCoordinates());
        }
        tvWaterLevel.setText(report.getWaterLevel() != null ? report.getWaterLevel() : "Not specified");
        tvPeople.setText(report.getAffectedPeople() + " Casualties Stranded");
        tvDescription.setText(report.getDescription() != null ? report.getDescription() : "No description provided.");

        // Photo Attachment View
        String imageSource = report.getImageUrl() != null && !report.getImageUrl().isEmpty()
                ? report.getImageUrl()
                : report.getLocalImagePath();
        PhotoHelper.loadIncidentImage(this, imageSource, ivDetailsPhoto, tvDetailsNoPhoto, pbPhotoLoading);

        // Update Timeline Steps
        updateTimeline(status);
    }

    private void updateTimeline(IncidentStatus status) {
        int activeColor = ContextCompat.getColor(this, R.color.primary);
        int inactiveColor = ContextCompat.getColor(this, R.color.text_tertiary);

        boolean isAssigned = status == IncidentStatus.ASSIGNED || status == IncidentStatus.IN_PROGRESS || status == IncidentStatus.COMPLETED || status == IncidentStatus.RESOLVED;
        boolean isInProgress = status == IncidentStatus.IN_PROGRESS || status == IncidentStatus.COMPLETED || status == IncidentStatus.RESOLVED;
        boolean isCompleted = status == IncidentStatus.COMPLETED || status == IncidentStatus.RESOLVED;

        // Step 1: Always completed once submitted
        ivTimelineStep1.setColorFilter(ContextCompat.getColor(this, R.color.priority_low));
        tvTimelineStep1.setTextColor(activeColor);

        // Step 2: Assigned
        if (isAssigned) {
            ivTimelineStep2.setColorFilter(ContextCompat.getColor(this, R.color.priority_low));
            tvTimelineStep2.setTextColor(activeColor);
        } else {
            ivTimelineStep2.setColorFilter(inactiveColor);
            tvTimelineStep2.setTextColor(inactiveColor);
        }

        // Step 3: In Progress
        if (isInProgress) {
            ivTimelineStep3.setColorFilter(ContextCompat.getColor(this, R.color.priority_low));
            tvTimelineStep3.setTextColor(activeColor);
        } else {
            ivTimelineStep3.setColorFilter(inactiveColor);
            tvTimelineStep3.setTextColor(inactiveColor);
        }

        // Step 4: Completed
        if (isCompleted) {
            ivTimelineStep4.setColorFilter(ContextCompat.getColor(this, R.color.priority_low));
            tvTimelineStep4.setTextColor(activeColor);
        } else {
            ivTimelineStep4.setColorFilter(inactiveColor);
            tvTimelineStep4.setTextColor(inactiveColor);
        }
    }
}
