package com.ba.fingerprint.interfaces;

import com.dermalog.biometricpassportsdk.BiometricPassportException;

public interface DermalogRunner {
    void start();
    void stopCapture() throws BiometricPassportException;

    void setOnLeftRightThumbFingerStatus(FingerprintStatus leftRightThumbStatus);

    void setOnRightHandFingerStatus(FingerprintStatus rightHandFingerStatus);

    void setOnLeftHandFingerStatus(FingerprintStatus leftRightThumbStatus);
}
