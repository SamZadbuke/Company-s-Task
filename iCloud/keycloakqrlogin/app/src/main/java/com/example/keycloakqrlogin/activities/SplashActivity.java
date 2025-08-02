package com.example.keycloakqrlogin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import com.example.keycloakqrlogin.R;
import com.example.keycloakqrlogin.services.KeycloakAuthService;
import com.example.keycloakqrlogin.services.TokenManager;

public class SplashActivity extends AppCompatActivity {
    private static final String TAG = "SplashActivity";
    private static final int SPLASH_DELAY = 2000; // 2 seconds

    private TokenManager tokenManager;
    private KeycloakAuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        tokenManager = TokenManager.getInstance(this);
        authService = KeycloakAuthService.getInstance(this);

        // Show splash screen while checking authentication
        new Handler(Looper.getMainLooper()).postDelayed(this::checkAuthenticationStatus, SPLASH_DELAY);
    }

    private void checkAuthenticationStatus() {
        Log.d(TAG, "Checking authentication status");

        if (tokenManager.isTokenValid()) {
            Log.d(TAG, "Valid token found, navigating to dashboard");
            navigateToDashboard();
        } else if (tokenManager.getRefreshToken() != null) {
            Log.d(TAG, "No valid access token, but refresh token exists. Attempting refresh...");
            attemptTokenRefresh();
        } else {
            Log.d(TAG, "No valid tokens found, navigating to login");
            navigateToLogin();
        }
    }

    private void attemptTokenRefresh() {
        authService.refreshToken(new KeycloakAuthService.AuthCallback() {
            @Override
            public void onSuccess(String accessToken, String refreshToken, long expiresIn) {
                Log.d(TAG, "Token refresh successful, navigating to dashboard");
                navigateToDashboard();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Token refresh failed: " + error);
                tokenManager.clearTokens();
                navigateToLogin();
            }
        });
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(SplashActivity.this, DashboardActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "SplashActivity destroyed");
    }
}