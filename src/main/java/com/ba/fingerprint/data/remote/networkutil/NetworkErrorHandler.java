package com.ba.fingerprint.data.remote.networkutil;

import com.ba.fingerprint.base.AppConstants;
import okhttp3.ResponseBody;
import retrofit2.Response;

import java.net.UnknownHostException;


public class NetworkErrorHandler {
    private static String getErrorMessage(Throwable throwable, String message) {
        if (throwable instanceof java.net.SocketTimeoutException || throwable instanceof java.net.ConnectException) {
            return "Could not connect to the server..";
        }
        if(throwable instanceof UnknownHostException){
            return "Please check your internet connection..";
        }
        return message;
    }

    private static void logThrowable(Throwable throwable) {
        if (throwable instanceof java.net.SocketTimeoutException || throwable instanceof java.net.ConnectException || throwable instanceof UnknownHostException) {
            return;
        }
        System.out.println(NetworkErrorHandler.class.getSimpleName() +" ::  "+throwable);
    }

    public static Response handleThrowable(Throwable throwable, String message) {
        logThrowable(throwable);
        return Response.error(AppConstants.ERROR_CODE
                , ResponseBody.create(null
                        , NetworkErrorHandler.getErrorMessage(throwable, message)));
    }

    public static void logUnsuccessfulResponse(Response response) throws Throwable {
        String errorString = response.errorBody().string();
        int statusCode = response.code();
        System.out.println(String.format("Statuscode: %s Error: '%s'", statusCode, errorString));
    }
}
