package com.example.keycloakqrlogin.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.keycloakqrlogin.R;
import com.example.keycloakqrlogin.services.KeycloakAuthService;
import com.example.keycloakqrlogin.services.TokenManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";

    private TextInputLayout tilUsername, tilPassword;
    private EditText etUsername, etPassword;
    private MaterialButton btnLogin, btnQRLogin;
    private TextView tvForgotPassword;
    private View rootView;
    private KeycloakAuthService authService;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Hide the support action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeComponents();
        setupClickListeners();
        checkExistingToken();
    }

    private void initializeComponents() {
        rootView = findViewById(android.R.id.content);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnQRLogin = findViewById(R.id.btnQRLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        authService = KeycloakAuthService.getInstance(this);
        tokenManager = TokenManager.getInstance(this);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());
        btnQRLogin.setOnClickListener(v -> startQRCodeScanner());
        
        tvForgotPassword.setOnClickListener(v -> handleForgotPassword());
        
        //  focus change listeners for input validation
        etUsername.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validateUsername();
            }
        });
        
        etPassword.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validatePassword();
            }
        });
    }

    private boolean validateUsername() {
        String username = etUsername.getText().toString().trim();
        if (username.isEmpty()) {
            tilUsername.setError("Username cannot be empty");
            return false;
        } else {
            tilUsername.setError(null);
            return true;
        }
    }

    private boolean validatePassword() {
        String password = etPassword.getText().toString().trim();
        if (password.isEmpty()) {
            tilPassword.setError("Password cannot be empty");
            return false;
        } else {
            tilPassword.setError(null);
            return true;
        }
    }

    private void handleForgotPassword() {
        //  snackbar with forgot password message
        Snackbar snackbar = Snackbar.make(
            rootView,
            "Password reset functionality will be implemented soon.",
            Snackbar.LENGTH_LONG
        );
        snackbar.setAction("OK", v -> snackbar.dismiss());
        snackbar.setActionTextColor(ContextCompat.getColor(this, R.color.accent_color));
        snackbar.show();
    }

    private void checkExistingToken() {
        if (tokenManager.isTokenValid()) {
            Log.d(TAG, "Valid token found, redirecting to dashboard");
            navigateToDashboard();
        } else {
            Log.d(TAG, "No valid token found");
            TokenManager.TokenInfo tokenInfo = tokenManager.getTokenInfo();
            Log.d(TAG, "Token info: " + tokenInfo.toString());
        }
    }

    private void attemptLogin() {
        if (!validateUsername() || !validatePassword()) {
            shakeError();
            return;
        }

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Show loading state
        showLoading(true);

        Log.d(TAG, "Attempting login for user: " + username);

        authService.login(username, password, new KeycloakAuthService.AuthCallback() {
            @Override
            public void onSuccess(String accessToken, String refreshToken, long expiresIn) {
                runOnUiThread(() -> {
                    showLoading(false);

                    Log.d(TAG, "Login successful");
                    showSuccessMessage();

                    // Navigate to dashboard with a slight delay for better UX
                    rootView.postDelayed(() -> navigateToDashboard(), 800);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);

                    Log.e(TAG, "Login failed: " + error);
                    showErrorMessage(error);
                });
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            btnLogin.setText(R.string.logging_in);
            btnLogin.setEnabled(false);
            btnQRLogin.setEnabled(false);
            tvForgotPassword.setEnabled(false);
            tilUsername.setEnabled(false);
            tilPassword.setEnabled(false);
        } else {
            btnLogin.setText(R.string.login_button);
            btnLogin.setEnabled(true);
            btnQRLogin.setEnabled(true);
            tvForgotPassword.setEnabled(true);
            tilUsername.setEnabled(true);
            tilPassword.setEnabled(true);
        }
    }

    private void showSuccessMessage() {
        Snackbar.make(rootView, R.string.login_successful, Snackbar.LENGTH_SHORT)
                .setBackgroundTint(ContextCompat.getColor(this, R.color.success_color))
                .show();
    }

    private void showErrorMessage(String error) {
        Snackbar.make(rootView, getString(R.string.login_failed, error), Snackbar.LENGTH_LONG)
                .setBackgroundTint(ContextCompat.getColor(this, R.color.error_color))
                .setTextColor(ContextCompat.getColor(this, R.color.white))
                .show();
        
        shakeError();
    }

    private void shakeError() {
        Animation shake = new AlphaAnimation(0.6f, 1.0f);
        shake.setDuration(300);
        rootView.startAnimation(shake);
    }

    private void startQRCodeScanner() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.setPrompt(getString(R.string.qr_scan_prompt));
        integrator.setCameraId(0);
        integrator.setBeepEnabled(true);
        integrator.setBarcodeImageEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null && result.getContents() != null) {
            String qrContent = result.getContents();
            Log.d(TAG, "QR Code scanned: " + qrContent);
            handleQRResult(qrContent);
        } else {
            Log.d(TAG, "QR Code scanning cancelled");
            Snackbar.make(rootView, R.string.qr_scan_cancelled, Snackbar.LENGTH_SHORT).show();
        }
    }

    private void handleQRResult(String qrContent) {
        // Handle different QR code formats
        if (qrContent.startsWith("keycloak_login:")) {
            // Direct token format
            String token = qrContent.substring("keycloak_login:".length());
            validateQRToken(token);
        } else if (qrContent.startsWith("http")) {
            // URL format - extract parameters
            handleQRURL(qrContent);
        } else {
            // Try to treat as direct token
            validateQRToken(qrContent);
        }
    }

    private void validateQRToken(String token) {
        // For now, treat QR token as a pre-authenticated access token
        // In a real implementation, you would validate this with your backend

        Log.d(TAG, "Validating QR token: " + token.substring(0, Math.min(token.length(), 20)) + "...");

        // Mock validation - in reality, you'd call your backend to validate
        // and exchange the QR token for proper Keycloak tokens

        // For demo purposes, let's assume the QR contains valid token info
        // You should implement proper QR token validation here

        Snackbar.make(rootView, R.string.qr_login_not_implemented, Snackbar.LENGTH_LONG).show();
    }



//    private void handleQRURL(String url) {
//        // Parse URL and extract parameters
//        // Example: https://your-app.com/qr-login?session=abc123&challenge=xyz789
//
//        Log.d(TAG, "Handling QR URL: " + url);
//
//        // Extract parameters and call backend for validation
//        // This is where you'd implement the QR login flow
//
//        Snackbar.make(rootView, R.string.qr_url_login_not_implemented, Snackbar.LENGTH_LONG).show();
//    }


    private void handleQRURL(String url) {
        Log.d(TAG, "Handling QR URL: " + url);

        Uri uri = Uri.parse(url);
        String code = uri.getQueryParameter("code");
        String codeVerifier = uri.getQueryParameter("code_verifier");
        String redirectUri = uri.getQueryParameter("redirect_uri");

        if (code == null || codeVerifier == null || redirectUri == null) {
            Log.e(TAG, "Missing parameters in QR URL");
            Snackbar.make(rootView, "Invalid QR login URL", Snackbar.LENGTH_LONG).show();
            return;
        }

        showLoading(true);

        authService.exchangeCodeForToken(code, codeVerifier, redirectUri, new KeycloakAuthService.AuthCallback() {
            @Override
            public void onSuccess(String accessToken, String refreshToken, long expiresIn) {
                Log.d(TAG, "QR URL token exchange successful");
                runOnUiThread(() -> {
                    showLoading(false);
                    Snackbar.make(rootView, "QR Login successful", Snackbar.LENGTH_SHORT).show();
                    navigateToDashboard();
                });
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "QR URL token exchange failed: " + error);
                runOnUiThread(() -> {
                    showLoading(false);
                    showErrorMessage("QR Login failed: " + error);
                });
            }
        });
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Check if token is still valid when returning to login screen
        if (tokenManager.isTokenValid()) {
            Log.d(TAG, "Token still valid, redirecting to dashboard");
            navigateToDashboard();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Log token status for debugging
        TokenManager.TokenInfo tokenInfo = tokenManager.getTokenInfo();
        Log.d(TAG, "LoginActivity destroyed. Token info: " + tokenInfo.toString());
    }
}