package com.ba.fingerprint.controller;

import com.ba.fingerprint.model.remote.AttendanceInfoRB;
import com.ba.fingerprint.model.remote.CitizenRB;
import com.ba.fingerprint.utils.ViewUtils;
import com.ba.fingerprint.utils.logger.MyLogger;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import lombok.Data;

import java.io.File;
import java.util.*;

import static com.ba.fingerprint.base.AppConstants.versionText;

@Data
public class ControllerHelper {
    private ProgressIndicator progressIndicator;
    private VBox mainContentPane;

    private String selectedTrackNo;

    private AttendanceInfoRB attendanceInfoRB;

    private String attendancePhoto;
    private String attendanceSignature;
    private Integer citizenId;
    private Integer isImgMatched = 1;
    private Integer isSignMatched = 1;
    private String attendanceLeftFingerprint;
    private String attendanceRightFingerprint;
    private String attendanceThumbFingerprint;

    public ControllerHelper(ProgressIndicator progressIndicator, VBox mainContentPane) {
        this.progressIndicator = progressIndicator;
        this.mainContentPane = mainContentPane;
    }

    public void initDeviceStatus(Label lblDeviceStatus, String value, String hashtag) {
        lblDeviceStatus.setText(value);
        lblDeviceStatus.setTextFill(Paint.valueOf(hashtag));
    }

    public String getFPImage(List<File> images, String imageName) {
        if (Objects.isNull(images) || images.isEmpty()) {
            return ViewUtils.getResourceFromDrawable("default_finger.bmp").toString();
        }
        Optional<File> any = images.stream().filter(m -> m.getName().contains(imageName)).findAny();
        if (any.isPresent()) {
            return any.get().toURI().toString();
        }
        return ViewUtils.getResourceFromDrawable("default_finger.bmp").toString();
    }

    public File filterImageByImageName(List<File> images, String imageName) {
        if (Objects.isNull(images) || images.isEmpty()) {
            return null;
        }
        Optional<File> any = images.stream().filter(m -> m.getName().contains(imageName)).findAny();
        if (any.isPresent()) {
            return any.get();
        }
        return null;
    }

    public void initVersionText(Label versionLabel) {
        Platform.runLater(() -> versionLabel.textProperty().bind(versionText));
    }

    public void showProgress() {
        if (progressIndicator == null || mainContentPane == null) {
            return;
        }
        Platform.runLater(() -> {
            progressIndicator.setVisible(true);
            mainContentPane.setDisable(true);
        });

    }

    public void hideProgress() {
        if (progressIndicator == null || mainContentPane == null) {
            return;
        }
        Platform.runLater(() -> {
            progressIndicator.setVisible(false);
            mainContentPane.setDisable(false);
        });

    }


    public void dialogShow(String msg) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(null);
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
        });
    }

    public void dialogShow(String msg, Alert.AlertType alertType) {
        Platform.runLater(() -> {
            Alert alert = new Alert(alertType);
            alert.setTitle(null);
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
        });
    }

    // Simulate a long-running task
    public void simulateLongRunningTask(Runnable task, long deley) {
        Thread thread = new Thread(() -> {
            try {
                // Simulate some long-running task
                Thread.sleep(deley);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            task.run();
        });
        thread.start();
    }

    public void visibleImageCaptureContainer(FlowPane imageCapturePane) {
        Platform.runLater(() -> {
            imageCapturePane.setVisible(true);
        });
    }


    public void hideImageCaptureContainer(FlowPane imageCapturePane) {
        Platform.runLater(() -> {
            imageCapturePane.setVisible(false);
        });
    }

    private void resetAttendanceInfoRB() {
        this.attendanceInfoRB = null;
    }

    public AttendanceInfoRB readyAttendInfoRBBean() {
        AttendanceInfoRB successfullyDataMatched = AttendanceInfoRB.builder()
                .status(1)
                .message("successfully data matched")
                .trackingNo(selectedTrackNo)
                .isMatched(true)
                .citizenRBList(Arrays.asList(
                        CitizenRB.builder()
                                .citizenId(citizenId)
                                .attandancePhoto(attendancePhoto)
                                .attandanceSignature(attendanceSignature)
                                .isImgMatched(isImgMatched)
                                .isSignMatched(isSignMatched)
                                .attandanceLeftFingerprint(attendanceLeftFingerprint)
                                .attandanceRightFingerprint(attendanceRightFingerprint)
                                .attandanceThumbFingerprint(attendanceThumbFingerprint)
                                .build()
                ))
                .build();
        setAttendanceInfoRB(successfullyDataMatched);
        return this.attendanceInfoRB;
    }

    public String isValidAttendanceRBData() {
        AttendanceInfoRB attendanceInfoRB1 = getAttendanceInfoRB();
        String trackingNo = attendanceInfoRB1.getTrackingNo();
        String errorMsg = "Required data not found for submit.";
        if (Objects.isNull(trackingNo)) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"Track number not found.");
            return errorMsg ;
        }
        List<CitizenRB> citizenRBList = attendanceInfoRB1.getCitizenRBList();
        if (Objects.isNull(citizenRBList) || citizenRBList.isEmpty()) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"CitizenRB bean not found.");
            return errorMsg ;
        }
        CitizenRB citizenRB = citizenRBList.get(0);
        if (Objects.isNull(citizenRB.getCitizenId())) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"CitizenID not found.");
            return errorMsg ;
        }

        if (Objects.isNull(citizenRB.getAttandancePhoto())) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"Attendance photo not found.");
            return errorMsg ;
        }

        if (Objects.isNull(citizenRB.getAttandanceSignature())) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"AttendanceSignature not found.");
            return errorMsg ;
        }

        if (Objects.isNull(citizenRB.getIsImgMatched())) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"Image is not matched.");
            return errorMsg ;
        }

        if (Objects.isNull(citizenRB.getIsSignMatched())) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"Sign is not matched.");
            return errorMsg ;
        }

        if (Objects.isNull(citizenRB.getAttandanceLeftFingerprint())) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"Left hand fingerprint not found.");
            return errorMsg ;
        }

        if (Objects.isNull(citizenRB.getAttandanceRightFingerprint())) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"Right hand fingerprint not found.");
            return errorMsg ;
        }

        if (Objects.isNull(citizenRB.getAttandanceThumbFingerprint())) {
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"Left Right Thumb fingerprint not found.");
            return errorMsg ;
        }

        if(Objects.equals(citizenRB.getIsImgMatched(),0)){
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"Image didn't match with the server image.");
            return "Image didn't match with the server image.";
        }

        if(Objects.equals(citizenRB.getIsSignMatched(),0)){
            MyLogger.writeLog(ControllerHelper.class,"isValidAttendanceRBData :: "+"Image didn't match with the server image.");
            return "Signature didn't match with the server signature.";
        }

        return "";
    }


}
