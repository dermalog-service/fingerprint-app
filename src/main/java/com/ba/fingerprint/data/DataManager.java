package com.ba.fingerprint.data;

import com.ba.fingerprint.model.User;
import com.ba.fingerprint.model.remote.AttendenceInfoResponseBody;
import com.ba.fingerprint.model.remote.Token;
import com.ba.fingerprint.model.remote.TrackBean;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;

public interface DataManager {
    Flowable<Response<User>> getUser(int userId);

    Observable<Response<User>> getUserSimple(int userId);

    Observable<Response<Token>> getToken();
    Observable<Response<AttendenceInfoResponseBody>> getAttendanceInfo(TrackBean trackBean);
}
