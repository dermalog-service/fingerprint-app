package com.ba.fingerprint.scan;

import com.ba.fingerprint.common.DeviceHelper;
import com.ba.fingerprint.exception.FingerPrintConnectException;
import com.dermalog.biometricpassportsdk.BiometricPassportException;
import com.dermalog.biometricpassportsdk.BiometricPassportSdk;
import com.dermalog.biometricpassportsdk.Device;

import java.util.Objects;

public class FingerPrintConnector {
    private static BiometricPassportSdk biometricPassportSdk;

    private static Device device;

    public static BiometricPassportSdk getBiometricPassportSdk() throws BiometricPassportException {
        if(Objects.isNull(biometricPassportSdk) || Objects.isNull(biometricPassportSdk.getPointer())){
            biometricPassportSdk = new BiometricPassportSdk();
        }
        return biometricPassportSdk;
    }

    public static Device openDevice(BiometricPassportSdk sdk)  { // just for status check
        //open device
        if(device == null){
            try {
                device = DeviceHelper.openFirstFingerprintDevice(sdk);
            } catch (BiometricPassportException e) {
                throw new FingerPrintConnectException("No supported Fingerprint Device found! Make sure you have a connected Fingerprint Device.");
            }
        }
        if (null == device) {
            throw new FingerPrintConnectException("No supported Fingerprint Device found! Make sure you have a connected Fingerprint Device.");
        }
        device.dispose();
        sdk.dispose();
        return device;
    }
}
