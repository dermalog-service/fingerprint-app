package com.ba.fingerprint.interfaces;

import com.ba.fingerprint.exception.FingerPrintConnectException;

import java.io.File;
import java.util.List;

public interface FingerprintStatus {
    void onStart(String message);

    void onPreview(File image);

    void onCompleted(List<File> images);

    void onError(FingerPrintConnectException connectException);
}
