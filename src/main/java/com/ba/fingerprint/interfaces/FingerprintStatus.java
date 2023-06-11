package com.ba.fingerprint.interfaces;

import java.io.File;
import java.util.List;

public interface FingerprintStatus {

    void onPreview(File image);

    void onCompleted(List<File> images);
}
