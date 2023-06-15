package com.ba.fingerprint.webcam;

import com.ba.fingerprint.exception.WebcamException;

import java.awt.image.BufferedImage;

public interface WebcamStatus {

    void onPreview(BufferedImage image);

    void onCapture(BufferedImage image);

    void onError(WebcamException webcamException);
}
