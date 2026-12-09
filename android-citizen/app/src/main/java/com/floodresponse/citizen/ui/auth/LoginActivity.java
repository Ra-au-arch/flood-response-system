package com.floodresponse.citizen.ui.auth;

import android.accounts.AccountManager;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.floodresponse.citizen.R;
import com.floodresponse.citizen.data.model.User;
import com.floodresponse.citizen.data.repository.LocalDataManager;
import com.floodresponse.citizen.network.AuthRepository;
import com.floodresponse.citizen.ui.home.MainActivity;
import com.floodresponse.citizen.util.ValidationUtil;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button btnLogin;
    private Button btnGoogleSignin;
    private Button btnSampleAccount;
    private TextView tvGoToRegister;

    private GoogleSignInClient mGoogleSignInClient;

    // 1. Official Google Play Services Sign-In Launcher
    private final ActivityResultLauncher<Intent> googleSignInLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                try {
                    GoogleSignInAccount account = task.getResult(ApiException.class);
                    if (account != null && account.getEmail() != null) {
                        String googleName = account.getDisplayName() != null ? account.getDisplayName() : "";
                        handleGoogleAccountSelected(account.getEmail(), googleName);
                        return;
                    }
                } catch (Exception e) {
                    Log.w(TAG, "Google Play Services SignIn failed: " + e.getMessage() + ", trying system Account Chooser");
                }
                // Fallback to native system account chooser
                launchSystemAccountPicker();
            });

    // 2. Android Native System Account Chooser Launcher
    private final ActivityResultLauncher<Intent> systemAccountPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                setButtonsEnabled(true);
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String accountName = result.getData().getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
                    if (accountName != null && !accountName.trim().isEmpty()) {
                        String cleanEmail = accountName.trim();
                        handleGoogleAccountSelected(cleanEmail, "");
                        return;
                    }
                }
                // If user dismissed or no account picked, offer the direct account dialog
                showManualGoogleAccountPicker();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupGoogleSignIn();
        setupListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        btnGoogleSignin = findViewById(R.id.btn_google_signin);
        btnSampleAccount = findViewById(R.id.btn_sample_account);
        tvGoToRegister = findViewById(R.id.tv_go_to_register);
    }

    private void setupGoogleSignIn() {
        try {
            GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .requestProfile()
                    .build();
            mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
        } catch (Exception e) {
            Log.w(TAG, "GoogleSignInClient initialization warning: " + e.getMessage());
        }
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> handleLogin());

        btnGoogleSignin.setOnClickListener(v -> startGoogleSignInFlow());

        btnSampleAccount.setOnClickListener(v -> {
            setButtonsEnabled(false);
            AuthRepository.getInstance().loginSampleAccount(new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(User user, String token) {
                    setButtonsEnabled(true);
                    Toast.makeText(LoginActivity.this, "Signed in with Sample Account (" + user.getName() + ")", Toast.LENGTH_SHORT).show();
                    navigateToHome();
                }

                @Override
                public void onError(String errorMessage) {
                    setButtonsEnabled(true);
                    Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            });
        });

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void startGoogleSignInFlow() {
        setButtonsEnabled(false);
        // Priority 1: Launch Android Native System Account Chooser (Presents all on-device Google accounts)
        launchSystemAccountPicker();
    }

    private void launchSystemAccountPicker() {
        try {
            Intent chooseAccountIntent = AccountManager.newChooseAccountIntent(
                    null,
                    null,
                    new String[]{"com.google"},
                    null,
                    null,
                    null,
                    null
            );
            systemAccountPickerLauncher.launch(chooseAccountIntent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Log.w(TAG, "Native account chooser not available: " + e.getMessage());
            // Priority 2: Try Play Services GoogleSignInClient
            if (mGoogleSignInClient != null) {
                try {
                    mGoogleSignInClient.signOut().addOnCompleteListener(this, task -> {
                        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
                        googleSignInLauncher.launch(signInIntent);
                    });
                    return;
                } catch (Exception ignored) {}
            }
            // Priority 3: Fallback custom modal
            showManualGoogleAccountPicker();
        }
    }

    private void handleGoogleAccountSelected(String email, String defaultName) {
        if (email == null || email.trim().isEmpty()) {
            showManualGoogleAccountPicker();
            return;
        }
        final String cleanEmail = email.trim();

        // 1. Check if user is already saved in local storage from a previous session
        if (LocalDataManager.getInstance().isUserRegistered(cleanEmail)) {
            User localUser = LocalDataManager.getInstance().getUserByEmail(cleanEmail);
            String savedName = (localUser != null && localUser.getName() != null && !localUser.getName().trim().isEmpty())
                    ? localUser.getName()
                    : defaultName;
            String savedPhone = (localUser != null && localUser.getPhone() != null) ? localUser.getPhone() : "";

            // User already registered! Directly log them in without prompting for details
            Log.d(TAG, "Existing local Google user found for " + cleanEmail + ", proceeding with seamless login.");
            completeGoogleLogin(savedName, cleanEmail, savedPhone);
            return;
        }

        // 2. Not found locally? Check if account already exists on the backend server
        setButtonsEnabled(false);
        Toast.makeText(this, "Signing in with Google (" + cleanEmail + ")...", Toast.LENGTH_SHORT).show();

        AuthRepository.getInstance().login(cleanEmail, "GoogleOAuthSecurePassword123!", new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(User user, String token) {
                setButtonsEnabled(true);
                Toast.makeText(LoginActivity.this, "Welcome back, " + user.getName() + "!", Toast.LENGTH_SHORT).show();
                navigateToHome();
            }

            @Override
            public void onError(String errorMessage) {
                // 3. User does NOT exist yet (first-time Google sign-up) -> Ask for name and phone
                setButtonsEnabled(true);
                promptGoogleProfileDetails(cleanEmail, defaultName);
            }
        });
    }

    private void promptGoogleProfileDetails(String email, String defaultName) {
        setButtonsEnabled(true);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Google Citizen Profile");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 20);

        TextView tvEmailLabel = new TextView(this);
        tvEmailLabel.setText("Account: " + email);
        tvEmailLabel.setTextColor(getColor(R.color.primary));
        tvEmailLabel.setTextSize(13);
        tvEmailLabel.setPadding(0, 0, 0, 16);
        layout.addView(tvEmailLabel);

        final EditText etName = new EditText(this);
        etName.setHint("Enter your Full Name");
        String initialName = defaultName;
        if ((initialName == null || initialName.trim().isEmpty()) && LocalDataManager.getInstance().isUserRegistered(email)) {
            User u = LocalDataManager.getInstance().getUserByEmail(email);
            if (u != null) initialName = u.getName();
        }
        if (initialName != null && !initialName.trim().isEmpty()) {
            etName.setText(initialName);
        }
        etName.setTextColor(getColor(R.color.text_primary));
        etName.setBackgroundResource(R.drawable.bg_input_outline);
        etName.setPadding(30, 26, 30, 26);
        layout.addView(etName);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Enter Phone Number (e.g. +91 9876543210)");
        etPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        if (LocalDataManager.getInstance().isUserRegistered(email)) {
            User u = LocalDataManager.getInstance().getUserByEmail(email);
            if (u != null && u.getPhone() != null && !u.getPhone().trim().isEmpty()) {
                etPhone.setText(u.getPhone());
            }
        }
        etPhone.setTextColor(getColor(R.color.text_primary));
        etPhone.setBackgroundResource(R.drawable.bg_input_outline);
        etPhone.setPadding(30, 26, 30, 26);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 16;
        etPhone.setLayoutParams(lp);
        layout.addView(etPhone);

        builder.setView(layout);

        builder.setPositiveButton("Continue", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            if (name.isEmpty()) {
                name = formatNameFromEmail(email);
            }
            completeGoogleLogin(name, email, phone);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> setButtonsEnabled(true));
        builder.setCancelable(false);
        builder.show();
    }

    private void showManualGoogleAccountPicker() {
        setButtonsEnabled(true);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Google Account Sign-In");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 20);

        TextView info = new TextView(this);
        info.setText("Select or enter your Google account details:");
        info.setTextColor(getColor(R.color.text_secondary));
        info.setTextSize(13);
        info.setPadding(0, 0, 0, 16);
        layout.addView(info);

        final EditText etGoogleEmail = new EditText(this);
        etGoogleEmail.setHint("Your Gmail Address (e.g. yourname@gmail.com)");
        etGoogleEmail.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etGoogleEmail.setTextColor(getColor(R.color.text_primary));
        etGoogleEmail.setBackgroundResource(R.drawable.bg_input_outline);
        etGoogleEmail.setPadding(30, 26, 30, 26);
        layout.addView(etGoogleEmail);

        final EditText etName = new EditText(this);
        etName.setHint("Your Full Name (e.g. Raghul)");
        etName.setTextColor(getColor(R.color.text_primary));
        etName.setBackgroundResource(R.drawable.bg_input_outline);
        etName.setPadding(30, 26, 30, 26);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 16;
        etName.setLayoutParams(lp);
        layout.addView(etName);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Emergency Contact Phone (e.g. +91 9876543210)");
        etPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        etPhone.setTextColor(getColor(R.color.text_primary));
        etPhone.setBackgroundResource(R.drawable.bg_input_outline);
        etPhone.setPadding(30, 26, 30, 26);
        LinearLayout.LayoutParams lpPhone = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpPhone.topMargin = 16;
        etPhone.setLayoutParams(lpPhone);
        layout.addView(etPhone);

        builder.setView(layout);

        builder.setPositiveButton("Sign In", (dialog, which) -> {
            String email = etGoogleEmail.getText().toString().trim();
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            if (email.isEmpty()) {
                email = "citizen.user@gmail.com";
            }
            if (LocalDataManager.getInstance().isUserRegistered(email)) {
                User u = LocalDataManager.getInstance().getUserByEmail(email);
                if (name.isEmpty() && u != null && u.getName() != null) name = u.getName();
                if (phone.isEmpty() && u != null && u.getPhone() != null) phone = u.getPhone();
            }
            if (name.isEmpty() && phone.isEmpty()) {
                handleGoogleAccountSelected(email, "");
            } else {
                if (name.isEmpty()) {
                    name = formatNameFromEmail(email);
                }
                completeGoogleLogin(name, email, phone);
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> setButtonsEnabled(true));
        builder.show();
    }

    private String formatNameFromEmail(String email) {
        if (email == null || !email.contains("@")) return "Google Citizen";
        String prefix = email.split("@")[0].replace(".", " ").replace("_", " ").trim();
        if (prefix.isEmpty()) return "Google Citizen";
        StringBuilder sb = new StringBuilder();
        for (String part : prefix.split("\\s+")) {
            if (!part.isEmpty()) {
                sb.append(Character.toUpperCase(part.charAt(0)))
                  .append(part.substring(1).toLowerCase())
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }

    private void completeGoogleLogin(String googleName, String googleEmail, String phone) {
        setButtonsEnabled(false);
        Toast.makeText(this, "Signing in as " + googleName + " (" + googleEmail + ")...", Toast.LENGTH_SHORT).show();

        AuthRepository.getInstance().loginGoogle(googleName, googleEmail, phone, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(User user, String token) {
                setButtonsEnabled(true);
                Toast.makeText(LoginActivity.this, "Welcome, " + user.getName(), Toast.LENGTH_SHORT).show();
                navigateToHome();
            }

            @Override
            public void onError(String errorMessage) {
                setButtonsEnabled(true);
                Toast.makeText(LoginActivity.this, "Google Sign-In: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void handleLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (email.isEmpty() && password.isEmpty()) {
            Toast.makeText(this, "Please enter your email and password, or tap 'Sign in with Google' below", Toast.LENGTH_SHORT).show();
            etEmail.setError("Email required");
            etEmail.requestFocus();
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (!ValidationUtil.isValidPassword(password)) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        setButtonsEnabled(false);
        btnLogin.setText("Signing In...");

        AuthRepository.getInstance().login(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(User user, String token) {
                setButtonsEnabled(true);
                btnLogin.setText(R.string.login_button);
                Toast.makeText(LoginActivity.this, "Welcome back, " + user.getName(), Toast.LENGTH_SHORT).show();
                navigateToHome();
            }

            @Override
            public void onError(String errorMessage) {
                setButtonsEnabled(true);
                btnLogin.setText(R.string.login_button);
                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setButtonsEnabled(boolean enabled) {
        if (btnLogin != null) btnLogin.setEnabled(enabled);
        if (btnGoogleSignin != null) btnGoogleSignin.setEnabled(enabled);
        if (btnSampleAccount != null) btnSampleAccount.setEnabled(enabled);
    }

    private void navigateToHome() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
