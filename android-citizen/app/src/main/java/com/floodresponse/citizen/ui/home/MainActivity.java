package com.floodresponse.citizen.ui.home;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.floodresponse.citizen.R;
import com.floodresponse.citizen.data.model.FloodReport;
import com.floodresponse.citizen.data.model.IncidentStatus;
import com.floodresponse.citizen.data.model.User;
import com.floodresponse.citizen.data.repository.LocalDataManager;
import com.floodresponse.citizen.network.ApiClient;
import com.floodresponse.citizen.network.AuthRepository;
import com.floodresponse.citizen.network.ReportRepository;
import com.floodresponse.citizen.network.SessionManager;
import com.floodresponse.citizen.ui.myreports.MyReportsActivity;
import com.floodresponse.citizen.ui.profile.ProfileActivity;
import com.floodresponse.citizen.ui.report.ReportIncidentActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvHomeGreeting;
    private TextView tvActiveReportsBadge;
    private TextView tvStatActiveCount;
    private MaterialCardView cardReportIncident;
    private MaterialCardView cardMyReports;
    private MaterialCardView cardHomeProfile;
    private Button btnCallHelpline;

    private View layoutHomeServerStatus;
    private ImageView ivHomeServerIcon;
    private TextView tvHomeServerStatus;
    private FrameLayout btnHomeAvatar;
    private TextView tvHomeAvatarInitial;

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initViews();
        setupListeners();
        setupBottomNavigation();
        updateUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
        updateUI();
        checkServerPing();
    }

    private void initViews() {
        tvHomeGreeting = findViewById(R.id.tv_home_greeting);
        tvActiveReportsBadge = findViewById(R.id.tv_active_reports_badge);
        tvStatActiveCount = findViewById(R.id.tv_stat_active_count);
        cardReportIncident = findViewById(R.id.card_report_incident);
        cardMyReports = findViewById(R.id.card_my_reports);
        cardHomeProfile = findViewById(R.id.card_home_profile);
        btnCallHelpline = findViewById(R.id.btn_call_helpline);

        layoutHomeServerStatus = findViewById(R.id.layout_home_server_status);
        ivHomeServerIcon = findViewById(R.id.iv_home_server_icon);
        tvHomeServerStatus = findViewById(R.id.tv_home_server_status);
        btnHomeAvatar = findViewById(R.id.btn_home_avatar);
        tvHomeAvatarInitial = findViewById(R.id.tv_home_avatar_initial);

        bottomNavigation = findViewById(R.id.bottom_navigation);
    }

    private void setupListeners() {
        cardReportIncident.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ReportIncidentActivity.class);
            startActivity(intent);
        });

        cardMyReports.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MyReportsActivity.class);
            startActivity(intent);
        });

        if (cardHomeProfile != null) {
            cardHomeProfile.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(intent);
            });
        }

        if (btnHomeAvatar != null) {
            btnHomeAvatar.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(intent);
            });
        }

        if (layoutHomeServerStatus != null) {
            layoutHomeServerStatus.setOnClickListener(v -> showServerIpDialog());
        }

        tvHomeGreeting.setOnLongClickListener(v -> {
            showServerIpDialog();
            return true;
        });

        btnCallHelpline.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"));
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Emergency Helpline: 112 (Disaster Response Control)", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupBottomNavigation() {
        if (bottomNavigation == null) return;
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_report) {
                Intent intent = new Intent(MainActivity.this, ReportIncidentActivity.class);
                startActivity(intent);
                return true;
            } else if (id == R.id.nav_my_reports) {
                Intent intent = new Intent(MainActivity.this, MyReportsActivity.class);
                startActivity(intent);
                return true;
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    private void checkServerPing() {
        if (tvHomeServerStatus == null) return;
        String host = ApiClient.getServerHost();
        tvHomeServerStatus.setText("Pinging...");

        AuthRepository.getInstance().checkServerHealth(host, new AuthRepository.PingCallback() {
            @Override
            public void onResult(boolean isOnline, String message) {
                if (isOnline) {
                    tvHomeServerStatus.setText("Online");
                    layoutHomeServerStatus.setBackgroundResource(R.drawable.bg_status_completed);
                    tvHomeServerStatus.setTextColor(ContextCompat.getColor(MainActivity.this, R.color.status_completed_text));
                    if (ivHomeServerIcon != null) {
                        ivHomeServerIcon.setColorFilter(ContextCompat.getColor(MainActivity.this, R.color.status_completed_text));
                    }
                } else {
                    tvHomeServerStatus.setText("Offline");
                    layoutHomeServerStatus.setBackgroundResource(R.drawable.bg_status_in_progress);
                    tvHomeServerStatus.setTextColor(ContextCompat.getColor(MainActivity.this, R.color.status_in_progress_text));
                    if (ivHomeServerIcon != null) {
                        ivHomeServerIcon.setColorFilter(ContextCompat.getColor(MainActivity.this, R.color.status_in_progress_text));
                    }
                }
            }
        });
    }

    private void showServerIpDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Backend Server IP Configuration");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        TextView hint = new TextView(this);
        hint.setText("Enter the Laptop / Server URL running Spring Boot:");
        hint.setTextSize(13);
        layout.addView(hint);

        final EditText etIp = new EditText(this);
        etIp.setText(ApiClient.getServerHost());
        etIp.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        layout.addView(etIp);

        builder.setView(layout);

        builder.setPositiveButton("Save & Connect", (dialog, which) -> {
            String newHost = etIp.getText().toString().trim();
            if (!newHost.isEmpty()) {
                ApiClient.setServerHost(MainActivity.this, newHost);
                Toast.makeText(MainActivity.this, "Set server host to " + newHost, Toast.LENGTH_SHORT).show();
                checkServerPing();
            }
        });

        builder.setNeutralButton("Reset Default", (dialog, which) -> {
            ApiClient.setServerHost(MainActivity.this, ApiClient.DEFAULT_HOST);
            checkServerPing();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void updateUI() {
        User user = SessionManager.getInstance().getUser();
        if (user == null) {
            user = LocalDataManager.getInstance().getCurrentUser();
        }
        if (user != null) {
            String name = user.getName() != null ? user.getName() : "Citizen";
            tvHomeGreeting.setText("Hello, " + name + " 👋");
            if (!name.isEmpty() && tvHomeAvatarInitial != null) {
                tvHomeAvatarInitial.setText(String.valueOf(Character.toUpperCase(name.charAt(0))));
            }
        } else {
            tvHomeGreeting.setText("Hello, Citizen 👋");
        }

        ReportRepository.getInstance().getMyReports(new ReportRepository.ReportsListCallback() {
            @Override
            public void onSuccess(List<FloodReport> reports) {
                int activeCount = 0;
                int totalCount = 0;
                if (reports != null) {
                    totalCount = reports.size();
                    for (FloodReport r : reports) {
                        if (r.getStatus() != IncidentStatus.COMPLETED) {
                            activeCount++;
                        }
                    }
                }
                tvActiveReportsBadge.setText(activeCount + " Active");
                if (tvStatActiveCount != null) {
                    tvStatActiveCount.setText(String.valueOf(totalCount));
                }
            }

            @Override
            public void onError(String errorMessage) {
                List<FloodReport> myReports = LocalDataManager.getInstance().getMyReports();
                int activeCount = 0;
                for (FloodReport r : myReports) {
                    if (r.getStatus() != IncidentStatus.COMPLETED) {
                        activeCount++;
                    }
                }
                tvActiveReportsBadge.setText(activeCount + " Active");
                if (tvStatActiveCount != null) {
                    tvStatActiveCount.setText(String.valueOf(myReports.size()));
                }
            }
        });
    }
}
