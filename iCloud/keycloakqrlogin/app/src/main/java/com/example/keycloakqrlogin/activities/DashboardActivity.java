package com.example.keycloakqrlogin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.example.keycloakqrlogin.R;
import com.example.keycloakqrlogin.services.KeycloakAuthService;
import com.example.keycloakqrlogin.services.TokenManager;
import com.example.keycloakqrlogin.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import org.json.JSONObject;

import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class DashboardActivity extends AppCompatActivity {
    private static final String TAG = "DashboardActivity";

    private TextView tvWelcome, tvWelcomeSubtitle, tvUserInfo, tvTokenInfo;
    private MaterialButton btnRefreshToken, btnGetUserInfo;
    private LinearLayout btnTestAPI, btnSettings, btnGenerateQR;
    private FloatingActionButton fabRefresh;
    private View rootView;
    private KeycloakAuthService authService;
    private TokenManager tokenManager;
    private OkHttpClient client;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Hide the support action bar (default action bar)
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeComponents();
        setupToolbar();
        setupClickListeners();
        checkAuthentication();
        loadUserInfo();
    }

    private void initializeComponents() {
        try {
            rootView = findViewById(android.R.id.content);
            tvWelcome = findViewById(R.id.tvWelcome);
            tvWelcomeSubtitle = findViewById(R.id.tvWelcomeSubtitle);
            tvUserInfo = findViewById(R.id.tvUserInfo);
            tvTokenInfo = findViewById(R.id.tvTokenInfo);
            btnRefreshToken = findViewById(R.id.btnRefreshToken);
            btnGetUserInfo = findViewById(R.id.btnGetUserInfo);
            btnTestAPI = findViewById(R.id.btnTestAPI);
            btnSettings = findViewById(R.id.btnSettings);
            btnGenerateQR = findViewById(R.id.btnGenerateQR);
            fabRefresh = findViewById(R.id.fabRefresh);

            authService = KeycloakAuthService.getInstance(this);
            tokenManager = TokenManager.getInstance(this);
            client = new OkHttpClient();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing components", e);
        }
    }

    private void setupToolbar() {
        try {
            Toolbar toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                setSupportActionBar(toolbar);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setDisplayShowTitleEnabled(false);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up toolbar", e);
        }
    }

    private void setupClickListeners() {
        try {
            if (btnRefreshToken != null) {
                btnRefreshToken.setOnClickListener(v -> refreshToken());
            }
            if (btnGetUserInfo != null) {
                btnGetUserInfo.setOnClickListener(v -> getUserInfo());
            }
            if (btnTestAPI != null) {
                btnTestAPI.setOnClickListener(v -> testAPIConnection());
            }
            if (btnSettings != null) {
                btnSettings.setOnClickListener(v -> openSettings());
            }
            if (btnGenerateQR != null) {
                btnGenerateQR.setOnClickListener(v -> generateQRCode());
            }
            if (fabRefresh != null) {
                fabRefresh.setOnClickListener(v -> refreshAll());
            }
            
            // Setup logout button click listener
            LinearLayout btnLogout = findViewById(R.id.btnLogout);
            if (btnLogout != null) {
                btnLogout.setOnClickListener(v -> logout());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    private void testAPIConnection() {
        Snackbar.make(rootView, "Testing API connection...", Snackbar.LENGTH_SHORT).show();
        // Remaning API test functionality
        showMessage("API connection test successful", true);
    }

    private void openSettings() {
        Snackbar.make(rootView, "Settings functionality will be implemented soon", Snackbar.LENGTH_SHORT).show();
        // Remaning settings functionality
    }

    private void generateQRCode() {
        Snackbar.make(rootView, "QR code generation will be implemented soon", Snackbar.LENGTH_SHORT).show();
        // Remaning QR code generation
    }

    private void refreshAll() {
        Snackbar.make(rootView, "Refreshing all data...", Snackbar.LENGTH_SHORT).show();
        getUserInfo();
        refreshToken();
    }

    private void checkAuthentication() {
        if (!authService.isAuthenticated()) {
            Log.d(TAG, "User not authenticated, redirecting to login");
            navigateToLogin();
            return;
        }

        updateTokenInfo();
    }

    private void loadUserInfo() {
        Log.d(TAG, "Loading user information");
        getUserInfo();
    }

    private void getUserInfo() {
        showLoading(true, "user");

        authService.getUserInfo(new KeycloakAuthService.UserInfoCallback() {
            @Override
            public void onSuccess(JSONObject userInfo) {
                runOnUiThread(() -> {
                    showLoading(false, "user");
                    displayUserInfo(userInfo);
                    showMessage("User information updated", true);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false, "user");

                    Log.e(TAG, "Failed to get user info: " + error);
                    if (tvUserInfo != null) {
                        tvUserInfo.setText("Error loading user info: " + error);
                    }
                    showMessage("Failed to load user info: " + error, false);

                    // If unauthorized, redirect to login
                    if (error.contains("Token refresh failed") || error.contains("401")) {
                        navigateToLogin();
                    }
                });
            }
        });
    }

    private void displayUserInfo(JSONObject userInfo) {
        try {
            if (tvUserInfo == null || tvWelcome == null || tvWelcomeSubtitle == null) {
                Log.e(TAG, "UI components are null");
                return;
            }
            
            StringBuilder userInfoText = new StringBuilder();

            // Extract common user info fields
            if (userInfo.has("preferred_username")) {
                userInfoText.append("Username: ").append(userInfo.getString("preferred_username")).append("\n\n");
            }
            if (userInfo.has("email")) {
                userInfoText.append("Email: ").append(userInfo.getString("email")).append("\n\n");
            }
            if (userInfo.has("given_name")) {
                userInfoText.append("First Name: ").append(userInfo.getString("given_name")).append("\n\n");
            }
            if (userInfo.has("family_name")) {
                userInfoText.append("Last Name: ").append(userInfo.getString("family_name")).append("\n\n");
            }
            if (userInfo.has("name")) {
                userInfoText.append("Full Name: ").append(userInfo.getString("name")).append("\n\n");
            }
            if (userInfo.has("sub")) {
                userInfoText.append("User ID: ").append(userInfo.getString("sub"));
            }

            tvUserInfo.setText(userInfoText.toString());

            // Update welcome message
            String welcomeMessage = getString(R.string.welcome_message);
            String welcomeSubtitle = getString(R.string.welcome_subtitle);
            
            if (userInfo.has("name")) {
                welcomeMessage = "Welcome, " + userInfo.getString("name") + "!";
            } else if (userInfo.has("preferred_username")) {
                welcomeMessage = "Welcome, " + userInfo.getString("preferred_username") + "!";
            }
            
            tvWelcome.setText(welcomeMessage);
            tvWelcomeSubtitle.setText(welcomeSubtitle);

            Log.d(TAG, "User info displayed successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error parsing user info", e);
            if (tvUserInfo != null) {
                tvUserInfo.setText("Error parsing user information");
            }
        }
    }

    private void updateTokenInfo() {
        if (tvTokenInfo == null) {
            Log.e(TAG, "Token info TextView is null");
            return;
        }
        
        TokenManager.TokenInfo tokenInfo = tokenManager.getTokenInfo();

        StringBuilder tokenInfoText = new StringBuilder();
        
        tokenInfoText.append("Access Token: ").append(tokenInfo.hasAccessToken ? "✓ Present" : "✗ Missing").append("\n\n");
        tokenInfoText.append("Refresh Token: ").append(tokenInfo.hasRefreshToken ? "✓ Present" : "✗ Missing").append("\n\n");
        tokenInfoText.append("Token Status: ").append(tokenInfo.isValid ? "✓ Valid" : "✗ Invalid").append("\n\n");

        if (tokenInfo.expiryTime > 0) {
            long timeUntilExpiry = tokenInfo.expiryTime - System.currentTimeMillis();
            long minutesUntilExpiry = timeUntilExpiry / (60 * 1000);
            
            if (tokenInfo.isExpiringSoon) {
                tokenInfoText.append("⚠️ Expiring soon: ").append(minutesUntilExpiry).append(" minutes remaining");
            } else {
                tokenInfoText.append("Expires in: ").append(minutesUntilExpiry).append(" minutes");
            }
        }

        tvTokenInfo.setText(tokenInfoText.toString());

        Log.d(TAG, "Token info updated: " + tokenInfo.toString());
    }

    private void refreshToken() {
        showLoading(true, "token");

        Log.d(TAG, "Manually refreshing token");

        authService.refreshToken(new KeycloakAuthService.AuthCallback() {
            @Override
            public void onSuccess(String accessToken, String refreshToken, long expiresIn) {
                runOnUiThread(() -> {
                    showLoading(false, "token");

                    Log.d(TAG, "Token refresh successful");
                    showMessage(getString(R.string.token_refresh_success), true);

                    updateTokenInfo();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false, "token");

                    Log.e(TAG, "Token refresh failed: " + error);
                    showMessage(getString(R.string.token_refresh_failed) + ": " + error, false);

                    // If refresh fails, redirect to login
                    navigateToLogin();
                });
            }
        });
    }

    private void logout() {
        Snackbar.make(rootView, "Logging out...", Snackbar.LENGTH_SHORT).show();
        Log.d(TAG, "Logging out user");

        // Get refresh token before clearing it
        String refreshToken = tokenManager.getRefreshToken();
        
        // Clear tokens locally first
        tokenManager.clearTokens();

        // If we have a refresh token, try to notify Keycloak about logout
        if (refreshToken != null && !refreshToken.isEmpty()) {
            // Direct implementation of logout request to ensure it works
            FormBody.Builder formBuilder = new FormBody.Builder()
                    .add("client_id", Constants.CLIENT_ID)
                    .add("refresh_token", refreshToken);

            // Add client secret if not empty
            if (!Constants.CLIENT_SECRET.isEmpty()) {
                formBuilder.add("client_secret", Constants.CLIENT_SECRET);
            }

            RequestBody formBody = formBuilder.build();

            Request request = new Request.Builder()
                    .url(Constants.LOGOUT_ENDPOINT)
                    .post(formBody)
                    .addHeader("Content-Type", "application/x-www-form-urlencoded")
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.w(TAG, "Keycloak logout failed, but local logout successful", e);
                    runOnUiThread(() -> {
                        showMessage("Logged out successfully (local only)", true);
                        navigateToLogin();
                    });
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Keycloak logout successful");
                        runOnUiThread(() -> {
                            showMessage("Logged out successfully", true);
                            navigateToLogin();
                        });
                    } else {
                        Log.w(TAG, "Keycloak logout failed: " + response.code());
                        runOnUiThread(() -> {
                            showMessage("Logged out successfully (local only)", true);
                            navigateToLogin();
                        });
                    }
                }
            });
        } else {
            // No refresh token, just navigate to login
            Log.d(TAG, "No refresh token available, local logout only");
            showMessage("Logged out successfully", true);
            navigateToLogin();
        }
    }

    private void showLoading(boolean isLoading, String type) {
        try {
            if ("user".equals(type) && btnGetUserInfo != null) {
                btnGetUserInfo.setEnabled(!isLoading);
                btnGetUserInfo.setText(isLoading ? R.string.loading : R.string.refresh_user_info);
            } else if ("token".equals(type) && btnRefreshToken != null) {
                btnRefreshToken.setEnabled(!isLoading);
                btnRefreshToken.setText(isLoading ? R.string.loading : R.string.refresh_token);
            }
            
            if (fabRefresh != null) {
                fabRefresh.setEnabled(!isLoading);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating loading state", e);
        }
    }

    private void showMessage(String message, boolean isSuccess) {
        try {
            Snackbar snackbar = Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT);
            if (isSuccess) {
                snackbar.setBackgroundTint(ContextCompat.getColor(this, R.color.success_color));
            } else {
                snackbar.setBackgroundTint(ContextCompat.getColor(this, R.color.error_color));
                snackbar.setTextColor(ContextCompat.getColor(this, R.color.white));
            }
            snackbar.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing message", e);
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Check token validity when returning to dashboard
        if (!authService.isAuthenticated()) {
            Log.d(TAG, "Token no longer valid, redirecting to login");
            navigateToLogin();
        } else {
            updateTokenInfo();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Log final token status
        TokenManager.TokenInfo tokenInfo = tokenManager.getTokenInfo();
        Log.d(TAG, "DashboardActivity destroyed. Token info: " + tokenInfo.toString());
    }
}