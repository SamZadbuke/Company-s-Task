package com.example.keycloakqrlogin.services;

import com.example.keycloakqrlogin.models.TokenResponse;
import com.example.keycloakqrlogin.models.User;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface KeycloakService {
    @FormUrlEncoded
    @POST("realms/{realm}/protocol/openid-connect/token")
    Call<TokenResponse> login(
            @Path("realm") String realm,
            @Field("grant_type") String grantType,
            @Field("client_id") String clientId,
            @Field("client_secret") String clientSecret,
            @Field("username") String username,
            @Field("password") String password,
            @Field("scope") String scope
    );

    @FormUrlEncoded
    @POST("realms/{realm}/protocol/openid-connect/token")
    Call<TokenResponse> refreshToken(
            @Path("realm") String realm,
            @Field("grant_type") String grantType,
            @Field("client_id") String clientId,
            @Field("client_secret") String clientSecret,
            @Field("refresh_token") String refreshToken
    );

    @GET("realms/{realm}/protocol/openid-connect/userinfo")
    Call<User> getUserInfo(
            @Path("realm") String realm,
            @Header("Authorization") String authorization
    );

    @FormUrlEncoded
    @POST("realms/{realm}/protocol/openid-connect/logout")
    Call<Void> logout(
            @Path("realm") String realm,
            @Field("client_id") String clientId,
            @Field("client_secret") String clientSecret,
            @Field("refresh_token") String refreshToken
    );
}