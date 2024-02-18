package com.ba.fingerprint.interfaces;

import com.ba.fingerprint.exception.SignatureException;

import java.io.File;

public interface SignatureStatus {
    void onStart(String message);

    void onPreview(File image);

    void onCompleted(File image);

    void onError(SignatureException signatureException);
}
