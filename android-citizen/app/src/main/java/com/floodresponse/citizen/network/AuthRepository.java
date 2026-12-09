package com.floodresponse.citizen.network;

import android.util.Log;
import com.floodresponse.citizen.data.model.User;
import com.floodresponse.citizen.data.repository.LocalDataManager;
import com.floodresponse.citizen.network.dto.ApiResponseDto;
import com.floodresponse.citizen.network.dto.AuthResponseDto;
import com.floodresponse.citizen.network.dto.LoginRequestDto;
import com.floodresponse.citizen.network.dto.RegisterRequestDto;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private static final String TAG = "FloodGuardNet";

    public interface AuthCallback {
        void onSuccess(User user, String token);
        void onError(String errorMessage);
    }

    public interface UserCallback {
        void onSuccess(User user);
        void onError(String errorMessage);
    }

    public interface SimpleCallback {
        void onSuccess(String message);
        void onError(String errorMessage);
    }

    public interface PingCallback {
        void onResult(boolean isOnline, String message);
    }

    private static AuthRepository instance;

    private AuthRepository() {}

    public static synchronized AuthRepository getInstance() {
        if (instance == null) {
            instance = new AuthRepository();
        }
        return instance;
    }

    public void login(String email, String password, AuthCallback callback) {
        LoginRequestDto request = new LoginRequestDto(email, password);

        ApiClient.getAuthApi().login(request).enqueue(new Callback<ApiResponseDto<AuthResponseDto>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<AuthResponseDto>> call, Response<ApiResponseDto<AuthResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    AuthResponseDto data = response.body().getData();
                    User user = mapToUser(data.getUser());

                    Log.d(TAG, "Backend login successful for " + email + ", token acquired.");
                    // Save session & mirror locally
                    SessionManager.getInstance().saveSession(data.getToken(), user);
                    LocalDataManager.getInstance().saveUserFromBackend(user, password);

                    callback.onSuccess(user, data.getToken());
                } else {
                    Log.w(TAG, "Backend login HTTP code: " + response.code() + ", checking credentials...");
                    if (response.code() == 401) {
                        callback.onError("Invalid email or password.");
                        return;
                    }
                    // Try local fallback if valid locally
                    boolean localSuccess = LocalDataManager.getInstance().login(email, password);
                    if (localSuccess) {
                        User localUser = LocalDataManager.getInstance().getCurrentUser();
                        String demoToken = "DEMO_JWT_TOKEN_WEEK2_" + System.currentTimeMillis();
                        SessionManager.getInstance().saveSession(demoToken, localUser);
                        callback.onSuccess(localUser, demoToken);
                    } else {
                        callback.onError("Invalid email or password.");
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<AuthResponseDto>> call, Throwable t) {
                Log.e(TAG, "Backend login network failure: " + t.getMessage(), t);
                // Network unavailable -> graceful local fallback
                boolean localSuccess = LocalDataManager.getInstance().login(email, password);
                if (localSuccess) {
                    User localUser = LocalDataManager.getInstance().getCurrentUser();
                    String demoToken = "LOCAL_OFFLINE_TOKEN_" + System.currentTimeMillis();
                    SessionManager.getInstance().saveSession(demoToken, localUser);
                    callback.onSuccess(localUser, demoToken);
                } else {
                    callback.onError("Server unreachable (" + t.getMessage() + "). Please check your network or credentials.");
                }
            }
        });
    }

    public void register(String name, String email, String phone, String password, AuthCallback callback) {
        RegisterRequestDto request = new RegisterRequestDto(name, email, password, phone, "CITIZEN");

        ApiClient.getAuthApi().register(request).enqueue(new Callback<ApiResponseDto<AuthResponseDto>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<AuthResponseDto>> call, Response<ApiResponseDto<AuthResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    AuthResponseDto data = response.body().getData();
                    User user = mapToUser(data.getUser());

                    Log.d(TAG, "Backend registration successful for " + email + ", token saved.");
                    // Save session & local mirror
                    SessionManager.getInstance().saveSession(data.getToken(), user);
                    LocalDataManager.getInstance().saveUserFromBackend(user, password);

                    callback.onSuccess(user, data.getToken());
                } else {
                    Log.w(TAG, "Backend register HTTP code: " + response.code() + ", falling back locally...");
                    // Fallback to local registration if server error
                    boolean localReg = LocalDataManager.getInstance().register(name, email, phone, password);
                    if (localReg) {
                        User localUser = LocalDataManager.getInstance().getCurrentUser();
                        String demoToken = "LOCAL_TOKEN_" + System.currentTimeMillis();
                        SessionManager.getInstance().saveSession(demoToken, localUser);
                        callback.onSuccess(localUser, demoToken);
                    } else {
                        callback.onError("An account with this email already exists.");
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<AuthResponseDto>> call, Throwable t) {
                Log.e(TAG, "Backend register failure: " + t.getMessage(), t);
                // Offline fallback
                boolean localReg = LocalDataManager.getInstance().register(name, email, phone, password);
                if (localReg) {
                    User localUser = LocalDataManager.getInstance().getCurrentUser();
                    String demoToken = "OFFLINE_TOKEN_" + System.currentTimeMillis();
                    SessionManager.getInstance().saveSession(demoToken, localUser);
                    callback.onSuccess(localUser, demoToken);
                } else {
                    callback.onError("Server connection failed (" + t.getMessage() + ").");
                }
            }
        });
    }

    public void loginSampleAccount(AuthCallback callback) {
        login("john@example.com", "password123", new AuthCallback() {
            @Override
            public void onSuccess(User user, String token) {
                callback.onSuccess(user, token);
            }

            @Override
            public void onError(String errorMessage) {
                Log.w(TAG, "Sample account login error: " + errorMessage + ", falling back to local...");
                // Instant sample fallback
                LocalDataManager.getInstance().loginSampleAccount();
                User user = LocalDataManager.getInstance().getCurrentUser();
                String demoToken = "SAMPLE_ACCOUNT_TOKEN_" + System.currentTimeMillis();
                SessionManager.getInstance().saveSession(demoToken, user);
                callback.onSuccess(user, demoToken);
            }
        });
    }

    public void loginGoogle(String googleName, String googleEmail, String phone, AuthCallback callback) {
        String defaultPassword = "GoogleOAuthSecurePassword123!";
        String safePhone = (phone != null && !phone.trim().isEmpty()) ? phone.trim() : "";
        // Attempt login first if user is already registered on the backend
        login(googleEmail, defaultPassword, new AuthCallback() {
            @Override
            public void onSuccess(User user, String token) {
                if (googleName != null && !googleName.trim().isEmpty() && !googleName.equalsIgnoreCase(user.getName())) {
                    user.setName(googleName.trim());
                }
                if (!safePhone.isEmpty() && !safePhone.equalsIgnoreCase(user.getPhone())) {
                    user.setPhone(safePhone);
                }
                LocalDataManager.getInstance().saveUserFromBackend(user, defaultPassword);
                callback.onSuccess(user, token);
            }

            @Override
            public void onError(String errorMessage) {
                // If login fails (not yet registered), register the Google account with provided name and phone
                Log.d(TAG, "Google user not found on backend, registering account for " + googleEmail);
                register(googleName, googleEmail, safePhone, defaultPassword, new AuthCallback() {
                    @Override
                    public void onSuccess(User user, String token) {
                        callback.onSuccess(user, token);
                    }

                    @Override
                    public void onError(String regError) {
                        // If registration also fails, create a seamless local Google citizen profile
                        Log.w(TAG, "Google online auth failed, activating local Google session: " + regError);
                        LocalDataManager.getInstance().register(googleName, googleEmail, safePhone, defaultPassword);
                        User localUser = LocalDataManager.getInstance().getCurrentUser();
                        String googleToken = "GOOGLE_OAUTH_TOKEN_" + System.currentTimeMillis();
                        SessionManager.getInstance().saveSession(googleToken, localUser);
                        callback.onSuccess(localUser, googleToken);
                    }
                });
            }
        });
    }

    public void updateProfile(String name, String phone, UserCallback callback) {
        com.floodresponse.citizen.network.dto.UpdateProfileRequestDto req =
                new com.floodresponse.citizen.network.dto.UpdateProfileRequestDto(name, phone);
        User u = SessionManager.getInstance().getUser();
        String email = u != null ? u.getEmail() : null;

        ApiClient.getAuthApi().updateProfile(email, req).enqueue(new Callback<ApiResponseDto<AuthResponseDto.UserResponseDto>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<AuthResponseDto.UserResponseDto>> call, Response<ApiResponseDto<AuthResponseDto.UserResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    User updated = mapToUser(response.body().getData());
                    SessionManager.getInstance().updateUser(updated);
                    LocalDataManager.getInstance().updateCurrentUser(name, phone);
                    callback.onSuccess(updated);
                } else {
                    // Update local user
                    LocalDataManager.getInstance().updateCurrentUser(name, phone);
                    User localUser = LocalDataManager.getInstance().getCurrentUser();
                    SessionManager.getInstance().updateUser(localUser);
                    callback.onSuccess(localUser);
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<AuthResponseDto.UserResponseDto>> call, Throwable t) {
                // Offline fallback
                LocalDataManager.getInstance().updateCurrentUser(name, phone);
                User localUser = LocalDataManager.getInstance().getCurrentUser();
                SessionManager.getInstance().updateUser(localUser);
                callback.onSuccess(localUser);
            }
        });
    }

    public void changePassword(String currentPassword, String newPassword, SimpleCallback callback) {
        com.floodresponse.citizen.network.dto.ChangePasswordRequestDto req =
                new com.floodresponse.citizen.network.dto.ChangePasswordRequestDto(currentPassword, newPassword);
        User u = SessionManager.getInstance().getUser();
        String email = u != null ? u.getEmail() : null;

        ApiClient.getAuthApi().changePassword(email, req).enqueue(new Callback<ApiResponseDto<String>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<String>> call, Response<ApiResponseDto<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LocalDataManager.getInstance().changePassword(email, newPassword);
                    callback.onSuccess("Password updated successfully.");
                } else {
                    String msg = response.code() == 400 ? "Current password does not match." : "Unable to change password (HTTP " + response.code() + ")";
                    callback.onError(msg);
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<String>> call, Throwable t) {
                callback.onError("Server connection error: " + t.getMessage());
            }
        });
    }

    public void deleteAccount(SimpleCallback callback) {
        User u = SessionManager.getInstance().getUser();
        String email = u != null ? u.getEmail() : null;

        ApiClient.getAuthApi().deleteAccount(email).enqueue(new Callback<ApiResponseDto<String>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<String>> call, Response<ApiResponseDto<String>> response) {
                if (response.isSuccessful()) {
                    logout();
                    LocalDataManager.getInstance().deleteAccount(email);
                    callback.onSuccess("Account deleted successfully.");
                } else {
                    callback.onError("Failed to delete account on server (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<String>> call, Throwable t) {
                callback.onError("Server connection failed (" + t.getMessage() + "). Account was not deleted.");
            }
        });
    }

    public void checkServerHealth(SimpleCallback callback) {
        ApiClient.getAuthApi().checkHealth().enqueue(new Callback<ApiResponseDto<Object>>() {
            @Override
            public void onResponse(Call<ApiResponseDto<Object>> call, Response<ApiResponseDto<Object>> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess("Online");
                } else {
                    callback.onError("HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponseDto<Object>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void checkServerHealth(String host, PingCallback callback) {
        checkServerHealth(new SimpleCallback() {
            @Override
            public void onSuccess(String message) {
                callback.onResult(true, message);
            }

            @Override
            public void onError(String errorMessage) {
                callback.onResult(false, errorMessage);
            }
        });
    }

    public void logout() {
        SessionManager.getInstance().clearSession();
        LocalDataManager.getInstance().logout();
    }

    private User mapToUser(AuthResponseDto.UserResponseDto dto) {
        if (dto == null) return null;
        return new User(dto.getId(), dto.getName(), dto.getEmail(), dto.getPhone(), dto.getRole());
    }
}
