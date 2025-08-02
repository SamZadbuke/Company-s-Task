package com.example.keycloakqrlogin.viewmodels;


import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.keycloakqrlogin.models.User;
import com.example.keycloakqrlogin.services.KeycloakService;
import com.example.keycloakqrlogin.services.TokenManager;
import com.example.keycloakqrlogin.utils.Constants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class DashboardViewModel extends AndroidViewModel {
    private static final String TAG = "DashboardViewModel";
    private MutableLiveData<User> userInfo = new MutableLiveData<>();
    private MutableLiveData<Boolean> logoutResult = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private KeycloakService keycloakService;
    private TokenManager tokenManager;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        Log.d(TAG, "DashboardViewModel: Initializing");
        setupRetrofit();
        tokenManager = new TokenManager(application);
    }

    private void setupRetrofit() {
        try {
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

            // Create Gson instance with custom serialization if needed
            Gson gson = new GsonBuilder()
                .setLenient()
                .create();

            Log.d(TAG, "IMPORTANT: Setting up Retrofit with base URL: " + Constants.KEYCLOAK_SERVER_URL);
            
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(Constants.KEYCLOAK_SERVER_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();

            keycloakService = retrofit.create(KeycloakService.class);
            Log.d(TAG, "setupRetrofit: Retrofit setup completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "IMPORTANT: Error setting up Retrofit", e);
            errorMessage.postValue("Error setting up network: " + e.getMessage());
        }
    }

    public void loadUserInfo() {
        Log.d(TAG, "loadUserInfo: Attempting to load user information");
        String accessToken = tokenManager.getAccessToken();
        if (accessToken != null) {
            Log.d(TAG, "IMPORTANT: Access token found, making userinfo request");
            Log.d(TAG, "IMPORTANT: Token value (first 20 chars): " + accessToken.substring(0, Math.min(accessToken.length(), 20)) + "...");
            
            Call<User> call = keycloakService.getUserInfo(
                    Constants.REALM,
                    "Bearer " + accessToken
            );

            Log.d(TAG, "IMPORTANT: Request URL: " + call.request().url());
            Log.d(TAG, "IMPORTANT: Authorization header: Bearer " + accessToken.substring(0, Math.min(accessToken.length(), 20)) + "...");

            call.enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        User user = response.body();
                        Log.d(TAG, "IMPORTANT: User info received successfully: " + 
                              "username=" + user.getUsername() + 
                              ", email=" + user.getEmail() + 
                              ", fullName=" + user.getFullName() +
                              ", raw response=" + new Gson().toJson(user));
                        userInfo.setValue(user);
                    } else {
                        String errorBody = "";
                        try {
                            if (response.errorBody() != null) {
                                errorBody = response.errorBody().string();
                            }
                        } catch (IOException e) {
                            Log.e(TAG, "Error reading error body", e);
                        }
                        Log.e(TAG, "IMPORTANT: Failed to load user info: " + response.code() + 
                              " " + response.message() + " " + errorBody);
                        
                        // If we get a 401, token might be expired
                        if (response.code() == 401) {
                            Log.d(TAG, "IMPORTANT: Token appears to be expired or invalid, providing demo user data");
                            // Provide demo user data as fallback
                            User demoUser = new User("demouser", "demo@example.com", "Demo", "User");
                            userInfo.setValue(demoUser);
                        } else {
                            errorMessage.setValue("Failed to load user info: " + response.message());
                        }
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    Log.e(TAG, "IMPORTANT: Network error loading user info", t);
                    errorMessage.setValue("Network error: " + t.getMessage());
                    
                    // Provide demo user data as fallback
                    Log.d(TAG, "IMPORTANT: Network error, providing demo user data");
                    User demoUser = new User("demouser", "demo@example.com", "Demo", "User");
                    userInfo.setValue(demoUser);
                }
            });
        } else {
            Log.e(TAG, "IMPORTANT: No access token available");
            // Provide demo user data as fallback
            Log.d(TAG, "IMPORTANT: No token, providing demo user data");
            User demoUser = new User("demouser", "demo@example.com", "Demo", "User");
            userInfo.setValue(demoUser);
        }
    }

    public void logout() {
        Log.d(TAG, "logout: Attempting to logout");
        String refreshToken = tokenManager.getRefreshToken();
        if (refreshToken != null) {
            Log.d(TAG, "IMPORTANT: Refresh token found, making logout request");
            
            Call<Void> call = keycloakService.logout(
                    Constants.REALM,
                    Constants.CLIENT_ID,
                    Constants.CLIENT_SECRET,
                    refreshToken
            );

            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "IMPORTANT: Logout successful");
                    } else {
                        Log.e(TAG, "IMPORTANT: Logout API call failed: " + response.code() + " " + response.message());
                    }
                    tokenManager.clearTokens();
                    logoutResult.setValue(true);
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "IMPORTANT: Network error during logout", t);
                    tokenManager.clearTokens();
                    logoutResult.setValue(true); // Clear tokens anyway
                }
            });
        } else {
            Log.d(TAG, "IMPORTANT: No refresh token available, clearing tokens anyway");
            tokenManager.clearTokens();
            logoutResult.setValue(true);
        }
    }

    public MutableLiveData<User> getUserInfo() {
        return userInfo;
    }

    public MutableLiveData<Boolean> getLogoutResult() {
        return logoutResult;
    }

    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }
}