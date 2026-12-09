package com.floodresponse.citizen.ui.profile;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.floodresponse.citizen.R;
import com.floodresponse.citizen.data.model.User;
import com.floodresponse.citizen.data.repository.LocalDataManager;
import com.floodresponse.citizen.network.ApiClient;
import com.floodresponse.citizen.network.AuthRepository;
import com.floodresponse.citizen.network.SessionManager;
import com.floodresponse.citizen.ui.auth.LoginActivity;
import com.floodresponse.citizen.ui.home.MainActivity;
import com.floodresponse.citizen.ui.myreports.MyReportsActivity;
import com.floodresponse.citizen.ui.report.ReportIncidentActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvAvatarInitials;
    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvProfileRole;

    private TextInputLayout tilEditName;
    private TextInputEditText etEditName;
    private TextInputLayout tilEditPhone;
    private TextInputEditText etEditPhone;
    private Button btnSaveProfile;

    private TextInputLayout tilCurrentPass;
    private TextInputEditText etCurrentPass;
    private TextInputLayout tilNewPass;
    private TextInputEditText etNewPass;
    private Button btnChangePassword;

    private TextView tvServerStatusBadge;
    private TextView tvCurrentHostDisplay;
    private Button btnChangeServerIp;
    private Button btnTestConnection;

    private Button btnProfileLogout;
    private Button btnDeleteAccount;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        setupListeners();
        loadUserProfile();
        testServerPing();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_profile);
        }
    }

    private void initViews() {
        tvAvatarInitials = findViewById(R.id.tv_avatar_initials);
        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileEmail = findViewById(R.id.tv_profile_email);
        tvProfileRole = findViewById(R.id.tv_profile_role);

        tilEditName = findViewById(R.id.til_edit_name);
        etEditName = findViewById(R.id.et_edit_name);
        tilEditPhone = findViewById(R.id.til_edit_phone);
        etEditPhone = findViewById(R.id.et_edit_phone);
        btnSaveProfile = findViewById(R.id.btn_save_profile);

        tilCurrentPass = findViewById(R.id.til_current_pass);
        etCurrentPass = findViewById(R.id.et_current_pass);
        tilNewPass = findViewById(R.id.til_new_pass);
        etNewPass = findViewById(R.id.et_new_pass);
        btnChangePassword = findViewById(R.id.btn_change_password);

        tvServerStatusBadge = findViewById(R.id.tv_server_status_badge);
        tvCurrentHostDisplay = findViewById(R.id.tv_current_host_display);
        btnChangeServerIp = findViewById(R.id.btn_change_server_ip);
        btnTestConnection = findViewById(R.id.btn_test_connection);

        btnProfileLogout = findViewById(R.id.btn_profile_logout);
        btnDeleteAccount = findViewById(R.id.btn_delete_account);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        bottomNavigation.setSelectedItemId(R.id.nav_profile);
    }

    private void setupListeners() {
        btnSaveProfile.setOnClickListener(v -> saveProfileChanges());

        btnChangePassword.setOnClickListener(v -> handlePasswordChange());

        btnChangeServerIp.setOnClickListener(v -> showServerIpConfigDialog());

        btnTestConnection.setOnClickListener(v -> testServerPing());

        btnProfileLogout.setOnClickListener(v -> showLogoutConfirmation());

        btnDeleteAccount.setOnClickListener(v -> showDeleteAccountConfirmation());

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(ProfileActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_report) {
                startActivity(new Intent(ProfileActivity.this, ReportIncidentActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_my_reports) {
                startActivity(new Intent(ProfileActivity.this, MyReportsActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                return true;
            }
            return false;
        });
    }

    private void loadUserProfile() {
        User user = SessionManager.getInstance().getUser();
        if (user == null) {
            user = LocalDataManager.getInstance().getCurrentUser();
        }

        if (user != null) {
            String name = user.getName() != null ? user.getName() : "Citizen User";
            tvProfileName.setText(name);
            tvProfileEmail.setText(user.getEmail() != null ? user.getEmail() : "citizen@example.com");
            tvProfileRole.setText((user.getRole() != null ? user.getRole() : "CITIZEN").toUpperCase());

            if (!name.isEmpty()) {
                tvAvatarInitials.setText(String.valueOf(Character.toUpperCase(name.charAt(0))));
            }

            etEditName.setText(name);
            etEditPhone.setText(user.getPhone() != null ? user.getPhone() : "");
        }

        tvCurrentHostDisplay.setText(ApiClient.getServerHost());
    }

    private void saveProfileChanges() {
        String newName = etEditName.getText() != null ? etEditName.getText().toString().trim() : "";
        String newPhone = etEditPhone.getText() != null ? etEditPhone.getText().toString().trim() : "";

        if (newName.isEmpty()) {
            tilEditName.setError("Name cannot be empty");
            return;
        }
        tilEditName.setError(null);

        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("Saving Changes...");

        AuthRepository.getInstance().updateProfile(newName, newPhone, new AuthRepository.UserCallback() {
            @Override
            public void onSuccess(User user) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Save Profile Changes");
                loadUserProfile();
                Toast.makeText(ProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String errorMessage) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Save Profile Changes");
                Toast.makeText(ProfileActivity.this, "Profile update notice: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handlePasswordChange() {
        String currentPass = etCurrentPass.getText() != null ? etCurrentPass.getText().toString().trim() : "";
        String newPass = etNewPass.getText() != null ? etNewPass.getText().toString().trim() : "";

        if (currentPass.isEmpty()) {
            tilCurrentPass.setError("Current password is required");
            return;
        }
        tilCurrentPass.setError(null);

        if (newPass.length() < 6) {
            tilNewPass.setError("New password must be at least 6 characters");
            return;
        }
        tilNewPass.setError(null);

        btnChangePassword.setEnabled(false);
        btnChangePassword.setText("Updating Password...");

        AuthRepository.getInstance().changePassword(currentPass, newPass, new AuthRepository.SimpleCallback() {
            @Override
            public void onSuccess(String message) {
                btnChangePassword.setEnabled(true);
                btnChangePassword.setText("Update Password");
                etCurrentPass.setText("");
                etNewPass.setText("");
                Toast.makeText(ProfileActivity.this, "Password changed successfully!", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(String errorMessage) {
                btnChangePassword.setEnabled(true);
                btnChangePassword.setText("Update Password");
                Toast.makeText(ProfileActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void testServerPing() {
        tvServerStatusBadge.setText("Pinging...");
        tvServerStatusBadge.setBackgroundResource(R.drawable.bg_status_assigned);
        tvServerStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.status_assigned_text));

        AuthRepository.getInstance().checkServerHealth(new AuthRepository.SimpleCallback() {
            @Override
            public void onSuccess(String message) {
                tvServerStatusBadge.setText("● Online");
                tvServerStatusBadge.setBackgroundResource(R.drawable.bg_status_completed);
                tvServerStatusBadge.setTextColor(ContextCompat.getColor(ProfileActivity.this, R.color.status_completed_text));
            }

            @Override
            public void onError(String errorMessage) {
                tvServerStatusBadge.setText("⚠ Offline");
                tvServerStatusBadge.setBackgroundResource(R.drawable.bg_status_pending);
                tvServerStatusBadge.setTextColor(ContextCompat.getColor(ProfileActivity.this, R.color.status_pending_text));
            }
        });
    }

    private void showServerIpConfigDialog() {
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
                ApiClient.setServerHost(ProfileActivity.this, newHost);
                tvCurrentHostDisplay.setText(newHost);
                Toast.makeText(ProfileActivity.this, "Connecting to: " + newHost, Toast.LENGTH_SHORT).show();
                testServerPing();
            }
        });

        builder.setNeutralButton("Reset Default", (dialog, which) -> {
            ApiClient.setServerHost(ProfileActivity.this, ApiClient.DEFAULT_HOST);
            tvCurrentHostDisplay.setText(ApiClient.DEFAULT_HOST);
            testServerPing();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Sign Out")
                .setMessage("Are you sure you want to log out of your session?")
                .setPositiveButton("Sign Out", (dialog, which) -> {
                    AuthRepository.getInstance().logout();
                    Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteAccountConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account Permanently?")
                .setMessage("WARNING: This will permanently delete your citizen account and remove your active distress records. This action CANNOT be undone.")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Delete Permanently", (dialog, which) -> {
                    AuthRepository.getInstance().deleteAccount(new AuthRepository.SimpleCallback() {
                        @Override
                        public void onSuccess(String message) {
                            Toast.makeText(ProfileActivity.this, "Your account has been deleted.", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(ProfileActivity.this, "Notice: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Keep Account", null)
                .show();
    }
}
