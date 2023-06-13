package com.ba.fingerprint.interfaces;

public interface DermalogRunner {
    void start();
    void stopCapture();

    void setOnLeftRightThumbFingerStatus(FingerprintStatus leftRightThumbStatus);

    void setOnRightHandFingerStatus(FingerprintStatus rightHandFingerStatus);

    void setOnLeftHandFingerStatus(FingerprintStatus leftRightThumbStatus);
}
