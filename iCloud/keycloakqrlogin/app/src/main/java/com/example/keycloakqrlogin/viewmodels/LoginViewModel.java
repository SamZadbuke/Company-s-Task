package com.example.keycloakqrlogin.viewmodels;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.keycloakqrlogin.models.TokenResponse;
import com.example.keycloakqrlogin.services.KeycloakService;
import com.example.keycloakqrlogin.services.TokenManager;
import com.example.keycloakqrlogin.utils.Constants;
import com.example.keycloakqrlogin.utils.NetworkUtils;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class LoginViewModel extends AndroidViewModel {
    private static final String TAG = "LoginViewModel";
    private MutableLiveData<Boolean> loginResult = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private KeycloakService keycloakService;
    private TokenManager tokenManager;

    public LoginViewModel(@NonNull Application application) {
        super(application);
        try {
            setupRetrofit();
            tokenManager = new TokenManager(application);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing LoginViewModel", e);
            errorMessage.postValue("Error initializing: " + e.getMessage());
        }
    }

    private void setupRetrofit() {
        try {
            if (!NetworkUtils.isNetworkAvailable(getApplication())) {
                errorMessage.postValue("No network connection available");
                return;
            }

            // Create logging interceptor for debugging
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(message -> 
                Log.d(TAG, "OkHttp: " + message));
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Create OkHttpClient with logging
            OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

            Log.d(TAG, "IMPORTANT: Setting up Retrofit with base URL: " + Constants.KEYCLOAK_SERVER_URL);
            
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(Constants.KEYCLOAK_SERVER_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            keycloakService = retrofit.create(KeycloakService.class);
            Log.d(TAG, "IMPORTANT: Retrofit setup completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up Retrofit", e);
            errorMessage.postValue("Error setting up network: " + e.getMessage());
        }
    }

    public void login(String username, String password) {
        try {
            if (keycloakService == null) {
                errorMessage.postValue("Network service not initialized");
                loginResult.postValue(false);
                return;
            }

            Log.d(TAG, "IMPORTANT: Attempting login with username: " + username + 
                  ", realm: " + Constants.REALM + 
                  ", clientId: " + Constants.CLIENT_ID + 
                  ", scope: " + Constants.SCOPE);

            Call<TokenResponse> call = keycloakService.login(
                    Constants.REALM,
                    "password",
                    Constants.CLIENT_ID,
                    Constants.CLIENT_SECRET,
                    username,
                    password,
                    Constants.SCOPE
            );

            call.enqueue(new Callback<TokenResponse>() {
                @Override
                public void onResponse(Call<TokenResponse> call, Response<TokenResponse> response) {
                    try {
                        if (response.isSuccessful() && response.body() != null) {
                            TokenResponse tokenResponse = response.body();
                            long expiryTime = System.currentTimeMillis() / 1000 + tokenResponse.getExpiresIn();
                            Log.d(TAG, "IMPORTANT: Login successful, token received with expiry: " + expiryTime);
                            tokenManager.saveTokens(tokenResponse.getAccessToken(), tokenResponse.getRefreshToken(), expiryTime);
                            loginResult.setValue(true);
                        } else {
                            String errorBody = "";
                            try {
                                if (response.errorBody() != null) {
                                    errorBody = response.errorBody().string();
                                }
                            } catch (IOException e) {
                                Log.e(TAG, "Error reading error body", e);
                            }
                            Log.e(TAG, "IMPORTANT: Login failed: " + response.code() + " " + response.message() + " " + errorBody);
                            loginResult.setValue(false);
                            errorMessage.setValue("Login failed: " + response.message() + " (Code: " + response.code() + ")");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error processing response", e);
                        loginResult.setValue(false);
                        errorMessage.setValue("Error processing response: " + e.getMessage());
                    }
                }

                @Override
                public void onFailure(Call<TokenResponse> call, Throwable t) {
                    Log.e(TAG, "Network error during login", t);
                    loginResult.setValue(false);
                    errorMessage.setValue("Network error: " + t.getMessage());
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error during login", e);
            loginResult.setValue(false);
            errorMessage.setValue("Error during login: " + e.getMessage());
        }
    }

    public void loginWithQR(String token) {
        // Simulate QR login - in real implementation, this would validate the QR token
        // and exchange it for access token
        try {
            // For demo purposes, we'll just set a dummy token
            long expiryTime = System.currentTimeMillis() / 1000 + 3600; // 1 hour
            tokenManager.saveTokens("dummy_qr_token", "dummy_refresh_token", expiryTime);
            loginResult.setValue(true);
        } catch (Exception e) {
            Log.e(TAG, "Error during QR login", e);
            loginResult.setValue(false);
            errorMessage.setValue("Error during QR login: " + e.getMessage());
        }
    }

    public MutableLiveData<Boolean> getLoginResult() {
        return loginResult;
    }

    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }
}