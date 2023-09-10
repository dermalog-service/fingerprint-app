package com.ba.fingerprint.base;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class AppConstants {
    private AppConstants() {
    }

    public static final String VERSION_TEXT = "Version 1.1";
    public static final StringProperty versionText = new SimpleStringProperty(AppConstants.VERSION_TEXT);
  //  public static final String BASE_URL = "https://jsonplaceholder.typicode.com";
    private static String BASE_URL = "https://dev-eplotrajuk.oss.net.bd";
    private static String BASE_URL_FOR_IMAGE_MATCH = "https://testapi-k8s.oss.net.bd";

    public static final String USER_NAME = "rajuk_attendance_collection";
    public static final String PASSWORD = "#at@rajuk@collection#";
    public static final String CLIENT_ID = "attendence_collection";

    public static final String BASE64_DATA_TAG = "data:image/bmp;base64,";

    //for blow 400 retrofit will throw Exception so using an unused code
    public static final int ERROR_CODE = 419;

    private static String token = "";

    public static String getToken() {
        return token;
    }

    public static void setToken(String token) {
        AppConstants.token = token;
    }

    public static String getBaseUrl(){
        return BASE_URL;
    }

    public static String getBaseUrlForImageMatch() {
        return BASE_URL_FOR_IMAGE_MATCH;
    }

    public static void setBaseUrl(String baseUrl){
        AppConstants.BASE_URL = baseUrl;
    }

    public static void setBaseUrlForImageMatch(String baseUrlForImageMatch) {
        AppConstants.BASE_URL_FOR_IMAGE_MATCH = baseUrlForImageMatch;
    }
}
