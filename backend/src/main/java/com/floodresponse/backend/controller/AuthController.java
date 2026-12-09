package com.floodresponse.backend.controller;

import com.floodresponse.backend.dto.ApiResponse;
import com.floodresponse.backend.dto.AuthResponse;
import com.floodresponse.backend.dto.UserDto;
import com.floodresponse.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Citizen and Administrator registration, authentication, and session endpoints")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register citizen or administrator account", description = "Registers a new user and returns a Bearer JWT authentication token")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody UserDto.RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user credentials", description = "Authenticates user email/password and returns a Bearer JWT authentication token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody UserDto.LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Authentication successful", response));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile", description = "Returns the profile and role of the currently logged-in user based on JWT Bearer token")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<UserDto.Response>> getCurrentUser(
            Authentication authentication,
            @RequestParam(required = false) String email) {
        String targetEmail = (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser"))
                ? authentication.getName()
                : email;
        if (targetEmail == null || targetEmail.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Unauthorized"));
        }
        UserDto.Response response = authService.getCurrentUser(targetEmail);
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", response));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update user profile details", description = "Updates name and phone number for the authenticated user")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<UserDto.Response>> updateProfile(
            Authentication authentication,
            @RequestParam(required = false) String email,
            @Valid @RequestBody UserDto.UpdateProfileRequest request) {
        String targetEmail = (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser"))
                ? authentication.getName()
                : email;
        if (targetEmail == null || targetEmail.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Authentication required"));
        }
        UserDto.Response response = authService.updateProfile(targetEmail, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    @PutMapping("/password")
    @Operation(summary = "Change account password", description = "Changes password after verifying existing password")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<String>> changePassword(
            Authentication authentication,
            @RequestParam(required = false) String email,
            @Valid @RequestBody UserDto.ChangePasswordRequest request) {
        String targetEmail = (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser"))
                ? authentication.getName()
                : email;
        if (targetEmail == null || targetEmail.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Authentication required"));
        }
        authService.changePassword(targetEmail, request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", "Password has been updated"));
    }

    @DeleteMapping("/account")
    @Operation(summary = "Delete user account", description = "Permanently deletes user account and cleans up associated reports")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<String>> deleteAccount(
            Authentication authentication,
            @RequestParam(required = false) String email) {
        String targetEmail = (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser"))
                ? authentication.getName()
                : email;
        if (targetEmail == null || targetEmail.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Authentication required"));
        }
        authService.deleteAccount(targetEmail);
        return ResponseEntity.ok(ApiResponse.success("Account deleted successfully", "Account has been deleted"));
    }
}
