package com.ba.fingerprint.data.remote.service;

import com.ba.fingerprint.data.remote.RetrofitModule;
import com.ba.fingerprint.data.remote.network.ImageMatchApi;
import com.ba.fingerprint.model.remote.*;
import io.reactivex.rxjava3.core.Observable;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Response;

import java.io.File;

public class ImageMatchApiService implements ImageMatcher {
    private ImageMatchApi matchApi;

    public ImageMatchApiService() {
        matchApi = RetrofitModule.getRetrofitInstanceForImageMatch().create(ImageMatchApi.class);
    }



    public Observable<Response<CompareStatus>> compareSignature(File signature1, File signature2) {
        return matchApi.compareSignature(getMultipartBodyPartData(signature1,"signature1"),getMultipartBodyPartData(signature2,"signature2"));
    }


    public Observable<Response<CompareStatus>> compareImage(File image1, File image2) {
        return matchApi.compareImage(getMultipartBodyPartData(image1,"image1"),getMultipartBodyPartData(image2,"image2"));
    }

    private MultipartBody.Part getMultipartBodyPartData(File file,String partName) {
        try {
            // create RequestBody instance from file
            RequestBody requestFile =
                    RequestBody.create(
                            MediaType.parse("image/*"),//context.getContentResolver().getType(fileUri)
                            file
                    );

            // MultipartBody.Part is used to send also the actual file name
            return MultipartBody.Part.createFormData(partName, file.getName(), requestFile);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
}
