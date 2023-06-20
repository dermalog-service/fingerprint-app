package com.ba.fingerprint.data;

import com.ba.fingerprint.data.remote.service.InfoService;
import com.ba.fingerprint.model.User;
import com.ba.fingerprint.model.remote.AttendenceInfoResponseBody;
import com.ba.fingerprint.model.remote.Token;
import com.ba.fingerprint.model.remote.TrackBean;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;

import java.util.Objects;

public class DataManagerFactory implements DataManager{
    private static InfoService infoService;

    private static DataManagerFactory factory;


    private DataManagerFactory() {
       init();
    }
    private void init(){
        if (Objects.isNull(infoService)) {
            infoService = new InfoService();
        }
    }
    public static DataManager create(){
        if(Objects.isNull(factory)){
            factory = new DataManagerFactory();
        }
        return factory;
    }

    @Override
    public Flowable<Response<User>> getUser(int userId) {
        return infoService.getUser(userId);
    }

    @Override
    public Observable<Response<User>> getUserSimple(int userId) {
        return infoService.getUserSimple(userId);
    }

    @Override
    public Observable<Response<Token>> getToken() {
        return infoService.getToken(AppConstants.USER_NAME,AppConstants.PASSWORD,AppConstants.CLIENT_ID);
    }

    @Override
    public Observable<Response<AttendenceInfoResponseBody>> getAttendanceInfo(TrackBean trackBean) {
        return infoService.getAttendanceInfo(trackBean);
    }
}
