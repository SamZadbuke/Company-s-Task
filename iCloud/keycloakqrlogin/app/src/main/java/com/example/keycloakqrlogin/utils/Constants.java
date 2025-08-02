package com.example.keycloakqrlogin.utils;
public class Constants {

    // If we using a physical device, use our computer's IP address
    public static final String KEYCLOAK_SERVER_URL = "http://192.168.124.113:8080/";
    public static final String REALM = "icloud";
    public static final String CLIENT_ID = "android-app";
    public static final String CLIENT_SECRET = ""; // Add our client secret if  configured one
    public static final String SCOPE = "openid profile email"; // Required scopes


    // Redirect URLs
    public static final String REDIRECT_URI = "http://localhost:8080/callback";
    public static final String POST_LOGOUT_REDIRECT_URI = "http://localhost:8080/logout";

    // Alternative deep link scheme optional
    public static final String DEEP_LINK_SCHEME = "myapp://oauth/callback";

    // Token Storage
    public static final String TOKEN_PREFS = "token_prefs";
    public static final String ACCESS_TOKEN = "access_token";
    public static final String REFRESH_TOKEN = "refresh_token";
    public static final String TOKEN_EXPIRY = "token_expiry";

    // QR Code
    public static final String QR_LOGIN_PREFIX = "keycloak_login:";

    // Request Codes
    public static final int QR_SCAN_REQUEST = 1001;
    public static final String TOKEN_ENDPOINT = KEYCLOAK_SERVER_URL + "/realms/" + REALM + "/protocol/openid-connect/token";
    public static final String USERINFO_ENDPOINT = KEYCLOAK_SERVER_URL + "/realms/" + REALM + "/protocol/openid-connect/userinfo";
    public static final String LOGOUT_ENDPOINT = KEYCLOAK_SERVER_URL + "/realms/" + REALM + "/protocol/openid-connect/logout";

    public static final String AUTHORIZATION_ENDPOINT = KEYCLOAK_SERVER_URL + "/realms/" + REALM  + "/protocol/openid-connect/auth";
}
