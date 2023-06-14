package com.ba.fingerprint.data;

public class AppConstants {
    private AppConstants() {
    }

    public static final String VERSION_TEXT = "Version 1.0";
    public static String BASE_URL = "https://jsonplaceholder.typicode.com";

    //for blow 400 retrofit will throw Exception so using an unused code
    public static final int ERROR_CODE = 419;

    private static String token = "";

    public static String getToken() {
        return token;
    }

    public static void setToken(String token) {
        AppConstants.token = token;
    }
}
