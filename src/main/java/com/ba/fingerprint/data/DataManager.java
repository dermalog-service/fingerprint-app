package com.ba.fingerprint.data;

import com.ba.fingerprint.model.User;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;

public interface DataManager {
    Flowable<Response<User>> getUser(int userId);

    Observable<Response<User>> getUserSimple(int userId);
}
