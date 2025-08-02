package com.example.keycloakqrlogin.services;


import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.example.keycloakqrlogin.utils.Constants;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class TokenManager {
//    "TokenManager": The value assigned to TAG. Typically, it represents the name of the class where it’s declared.
//    This helps developers filter and track log output specific to the TokenManager class in Android’s Logcat.
    private static final String TAG = "TokenManager";
    private static final String ENCRYPTED_PREFS_NAME = "secure_token_prefs";
    private static TokenManager instance;
    private SharedPreferences encryptedSharedPreferences;
    private Context context;

    public TokenManager(Context context) {
        this.context = context.getApplicationContext();
        initializeEncryptedPreferences();
    }

    public static synchronized TokenManager getInstance(Context context) {
        if (instance == null) {
            instance = new TokenManager(context);
        }
        return instance;
    }

    private void initializeEncryptedPreferences() {
        try {
            // Create or retrieve master key for encryption
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            // Create encrypted shared preferences
            encryptedSharedPreferences = EncryptedSharedPreferences.create(
                    context,
                    ENCRYPTED_PREFS_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );

            Log.d(TAG, "Encrypted SharedPreferences initialized successfully");
        } catch (GeneralSecurityException | IOException e) {
            Log.e(TAG, "Failed to initialize encrypted preferences", e);
            // Fallback to regular SharedPreferences (not recommended for production)
            encryptedSharedPreferences = context.getSharedPreferences(
                    ENCRYPTED_PREFS_NAME, Context.MODE_PRIVATE
            );
        }
    }

    /**
     * Save authentication tokens securely
     */
    public void saveTokens(String accessToken, String refreshToken, long expiresIn) {
        try {
            long expiryTime = System.currentTimeMillis() + (expiresIn * 1000);

            SharedPreferences.Editor editor = encryptedSharedPreferences.edit();
            editor.putString(Constants.ACCESS_TOKEN, accessToken);
            editor.putString(Constants.REFRESH_TOKEN, refreshToken);
            editor.putLong(Constants.TOKEN_EXPIRY, expiryTime);
            editor.putLong("token_saved_time", System.currentTimeMillis());
            editor.apply();

            Log.d(TAG, "Tokens saved successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error saving tokens", e);
        }
    }

    /**
     * Get stored access token
     */
    public String getAccessToken() {
        try {
            return encryptedSharedPreferences.getString(Constants.ACCESS_TOKEN, null);
        } catch (Exception e) {
            Log.e(TAG, "Error retrieving access token", e);
            return null;
        }
    }

    /**
     * Get stored refresh token
     */
    public String getRefreshToken() {
        try {
            return encryptedSharedPreferences.getString(Constants.REFRESH_TOKEN, null);
        } catch (Exception e) {
            Log.e(TAG, "Error retrieving refresh token", e);
            return null;
        }
    }

    /**
     * Get token expiry time
     */
    public long getTokenExpiry() {
        try {
            return encryptedSharedPreferences.getLong(Constants.TOKEN_EXPIRY, 0);
        } catch (Exception e) {
            Log.e(TAG, "Error retrieving token expiry", e);
            return 0;
        }
    }

    /**
     * Check if access token is valid and not expired
     */
    public boolean isTokenValid() {
        try {
            String accessToken = getAccessToken();
            long expiryTime = getTokenExpiry();
            long currentTime = System.currentTimeMillis();

            boolean hasToken = accessToken != null && !accessToken.isEmpty();
            boolean notExpired = expiryTime > currentTime;

            Log.d(TAG, "Token validation - Has token: " + hasToken +
                    ", Not expired: " + notExpired +
                    ", Time until expiry: " + (expiryTime - currentTime) / 1000 + "s");

            return hasToken && notExpired;
        } catch (Exception e) {
            Log.e(TAG, "Error validating token", e);
            return false;
        }
    }

    /**
     * Check if token will expire soon (within 5 minutes)
     */
    public boolean isTokenExpiringSoon() {
        try {
            long expiryTime = getTokenExpiry();
            long currentTime = System.currentTimeMillis();
            long fiveMinutes = 5 * 60 * 1000; // 5 minutes in milliseconds

            return (expiryTime - currentTime) < fiveMinutes;
        } catch (Exception e) {
            Log.e(TAG, "Error checking token expiry", e);
            return true; // Assume expiring soon if error
        }
    }

    /**
     * Clear all stored tokens (logout)
     */
    public void clearTokens() {
        try {
            SharedPreferences.Editor editor = encryptedSharedPreferences.edit();
            editor.remove(Constants.ACCESS_TOKEN);
            editor.remove(Constants.REFRESH_TOKEN);
            editor.remove(Constants.TOKEN_EXPIRY);
            editor.remove("token_saved_time");
            editor.apply();

            Log.d(TAG, "Tokens cleared successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error clearing tokens", e);
        }
    }

    /**
     * Get token information for debugging
     */
    public TokenInfo getTokenInfo() {
        try {
            String accessToken = getAccessToken();
            String refreshToken = getRefreshToken();
            long expiryTime = getTokenExpiry();
            long savedTime = encryptedSharedPreferences.getLong("token_saved_time", 0);

            return new TokenInfo(
                    accessToken != null,
                    refreshToken != null,
                    expiryTime,
                    savedTime,
                    isTokenValid(),
                    isTokenExpiringSoon()
            );
        } catch (Exception e) {
            Log.e(TAG, "Error getting token info", e);
            return new TokenInfo(false, false, 0, 0, false, true);
        }
    }

    /**
     * Token information class for debugging
     */
    public static class TokenInfo {
        public final boolean hasAccessToken;
        public final boolean hasRefreshToken;
        public final long expiryTime;
        public final long savedTime;
        public final boolean isValid;
        public final boolean isExpiringSoon;

        public TokenInfo(boolean hasAccessToken, boolean hasRefreshToken,
                         long expiryTime, long savedTime, boolean isValid, boolean isExpiringSoon) {
            this.hasAccessToken = hasAccessToken;
            this.hasRefreshToken = hasRefreshToken;
            this.expiryTime = expiryTime;
            this.savedTime = savedTime;
            this.isValid = isValid;
            this.isExpiringSoon = isExpiringSoon;
        }

        @Override
        public String toString() {
            return "TokenInfo{" +
                    "hasAccessToken=" + hasAccessToken +
                    ", hasRefreshToken=" + hasRefreshToken +
                    ", expiryTime=" + expiryTime +
                    ", savedTime=" + savedTime +
                    ", isValid=" + isValid +
                    ", isExpiringSoon=" + isExpiringSoon +
                    '}';
        }
    }
}