package com.ba.fingerprint.data.remote.service;

import com.ba.fingerprint.data.remote.RetrofitModule;
import com.ba.fingerprint.data.remote.network.Info;
import com.ba.fingerprint.model.User;
import com.ba.fingerprint.model.remote.*;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;

public class InfoService implements Info {
    private Info info;

    public InfoService() {
        info = RetrofitModule.getRetrofitInstance().create(Info.class);
    }

    @Override
    public Flowable<Response<User>> getUser(int userId) {
        return info.getUser(userId);
    }

    @Override
    public Observable<Response<User>> getUserSimple(int userId) {
        return info.getUserSimple(userId);
    }

    @Override
    public Observable<Response<Token>> getToken(String username, String password, String clientId) {
        return info.getToken(username,password,clientId);
    }

    @Override
    public Observable<Response<AttendanceInfoResB>> getAttendanceInfo(TrackBean trackBean) {
        return info.getAttendanceInfo(trackBean);
    }

    @Override
    public Observable<Response<SimpleResponse>> sendAttendanceInfo(AttendanceInfoRB attendanceInfoRB) {
        return info.sendAttendanceInfo(attendanceInfoRB);
    }


}
