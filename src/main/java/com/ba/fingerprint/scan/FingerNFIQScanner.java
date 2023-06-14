package com.ba.fingerprint.scan;

import com.ba.fingerprint.common.ConsolePrinter;
import com.ba.fingerprint.common.DeviceHelper;
import com.ba.fingerprint.common.NFIQFingerAllow;
import com.ba.fingerprint.common.storage.FileConstant;
import com.ba.fingerprint.exception.FingerPrintConnectException;
import com.ba.fingerprint.interfaces.DermalogRunner;
import com.ba.fingerprint.interfaces.FingerprintStatus;
import com.ba.fingerprint.utils.logger.MyLogger;
import com.dermalog.afis.imagecontainer.DICException;
import com.dermalog.afis.imagecontainer.Decoder;
import com.dermalog.afis.imagecontainer.RawImage;
import com.dermalog.afis.nistqualitycheck.NistQualityCheckException;
import com.dermalog.biometricpassportsdk.BiometricPassportException;
import com.dermalog.biometricpassportsdk.BiometricPassportSdk;
import com.dermalog.biometricpassportsdk.Device;
import com.dermalog.biometricpassportsdk.DeviceCallback;
import com.dermalog.biometricpassportsdk.enums.CallbackEventId;
import com.dermalog.biometricpassportsdk.enums.CaptureMode;
import com.dermalog.biometricpassportsdk.enums.NistFingerPosition;
import com.dermalog.biometricpassportsdk.wrapped.BitmapInfoHeaderData;
import com.dermalog.biometricpassportsdk.wrapped.DeviceCallbackEventArgument;
import com.dermalog.biometricpassportsdk.wrapped.arguments.ErrorArgument;
import com.dermalog.biometricpassportsdk.wrapped.arguments.FingerprintSegment;
import com.dermalog.biometricpassportsdk.wrapped.arguments.FingerprintSegmentationArgument;
import com.dermalog.biometricpassportsdk.wrapped.arguments.ImageArgument;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

import static com.ba.fingerprint.common.storage.ImageSaver.saveImage;


public class FingerNFIQScanner implements DermalogRunner {
    private BiometricPassportSdk sdk;
    private Device device;
    private CountDownLatch finished;

    private FingerprintStatus leftRightThumbStatus;
    private FingerprintStatus rightHandFingerStatus;

    private FingerprintStatus leftHandFingerStatus;

    private Decoder imageDecoder;

    private boolean stopFingerDevice; //it's custom as we detect some bug form fingerprint sdk.

    public FingerNFIQScanner() throws BiometricPassportException, DICException {
        sdk = new BiometricPassportSdk();
        imageDecoder = new Decoder();
    }

    public void start() {
        try {
            sdk = FingerPrintConnector.getBiometricPassportSdk();

            //open device
            device = DeviceHelper.openFirstFingerprintDevice(sdk);
            if (null == device) {
                throw new FingerPrintConnectException("No supported Fingerprint Device found! Make sure you have a connected Fingerprint Device.");
            } else {
                ConsolePrinter.print("Selected device: " + device);
            }

            finished = new CountDownLatch(1);
            device.registerCallback(new FingerAutoDetectCallback());
            device.setCaptureMode(CaptureMode.FINGER_AUTO_DETECT);
            device.startCapture();

            finished.await();

            device.stopCapture();
        } catch (BiometricPassportException e) {
            ConsolePrinter.error("Exception on Tutorial Start", e);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            if (null != device) {
                device.dispose();
            }
            if (null != sdk) {
                sdk.dispose();
            }
        }
    }


    @Override
    public void stopCapture() {
        if (device != null) {
            stop();
        }
    }

    public void stop() {
        MyLogger.writeLog(FingerNFIQScanner.class, "Stop executed");
        this.stopFingerDevice = true;
        finished.countDown();

        MyLogger.writeLog(FingerNFIQScanner.class, "release thread------->");
    }

    private void calculateNFIQ2(int index, NistFingerPosition nistFingerPosition, BitmapInfoHeaderData bitmapInfoHeaderData) {
        RawImage rawImage = null;
        try {
            rawImage = imageDecoder.Decode(bitmapInfoHeaderData.getRawData());
            int nfiq2 = com.dermalog.afis.nistqualitycheck.Functions.CheckNfiq2(rawImage);
            ConsolePrinter.print("[" + index + "] " + nistFingerPosition + " NFIQ2: " + nfiq2);
        } catch (DICException | NistQualityCheckException e) {
            e.printStackTrace();
        } finally {
            if (rawImage != null) {
                try {
                    rawImage.close();
                } catch (DICException e) {
                    e.printStackTrace();
                }
            }
        }


    }

   private int getNFILabel(BitmapInfoHeaderData bitmapInfoHeaderData) {
        RawImage rawImage = null;
        try {
            rawImage = imageDecoder.Decode(bitmapInfoHeaderData.getRawData());
            return com.dermalog.afis.nistqualitycheck.Functions.CheckNfiq2(rawImage);
        } catch (Exception e) {
            MyLogger.writeLog(this.getClass(), "getNFILabel :: " + e);
            return -1;
        } finally {
            if (rawImage != null) {
                try {
                    rawImage.close();
                } catch (DICException e) {
                    MyLogger.writeLog(this.getClass(), "getNFILabel finally :: " + e);
                }
            }
        }
    }


    private class FingerAutoDetectCallback implements DeviceCallback {
        @Override
        public void onCall(Device device, DeviceCallbackEventArgument deviceCallbackEventArgument) {
            CallbackEventId eventId = deviceCallbackEventArgument.getEventId();
            ConsolePrinter.print("Device " + device + " received CallbackEvent: " + eventId.name());
            switch (eventId) {
                case START:
                    String msg = "Please place your Fingers onto the Scanner.";
                    ConsolePrinter.print(msg);
                    fireStartEvent(msg);
                    break;
                case FINGER_IMAGE:
                    break;
                case FINGER_DETECT:
                    MyLogger.writeLog(FingerNFIQScanner.class, "Finger detector status :: " + stopFingerDevice);
                    if (stopFingerDevice) {
                        return;
                    }
                    ImageArgument image = DeviceHelper.findArgumentByClass(deviceCallbackEventArgument, ImageArgument.class);
                    FingerprintSegmentationArgument segments = DeviceHelper.findArgumentByClass(deviceCallbackEventArgument, FingerprintSegmentationArgument.class);

                    if (segments != null) {
                        //requires a multi print scanner with enabled Feature FeatureId.FINGER_SEGMENTATION (e.g. LF10, ZF10, ZF2)
//                        for (FingerprintSegment segment : segments.getFingerprintSegments()) {
//                            MyLogger.writeLog(segment.getIndex() + " " + segment.getNistFingerPosition());
//                            calculateNFIQ2(segment.getIndex(), segment.getNistFingerPosition(), segment.getBitmapInfoHeaderData());
//                        }

                        if (isLeftRightThumb(segments.getFingerprintSegments())) {
                            MyLogger.writeLog(FingerNFIQScanner.class, "HOLD LEFT RIGHT THUMB");
                            saveLeftRightThumb(segments, image);
                            return;
                        }

                        if (isRightHandFingers(segments.getFingerprintSegments())) {
                            MyLogger.writeLog(FingerNFIQScanner.class, "HOLD RIGHT HAND");
                            saveRightHandFinger(segments, image);
                            return;
                        }
                        if (isLeftHandFingers(segments.getFingerprintSegments())) {
                            MyLogger.writeLog(FingerNFIQScanner.class, "HOLD LEFT HAND");
                            saveLeftHandFinger(segments, image);
                            return;
                        }


                    } else if (null != image) {
                        //only one fingerprint is in the image (e.g. F1, ZF1, TF1)
                        calculateNFIQ2(-1, NistFingerPosition.UNKOWN, image.bitmapInfoHeaderData());
                    }
                    break;
                case FINGER_REMOVE:
                    //  stop();
                    break;

                case ERROR:
                    ErrorArgument error = DeviceHelper.findArgumentByClass(deviceCallbackEventArgument, ErrorArgument.class);
                    ConsolePrinter.error(error.getReturnCode() + " : " + error.getMessage(), null);
                    initErrorException(error);
                    stop();
                    break;

                default:
                    break;
            }
        }
    }

    private void initErrorException(ErrorArgument error) {
        if (rightHandFingerStatus != null) {
            rightHandFingerStatus.onError(new FingerPrintConnectException(error.getMessage()));
        }
        if (leftHandFingerStatus != null) {
            leftHandFingerStatus.onError(new FingerPrintConnectException(error.getMessage()));
        }
        if (leftRightThumbStatus != null) {
            leftRightThumbStatus.onError(new FingerPrintConnectException(error.getMessage()));
        }
    }

    private void fireStartEvent(String message) {
        if (rightHandFingerStatus != null) {
            rightHandFingerStatus.onStart(message);
        }
        if (leftHandFingerStatus != null) {
            leftHandFingerStatus.onStart(message);
        }
        if (leftRightThumbStatus != null) {
            leftRightThumbStatus.onStart(message);
        }
    }


    private void saveLeftRightThumb(FingerprintSegmentationArgument segments, ImageArgument image) {
        if (leftRightThumbStatus == null) {
            return;
        }
        leftRightThumbStatus.onPreview(saveImage(FileConstant.LEFT_RIGHT_THUMB_PREVIEW_PATH, FileConstant.LEFT_RIGHT_THUMB_FULL_IMAGE_NAME, image));
        //preview
        if (isValidMinutiaLabel(segments.getFingerprintSegments())) {
            MyLogger.writeLog(FingerNFIQScanner.class, "LeftRightThumb :: ======================= VALIDATE END ===================");
            List<File> files = new ArrayList<>();
            files.add(saveImage(FileConstant.LEFT_RIGHT_THUMB_FINAL_PATH, FileConstant.LEFT_RIGHT_THUMB_FULL_IMAGE_NAME, image)); //full-image
            for (FingerprintSegment fs : segments.getFingerprintSegments()) {
                files.add(saveImage(FileConstant.LEFT_RIGHT_THUMB_FINAL_PATH, fs.getNistFingerPosition().toString(), fs.getBitmapInfoHeaderData())); //segment-image
            }
            leftRightThumbStatus.onCompleted(files);
        }
    }

    private void saveLeftHandFinger(FingerprintSegmentationArgument segments, ImageArgument image) {
        if (leftHandFingerStatus == null) {
            return;
        }
        leftHandFingerStatus.onPreview(saveImage(FileConstant.LEFT_HAND_PREVIEW_PATH, FileConstant.LEFT_HAND_FULL_IMAGE_NAME, image));  //preview
        if (isValidMinutiaLabel(segments.getFingerprintSegments())) {
            MyLogger.writeLog(FingerNFIQScanner.class, "LeftHand :: =================================== VALIDATE END  =======================");
            List<File> files = new ArrayList<>();
            files.add(saveImage(FileConstant.LEFT_HAND_FINAL_PATH, FileConstant.LEFT_HAND_FULL_IMAGE_NAME, image)); //full-image
            for (FingerprintSegment fs : segments.getFingerprintSegments()) {
                files.add(saveImage(FileConstant.LEFT_HAND_FINAL_PATH, fs.getNistFingerPosition().toString(), fs.getBitmapInfoHeaderData())); //segment-image
            }
            leftHandFingerStatus.onCompleted(files);
        }
    }

    private void saveRightHandFinger(FingerprintSegmentationArgument segments, ImageArgument image) {
        if (rightHandFingerStatus == null) {
            return;
        }
        rightHandFingerStatus.onPreview(saveImage(FileConstant.RIGHT_HAND_PREVIEW_PATH, FileConstant.RIGHT_HAND_FULL_IMAGE_NAME, image)); //preview
        if (isValidMinutiaLabel(segments.getFingerprintSegments())) {
            MyLogger.writeLog(FingerNFIQScanner.class, "RightHand :: ======================================= VALIDATE END =======================================");
            List<File> files = new ArrayList<>();
            files.add(saveImage(FileConstant.RIGHT_HAND_FINAL_PATH, FileConstant.RIGHT_HAND_FULL_IMAGE_NAME, image)); //full-image
            for (FingerprintSegment fs : segments.getFingerprintSegments()) {
                files.add(saveImage(FileConstant.RIGHT_HAND_FINAL_PATH, fs.getNistFingerPosition().toString(), fs.getBitmapInfoHeaderData())); //segment-image
            }

            rightHandFingerStatus.onCompleted(files);
        }
    }


    private Boolean isLeftRightThumb(FingerprintSegment[] fingerprintSegments) {
        List<FingerprintSegment> list = Arrays.asList(fingerprintSegments);
        if ((list.size() != 2)) {
            return false;
        }
        boolean aBool = list.stream().anyMatch(fingerprintSegment -> {
            boolean m = (Objects.equals(fingerprintSegment.getNistFingerPosition(), NistFingerPosition.LEFT_THUMB) ||
                    Objects.equals(fingerprintSegment.getNistFingerPosition(), NistFingerPosition.RIGHT_THUMB));
            MyLogger.writeLog(FingerNFIQScanner.class, fingerprintSegment.getNistFingerPosition() + " :" + m);
            return m;
        });
        MyLogger.writeLog(FingerNFIQScanner.class, "isLeftRightThumb :: " + aBool);
        return aBool;
    }

    private boolean isRightHandFingers(FingerprintSegment[] fingerprintSegments) {
        List<FingerprintSegment> list = Arrays.asList(fingerprintSegments);
        return list.stream().anyMatch(fingerprintSegment -> fingerprintSegment.getNistFingerPosition().toString().startsWith("RIGHT"));
    }

    private boolean isLeftHandFingers(FingerprintSegment[] fingerprintSegments) {
        List<FingerprintSegment> list = Arrays.asList(fingerprintSegments);
        return list.stream().anyMatch(fingerprintSegment -> fingerprintSegment.getNistFingerPosition().toString().startsWith("LEFT"));
    }

    private boolean isValidMinutiaLabel(FingerprintSegment[] fingerprintSegments) {
        List<FingerprintSegment> list = Arrays.asList(fingerprintSegments);
        if (list.isEmpty()) {
            return false;
        }
        List<Boolean> validStatus = new ArrayList<>();
        for (FingerprintSegment fs : list) {
            boolean isRight = fs.getNistFingerPosition().toString().startsWith("RIGHT");
            validStatus.add(isAllow(fs, isRight));
        }

        return !validStatus.contains(Boolean.FALSE);

    }

    private boolean isAllow(FingerprintSegment fs, boolean isRight) {
        if (isRight) {
            MyLogger.writeLog(FingerNFIQScanner.class, "Right Hand");
            if (rightHandValidation(fs)) return true;


        } else {
            MyLogger.writeLog(FingerNFIQScanner.class, "Left Hand");
            if (leftHandValidation(fs)) return true;
        }
        return false;
    }

    private boolean rightHandValidation(FingerprintSegment fs) {
        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.RIGHT_THUMB.toString())) {
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "RightT :: " + nfiLabel + " || " + NFIQFingerAllow.RIGHT_THUMB.getValue());
            if (nfiLabel >= NFIQFingerAllow.RIGHT_THUMB.getValue()) {
                return true;
            }
        }

        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.RIGHT_INDEX.toString())) {
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "RightI :: " + nfiLabel + " || " + NFIQFingerAllow.RIGHT_INDEX.getValue());
            if (nfiLabel >= NFIQFingerAllow.RIGHT_INDEX.getValue()) {
                return true;
            }
        }

        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.RIGHT_MIDDLE.toString())) {
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "RightM :: " + nfiLabel + " || " + NFIQFingerAllow.RIGHT_MIDDLE.getValue());
            if (nfiLabel >= NFIQFingerAllow.RIGHT_MIDDLE.getValue()) {
                return true;
            }
        }

        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.RIGHT_RING.toString())) {
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "RightR :: " + nfiLabel + " || " + NFIQFingerAllow.RIGHT_RING.getValue());
            if (nfiLabel >= NFIQFingerAllow.RIGHT_RING.getValue()) {
                return true;
            }
        }

        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.RIGHT_LITTLE.toString())) {
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "RightL :: " + nfiLabel + " || " + NFIQFingerAllow.RIGHT_LITTLE.getValue());
            if (nfiLabel >= NFIQFingerAllow.RIGHT_LITTLE.getValue()) {
                return true;
            }
        }
        return false;
    }

    private boolean leftHandValidation(FingerprintSegment fs) {
        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.LEFT_THUMB.toString())) {
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "LeftT :: " + nfiLabel + " || " + NFIQFingerAllow.LEFT_THUMB.getValue());
            if (nfiLabel >= NFIQFingerAllow.LEFT_THUMB.getValue()) {
                return true;
            }
        }

        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.LEFT_INDEX.toString())) {
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "LeftI :: " + nfiLabel + " || " + NFIQFingerAllow.LEFT_INDEX.getValue());
            if (nfiLabel >= NFIQFingerAllow.LEFT_INDEX.getValue()) {
                return true;
            }
        }

        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.LEFT_MIDDLE.toString())) {
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "LeftM :: " + nfiLabel + " || " + NFIQFingerAllow.LEFT_MIDDLE.getValue());
            if (nfiLabel >= NFIQFingerAllow.LEFT_MIDDLE.getValue()) {
                return true;
            }
        }


        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.LEFT_RING.toString())) {
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "LeftR :: " + nfiLabel + " || " + NFIQFingerAllow.LEFT_RING.getValue());
            if (nfiLabel >= NFIQFingerAllow.LEFT_RING.getValue()) {
                return true;
            }
        }

        if (fs.getNistFingerPosition().toString().equals(NFIQFingerAllow.LEFT_LITTLE.toString())) {
            MyLogger.writeLog(FingerNFIQScanner.class, "LeftL");
            int nfiLabel = getNFILabel(fs.getBitmapInfoHeaderData());
            MyLogger.writeLog(FingerNFIQScanner.class, "LeftL :: " + nfiLabel + " || " + NFIQFingerAllow.LEFT_LITTLE.getValue());
            if (nfiLabel >= NFIQFingerAllow.LEFT_LITTLE.getValue()) {
                return true;
            }
        }
        return false;
    }

    public void setOnLeftRightThumbFingerStatus(FingerprintStatus leftRightThumbStatus) {
        this.stopFingerDevice = false;
        this.leftRightThumbStatus = leftRightThumbStatus;
    }

    public void setOnRightHandFingerStatus(FingerprintStatus rightHandFingerStatus) {
        this.stopFingerDevice = false;
        this.rightHandFingerStatus = rightHandFingerStatus;
    }

    public void setOnLeftHandFingerStatus(FingerprintStatus leftHandFingerStatus) {
        this.stopFingerDevice = false;
        this.leftHandFingerStatus = leftHandFingerStatus;
    }

}
