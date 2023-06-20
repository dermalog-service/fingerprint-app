package com.ba.fingerprint.scan;

import com.ba.fingerprint.common.ConsolePrinter;
import com.ba.fingerprint.common.DeviceHelper;
import com.ba.fingerprint.common.storage.FileConstant;
import com.ba.fingerprint.common.storage.ImageSaver;
import com.ba.fingerprint.exception.SingnatureException;
import com.ba.fingerprint.interfaces.SignatureStatus;
import com.ba.fingerprint.interfaces.SingnatureRunner;
import com.dermalog.biometricpassportsdk.BiometricPassportException;
import com.dermalog.biometricpassportsdk.BiometricPassportSdk;
import com.dermalog.biometricpassportsdk.Device;
import com.dermalog.biometricpassportsdk.DeviceCallback;
import com.dermalog.biometricpassportsdk.enums.CallbackEventId;
import com.dermalog.biometricpassportsdk.enums.CaptureMode;
import com.dermalog.biometricpassportsdk.wrapped.DeviceCallbackEventArgument;
import com.dermalog.biometricpassportsdk.wrapped.arguments.ErrorArgument;
import com.dermalog.biometricpassportsdk.wrapped.arguments.ImageArgument;

import java.io.File;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

import static com.ba.fingerprint.common.storage.ImageSaver.saveImage;

public class SignatureTask implements SingnatureRunner {
    private Device device;
    private BiometricPassportSdk sdk;
    private CountDownLatch terminate;
    private SignatureStatus signatureStatus;

    public SignatureTask() throws BiometricPassportException {
        sdk = new BiometricPassportSdk();
    }

    protected void setupDevice() throws BiometricPassportException {
        device.setCaptureMode(CaptureMode.SIGNATURE);
    }

    protected DeviceCallback createDeviceCallback() {
        return new SignatureCallback();
    }

    public void start() {
        try {
            device = DeviceHelper.openFirstDeviceWithSignatureFeature(sdk);
            if (null == device) {
                ConsolePrinter.print("No Signature Device found! Make sure you have a connected Device which supports Signatures");
                signatureStatus.onError(new SingnatureException("Signature Device not found!"));
                return;
            } else {
                ConsolePrinter.print("Selected device: " + device);
            }

            terminate = new CountDownLatch(1);

            device.registerCallback(createDeviceCallback());
            setupDevice();
            device.startCapture();
            //wait for first signature detect
            terminate.await();

            device.stopCapture();
        } catch (BiometricPassportException | InterruptedException e) {
            ConsolePrinter.error("Exception on Tutorial Start", e, 2);
        } finally {
            if (null != device) {
                device.dispose();
            }
            if (null != sdk) {
                sdk.dispose();
            }
        }
    }

    private class SignatureCallback implements DeviceCallback {

        private void handleImageArgument(DeviceCallbackEventArgument deviceCallbackEventArgument, boolean isPreview) {
            ImageArgument image = DeviceHelper.findArgumentByClass(deviceCallbackEventArgument, ImageArgument.class);
            if (null != image) {
                // ImageSaver.writeBitmapInfoHeaderData(deviceCallbackEventArgument.getEventId().name(), image.bitmapInfoHeaderData());
                if (isPreview) {
                    File file = saveImage(FileConstant.SIGNATURE_IMAGE_PREVIEW_PATH, FileConstant.SIGNATURE_PREVIEW_IMAGE_NAME, image);
                    signatureStatus.onPreview(file);
                    return;
                }
                File file = saveImage(FileConstant.SINGNATUE_IMAGE_FINAL_PATH, FileConstant.SIGNATURE_FINAL_IMAGE_NAME, image);
                signatureStatus.onCompleted(file);
            }
        }

        @Override
        public void onCall(Device device, DeviceCallbackEventArgument deviceCallbackEventArgument) {
            CallbackEventId eventId = deviceCallbackEventArgument.getEventId();
            ConsolePrinter.print("Device " + device + " Received CallbackEvent: " + eventId.name());

            switch (eventId) {
                case START:
                    ConsolePrinter.print("Please sign now on Device " + device);
                    if (Objects.isNull(signatureStatus)) {
                        return;
                    }
                    signatureStatus.onStart("Please sign now on device..");
                    break;
                case SIGNATURE_IMAGE:
                    // Signature preview images can be obtained here
                    // handleImageArgument(deviceCallbackEventArgument);

                    if (Objects.isNull(signatureStatus)) {
                        return;
                    }
                    handleImageArgument(deviceCallbackEventArgument, true);

                    break;
                case SIGNATURE_COMPLETE:
                    if (Objects.nonNull(signatureStatus)) {
                        handleImageArgument(deviceCallbackEventArgument, false);
                    }
                    terminate.countDown();
                    break;

                case ERROR:
                    ErrorArgument error = DeviceHelper.findArgumentByClass(deviceCallbackEventArgument, ErrorArgument.class);
                    ConsolePrinter.error(error.getReturnCode() + " : " + error.getMessage(), null);
                    if (Objects.nonNull(signatureStatus)) {
                        signatureStatus.onError(new SingnatureException(error.getMessage()));
                    }
                    terminate.countDown();
                    break;
                default:
                    break;
            }


        }
    }

    public void setSignatureStatus(SignatureStatus signatureStatus) {
        this.signatureStatus = signatureStatus;
    }
}
