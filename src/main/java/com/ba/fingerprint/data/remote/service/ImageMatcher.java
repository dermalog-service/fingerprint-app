package com.ba.fingerprint.data.remote.service;

import com.ba.fingerprint.model.remote.CompareStatus;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;

import java.io.File;

public interface ImageMatcher {
    Observable<Response<CompareStatus>> compareSignature(File signature1, File signature2);


    Observable<Response<CompareStatus>> compareImage(File image1, File image2);
}
