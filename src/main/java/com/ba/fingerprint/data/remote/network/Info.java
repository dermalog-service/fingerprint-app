package com.ba.fingerprint.data.remote.network;

import com.ba.fingerprint.model.User;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface Info {
    @GET("/todos/{id}")
    Flowable<Response<User>> getUser(@Path("id") int userId);

    @GET("/todos/{id}")
    Observable<Response<User>> getUserSimple(@Path("id") int userId);
}
