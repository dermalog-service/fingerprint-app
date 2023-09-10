package com.ba.fingerprint.data.remote.network;

import com.ba.fingerprint.model.remote.CompareStatus;
import io.reactivex.rxjava3.core.Observable;
import okhttp3.MultipartBody;
import retrofit2.Response;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ImageMatchApi {
    @Multipart
    @POST("api/ai-face-signature/compare_signatures")
    Observable<Response<CompareStatus>> compareSignature(@Part MultipartBody.Part signature1,
                                                         @Part MultipartBody.Part signature2);


    @Multipart
    @POST("api/ai-face-signature/compare_faces")
    Observable<Response<CompareStatus>> compareImage(@Part MultipartBody.Part image1,
                                                         @Part MultipartBody.Part image2);
}
