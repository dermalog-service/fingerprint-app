package com.ba.fingerprint.interfaces;

import com.ba.fingerprint.exception.FingerprintException;
import com.ba.fingerprint.exception.SingnatureException;

import java.io.File;
import java.util.List;

public interface SignatureStatus {
    void onStart(String message);

    void onPreview(File image);

    void onCompleted(File image);

    void onError(SingnatureException singnatureException);
}
