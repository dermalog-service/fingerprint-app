package com.ba.fingerprint.data.remote.network;

import com.ba.fingerprint.model.remote.*;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface Info {

  //  @Headers("Content-Type: application/x-www-form-urlencoded")
    @FormUrlEncoded
    @POST("api/getToken")
    Observable<Response<Token>> getToken( @Field("username") String username,
                                          @Field("password") String password,
                                          @Field("clientid") String clientId);

    @POST("api/get-attandance-info")
    Observable<Response<AttendanceInfoResB>> getAttendanceInfo(@Body TrackBean trackBean);


    @POST("api/get-response-attandance-info")
    Observable<Response<SimpleResponse>> sendAttendanceInfo(@Body AttendanceInfoRB attendanceInfoRB);
}
