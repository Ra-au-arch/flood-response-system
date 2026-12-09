package com.floodresponse.citizen.ui.myreports;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.floodresponse.citizen.R;
import com.floodresponse.citizen.data.model.FloodReport;
import com.floodresponse.citizen.data.repository.LocalDataManager;
import com.floodresponse.citizen.network.ReportRepository;
import com.floodresponse.citizen.ui.details.ReportDetailsActivity;
import com.floodresponse.citizen.ui.home.MainActivity;
import com.floodresponse.citizen.ui.profile.ProfileActivity;
import com.floodresponse.citizen.ui.report.ReportIncidentActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MyReportsActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvTotalBadge;
    private TextView tvEmptyState;
    private RecyclerView rvReports;
    private SwipeRefreshLayout swipeRefresh;
    private FloatingActionButton fabNewReport;
    private ReportsAdapter adapter;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        initViews();
        setupRecyclerView();
        setupListeners();
        setupBottomNavigation();
        loadReports();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_my_reports);
        }
        loadReports();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_my_reports);
        tvTotalBadge = findViewById(R.id.tv_total_reports_badge);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        rvReports = findViewById(R.id.rv_my_reports);
        swipeRefresh = findViewById(R.id.swipe_refresh_my_reports);
        fabNewReport = findViewById(R.id.fab_new_report);
        bottomNavigation = findViewById(R.id.bottom_navigation);
    }

    private void setupRecyclerView() {
        rvReports.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReportsAdapter(report -> {
            Intent intent = new Intent(MyReportsActivity.this, ReportDetailsActivity.class);
            intent.putExtra(ReportDetailsActivity.EXTRA_REPORT_ID, report.getId());
            startActivity(intent);
        });
        rvReports.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        fabNewReport.setOnClickListener(v -> {
            Intent intent = new Intent(MyReportsActivity.this, ReportIncidentActivity.class);
            startActivity(intent);
        });

        if (swipeRefresh != null) {
            swipeRefresh.setColorSchemeResources(R.color.primary, R.color.emergency_red);
            swipeRefresh.setOnRefreshListener(this::loadReports);
        }
    }

    private void setupBottomNavigation() {
        if (bottomNavigation == null) return;
        bottomNavigation.setSelectedItemId(R.id.nav_my_reports);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(MyReportsActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_report) {
                startActivity(new Intent(MyReportsActivity.this, ReportIncidentActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_my_reports) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MyReportsActivity.this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadReports() {
        if (swipeRefresh != null && !swipeRefresh.isRefreshing()) {
            swipeRefresh.setRefreshing(true);
        }

        ReportRepository.getInstance().getMyReports(new ReportRepository.ReportsListCallback() {
            @Override
            public void onSuccess(List<FloodReport> reports) {
                if (swipeRefresh != null) {
                    swipeRefresh.setRefreshing(false);
                }

                if (reports == null || reports.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                    rvReports.setVisibility(View.GONE);
                    tvTotalBadge.setText("0 Reports");
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                    rvReports.setVisibility(View.VISIBLE);
                    tvTotalBadge.setText(reports.size() + " Reports");
                    adapter.setReports(reports);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (swipeRefresh != null) {
                    swipeRefresh.setRefreshing(false);
                }

                List<FloodReport> localReports = LocalDataManager.getInstance().getMyReports();
                adapter.setReports(localReports);
                tvTotalBadge.setText(localReports.size() + " Reports");
            }
        });
    }
}
