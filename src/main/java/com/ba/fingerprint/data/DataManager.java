package com.ba.fingerprint.data;

import com.ba.fingerprint.model.User;
import com.ba.fingerprint.model.remote.*;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.http.Body;

public interface DataManager {
    Flowable<Response<User>> getUser(int userId);

    Observable<Response<User>> getUserSimple(int userId);

    Observable<Response<Token>> getToken();

    Observable<Response<AttendanceInfoResB>> getAttendanceInfo(TrackBean trackBean);

    Observable<Response<SimpleResponse>> sendAttendanceInfo(AttendanceInfoRB attendanceInfoRB);
}
