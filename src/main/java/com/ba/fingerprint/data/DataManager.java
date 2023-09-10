package com.ba.fingerprint.data;

import com.ba.fingerprint.data.remote.service.ImageMatcher;
import com.ba.fingerprint.model.remote.*;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;

public interface DataManager extends ImageMatcher {

    Observable<Response<Token>> getToken();

    Observable<Response<AttendanceInfoResB>> getAttendanceInfo(TrackBean trackBean);

    Observable<Response<SimpleResponse>> sendAttendanceInfo(AttendanceInfoRB attendanceInfoRB);
}
