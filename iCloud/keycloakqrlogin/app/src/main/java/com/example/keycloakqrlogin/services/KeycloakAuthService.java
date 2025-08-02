package com.example.keycloakqrlogin.services;

import android.content.Context;
import android.util.Log;
import com.example.keycloakqrlogin.utils.Constants;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import okhttp3.*;

public class KeycloakAuthService {
    private static final String TAG = "KeycloakAuthService";
    private static KeycloakAuthService instance;

    // Required scopes for OpenID Connect
    private static final String REQUIRED_SCOPES = "openid profile email";

    private final OkHttpClient client;
    private final TokenManager tokenManager;
    private final Context context;

    private KeycloakAuthService(Context context) {
        this.context = context.getApplicationContext();
        this.tokenManager = TokenManager.getInstance(context);
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    public static synchronized KeycloakAuthService getInstance(Context context) {
        if (instance == null) {
            instance = new KeycloakAuthService(context);
        }
        return instance;
    }

    /**
     * Login with username and password (Resource Owner Password Credentials flow)
     */
    public void login(String username, String password, AuthCallback callback) {
        Log.d(TAG, "Attempting login for user: " + username);

        FormBody.Builder formBuilder = new FormBody.Builder()
                .add("grant_type", "password")
                .add("client_id", Constants.CLIENT_ID)
                .add("username", username)
                .add("password", password)
                .add("scope", REQUIRED_SCOPES);

        // Add client secret if not empty (for confidential clients)
        if (!Constants.CLIENT_SECRET.isEmpty()) {
            formBuilder.add("client_secret", Constants.CLIENT_SECRET);
        }

        RequestBody formBody = formBuilder.build();

        Request request = new Request.Builder()
                .url(Constants.TOKEN_ENDPOINT)
                .post(formBody)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Login request failed", e);
                callback.onError("Network error: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                handleTokenResponse(response, callback);
            }
        });
    }

    /**
     * Exchange authorization code for tokens (Authorization Code flow with PKCE)
     */
    public void exchangeCodeForToken(String authorizationCode, String codeVerifier,
                                     String redirectUri, AuthCallback callback) {
        Log.d(TAG, "Exchanging authorization code for tokens");

        FormBody.Builder formBuilder = new FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("client_id", Constants.CLIENT_ID)
                .add("code", authorizationCode)
                .add("redirect_uri", redirectUri)
                .add("code_verifier", codeVerifier)
                .add("scope", REQUIRED_SCOPES);

        // Add client secret if not empty (for confidential clients)
        if (!Constants.CLIENT_SECRET.isEmpty()) {
            formBuilder.add("client_secret", Constants.CLIENT_SECRET);
        }

        RequestBody formBody = formBuilder.build();

        Request request = new Request.Builder()
                .url(Constants.TOKEN_ENDPOINT)
                .post(formBody)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Token exchange failed", e);
                callback.onError("Network error: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                handleTokenResponse(response, callback);
            }
        });
    }

    /**
     * Build authorization URL to open in browser for OAuth2/OIDC authorization code flow
     */
    public String buildAuthorizationUrl(String codeChallenge, String redirectUri) {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(Constants.AUTHORIZATION_ENDPOINT)
                .newBuilder()
                .addQueryParameter("client_id", Constants.CLIENT_ID)
                .addQueryParameter("redirect_uri", redirectUri)
                .addQueryParameter("scope", REQUIRED_SCOPES)
                .addQueryParameter("response_type", "code")
                .addQueryParameter("code_challenge", codeChallenge)
                .addQueryParameter("code_challenge_method", "S256");

        return urlBuilder.build().toString();
    }

    /**
     * Refresh access token using refresh token
     */
    public void refreshToken(AuthCallback callback) {
        String refreshToken = tokenManager.getRefreshToken();
        if (refreshToken == null || refreshToken.isEmpty()) {
            callback.onError("No refresh token available");
            return;
        }

        Log.d(TAG, "Refreshing access token");

        FormBody.Builder formBuilder = new FormBody.Builder()
                .add("grant_type", "refresh_token")
                .add("client_id", Constants.CLIENT_ID)
                .add("refresh_token", refreshToken)
                .add("scope", REQUIRED_SCOPES);

        // Add client secret if not empty
        if (!Constants.CLIENT_SECRET.isEmpty()) {
            formBuilder.add("client_secret", Constants.CLIENT_SECRET);
        }

        RequestBody formBody = formBuilder.build();

        Request request = new Request.Builder()
                .url(Constants.TOKEN_ENDPOINT)
                .post(formBody)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Token refresh failed", e);
                callback.onError("Token refresh failed: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                handleTokenResponse(response, callback);
            }
        });
    }

    /**
     * Get user information using access token
     */
    public void getUserInfo(UserInfoCallback callback) {
        String accessToken = tokenManager.getAccessToken();
        if (accessToken == null || accessToken.isEmpty()) {
            callback.onError("No access token available");
            return;
        }

        Log.d(TAG, "Fetching user information");

        Request request = new Request.Builder()
                .url(Constants.USERINFO_ENDPOINT)
                .get()
                .addHeader("Authorization", "Bearer " + accessToken)
                .addHeader("Accept", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "User info request failed", e);
                callback.onError("Failed to fetch user info: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();

                if (response.isSuccessful()) {
                    try {
//  - new JSONObject(responseBody): Converts the raw JSON string into a structured JSONObject so you can easily access values using keys.


                                JSONObject userInfo = new JSONObject(responseBody);
                        Log.d(TAG, "User info retrieved successfully");
                        callback.onSuccess(userInfo);
                    } catch (JSONException e) {
                        Log.e(TAG, "Failed to parse user info", e);
                        callback.onError("Failed to parse user info");
                    }
                } else {
                    Log.e(TAG, "User info request failed: " + response.code() + " - " + responseBody);

                    // Handle specific error codes
                    if (response.code() == 401) {
                        // Token might be expired, try to refresh
                        Log.d(TAG, "Token expired, attempting refresh");
                        refreshToken(new AuthCallback() {
                            @Override
                            public void onSuccess(String accessToken, String refreshToken, long expiresIn) {
                                // Retry getting user info with new token
                                getUserInfo(callback);
                            }

                            @Override
                            public void onError(String error) {
                                callback.onError("Token refresh failed: " + error);
                            }
                        });
                    } else if (response.code() == 403) {
                        callback.onError("Insufficient permissions. Token may be missing required scopes.");
                    } else {
                        callback.onError("Failed to fetch user info: " + response.code());
                    }
                }
            }
        });
    }

    /**
     * Logout user and clear tokens
     */
    public void logout(LogoutCallback callback) {
        String refreshToken = tokenManager.getRefreshToken();

        // Clear tokens locally first
        tokenManager.clearTokens();

        if (refreshToken != null && !refreshToken.isEmpty()) {
            // Notify Keycloak about logout
            logoutFromKeycloak(refreshToken, callback);
        } else {
            Log.d(TAG, "Local logout completed");
            callback.onSuccess();
        }
    }

    private void logoutFromKeycloak(String refreshToken, LogoutCallback callback) {
        Log.d(TAG, "Logging out from Keycloak");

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
                callback.onSuccess(); // Still consider logout successful
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Keycloak logout successful");
                } else {
                    Log.w(TAG, "Keycloak logout failed: " + response.code());
                }
                callback.onSuccess(); // Local logout already done
            }
        });
    }

    /**
     * Check if user is currently authenticated
     */
    public boolean isAuthenticated() {
        return tokenManager.isTokenValid();
    }

    /**
     * Get current access token (auto-refresh if needed)
     */
    public void getValidAccessToken(TokenCallback callback) {
        if (tokenManager.isTokenValid() && !tokenManager.isTokenExpiringSoon()) {
            // Token is valid and not expiring soon
            callback.onSuccess(tokenManager.getAccessToken());
        } else if (tokenManager.getRefreshToken() != null) {
            // Try to refresh token
            refreshToken(new AuthCallback() {
                @Override
                public void onSuccess(String accessToken, String refreshToken, long expiresIn) {
                    callback.onSuccess(accessToken);
                }

                @Override
                public void onError(String error) {
                    callback.onError("Token refresh failed: " + error);
                }
            });
        } else {
            callback.onError("No valid token or refresh token available");
        }
    }
//     Validate token by making a request to userinfo endpoint

    public void validateToken(TokenValidationCallback callback) {
        getUserInfo(new UserInfoCallback() {
            @Override
            public void onSuccess(JSONObject userInfo) {
                callback.onValid(userInfo);
            }

            @Override
            public void onError(String error) {
                callback.onInvalid(error);
            }
        });
    }

    private void handleTokenResponse(Response response, AuthCallback callback) throws IOException {
        String responseBody = response.body().string();

        if (response.isSuccessful()) {
            try {
                JSONObject jsonResponse = new JSONObject(responseBody);

                String accessToken = jsonResponse.getString("access_token");
                String refreshToken = jsonResponse.optString("refresh_token", "");
                long expiresIn = jsonResponse.optLong("expires_in", 3600); // Default 1 hour

                // Save tokens securely
                tokenManager.saveTokens(accessToken, refreshToken, expiresIn);

                Log.d(TAG, "Authentication successful, tokens saved");
                callback.onSuccess(accessToken, refreshToken, expiresIn);

            } catch (JSONException e) {
                Log.e(TAG, "Failed to parse token response", e);
                callback.onError("Failed to parse authentication response");
            }
        } else {
            Log.e(TAG, "Authentication failed: " + response.code() + " - " + responseBody);

            try {
                JSONObject errorResponse = new JSONObject(responseBody);
                String errorDescription = errorResponse.optString("error_description", "Authentication failed");
                String error = errorResponse.optString("error", "unknown_error");
                callback.onError(errorDescription);
            } catch (JSONException e) {
                callback.onError("Authentication failed: " + response.code());
            }
        }
    }


    // Callback interfaces
    public interface AuthCallback {
        void onSuccess(String accessToken, String refreshToken, long expiresIn);
        void onError(String error);
    }

    public interface UserInfoCallback {
        void onSuccess(JSONObject userInfo);
        void onError(String error);
    }

    public interface LogoutCallback {
        void onSuccess();
        void onError(String error);
    }

    public interface TokenCallback {
        void onSuccess(String accessToken);
        void onError(String error);
    }

    public interface TokenValidationCallback {
        void onValid(JSONObject userInfo);
        void onInvalid(String error);
    }
}