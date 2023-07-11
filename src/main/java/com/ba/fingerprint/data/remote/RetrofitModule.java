package com.ba.fingerprint.data.remote;

import com.ba.fingerprint.base.AppConstants;
import com.ba.fingerprint.utils.logger.MyLogger;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.ba.fingerprint.base.AppConstants.BASE_URL;

public class RetrofitModule {
    private static Retrofit retrofit;

    private RetrofitModule() {
    }

    public static Retrofit getRetrofitInstance() {
        if (Objects.isNull(retrofit)) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(getProtectedHeader(getHttpLoggingInterceptor()))
                    .addConverterFactory(GsonConverterFactory.create())
                    .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                    .build();
        }
        return retrofit;
    }

   // Protocol.HTTP_1_1)
    private static OkHttpClient getProtectedHeader(HttpLoggingInterceptor interceptor) {
        Interceptor headerInterceptor = chain -> {
            Request newRequest = chain.request().newBuilder()
                    // .addHeader("Authorization", "Bearer " + AppConstants.getToken())
                    .addHeader("APIAuthorization", "bearer " + AppConstants.getToken())
                    .build();
            return chain.proceed(newRequest);
        };


        return new OkHttpClient.Builder()
                .addInterceptor(headerInterceptor)
                .addInterceptor(interceptor)
                .protocols(Collections.singletonList(Protocol.HTTP_1_1))
                .connectTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .build();
    }

    private static HttpLoggingInterceptor getHttpLoggingInterceptor() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor(message
                -> MyLogger.writeLog(RetrofitModule.class, String.format("OkHttp:\n %s", message)));
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        return interceptor;
    }
}
