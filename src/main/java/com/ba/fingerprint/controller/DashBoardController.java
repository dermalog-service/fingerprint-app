package com.ba.fingerprint.controller;

import com.ba.fingerprint.MyApplication;
import com.ba.fingerprint.base.FingerDeviceStatus;
import com.ba.fingerprint.base.InfoStatus;
import com.ba.fingerprint.common.storage.FileConstant;
import com.ba.fingerprint.common.storage.ImageSaver;
import com.ba.fingerprint.exception.FingerPrintConnectException;
import com.ba.fingerprint.interfaces.DermalogRunner;
import com.ba.fingerprint.interfaces.FingerprintStatus;
import com.ba.fingerprint.scan.FingerNFIQScanner;
import com.ba.fingerprint.scan.FingerPrintConnector;
import com.ba.fingerprint.utils.MessageText;
import com.ba.fingerprint.utils.ViewUtils;
import com.ba.fingerprint.utils.logger.MyLogger;
import com.dermalog.biometricpassportsdk.Device;
import com.dermalog.biometricpassportsdk.enums.NistFingerPosition;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableEmitter;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Paint;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.ba.fingerprint.base.InfoStatus.*;

public class DashBoardController implements Initializable {

    private final CompositeDisposable compositeDisposable = new CompositeDisposable();
    private ControllerHelper controllerHelper;

    private FingerDeviceStatus fingerDeviceStatus;
    private Device device;
    @FXML
    private BorderPane basePanel;

    @FXML
    private Label lblDeviceStatus;

    @FXML
    private Button rhReset;

    @FXML
    private Button btnSubmit;

    @FXML
    private Button rhCapture;

    @FXML
    private ImageView rhPreviewImg;

    @FXML
    private Label lblRHCaptureStatus;

    @FXML
    private ImageView rhLittleImg;

    @FXML
    private ImageView rhRingImg;

    @FXML
    private ImageView rhMiddleImg;

    @FXML
    private ImageView rhIndexImg;

    @FXML
    private Button lhReset;

    @FXML
    private Button lhCapture;

    @FXML
    private ImageView lhPreviewImg;

    @FXML
    private Label lblLHCaptureStatus;

    @FXML
    private ImageView lhLittleImg;

    @FXML
    private ImageView lhRingImg;

    @FXML
    private ImageView lhMiddleImg;

    @FXML
    private ImageView lhIndexImg;

    @FXML
    private Button lrThumbReset;

    @FXML
    private Button lrThumbCapture;

    @FXML
    private ImageView lrThumbPreviewImg;

    @FXML
    private Label lblLRThumbCuptureStatus;

    @FXML
    private ImageView leftThumbImg;

    @FXML
    private ImageView righThumbImg;

    @FXML
    private Label lblVersionText;

    private Observable<Object> rightHandCapture;
    private Observable<Object> leftHandCapture;
    private Observable<Object> leftRightThumbCapture;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        fingerDeviceStatus = new FingerDeviceStatus(false, "");
        controllerHelper = new ControllerHelper();
        controllerHelper.initVersionText(lblVersionText);
        checkFingerprintStatus();
        initBtnEvent();
        MyApplication.getPrimaryStage().setOnCloseRequest(we -> {
            MyLogger.writeLog(DashBoardController.class,"Stage is closing");
            checkFingerprintStatus();
        });
        initObserver();

    }

    private void initObserver() {
        rightHandCapture = Observable.create(emitter -> {
            captureStartForRightHand(emitter);
            emitter.onComplete();
        });
        leftHandCapture = Observable.create(emitter -> {
            captureStartForLeftHand(emitter);
            emitter.onComplete();
        });

        leftRightThumbCapture = Observable.create(emitter -> {
            captureStartForLefRightThumb(emitter);
            emitter.onComplete();
        });
    }

    private void initBtnEvent() {
        rhCapture.setOnAction(this::capture);
        rhReset.setOnAction(this::resetBtn);

        lhCapture.setOnAction(this::capture);
        lhReset.setOnAction(this::resetBtn);

        lrThumbCapture.setOnAction(this::capture);
        lrThumbReset.setOnAction(this::resetBtn);


        btnSubmit.setOnAction(event -> {
            rhResetTask();
            lhResetTask();
            lrThumbResetTask();
            dialogShow("Task has been completed..");
        });

    }

    private void resetBtn(ActionEvent actionEvent) {
        final Node source = (Node) actionEvent.getSource();
        final String ID = source.getId();
        dialogForConfirmation(ID);
    }

    private void handleResetTask(String ID) {
        if (ID.equals(rhReset.getId())) {
            rhResetTask();
            return;
        }

        if (ID.equals(lhReset.getId())) {
            lhResetTask();
            return;
        }

        if (ID.equals(lrThumbReset.getId())) {
            lrThumbResetTask();
            return;
        }
    }

    private void dialogForConfirmation(String id) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        // alert.setTitle("Confirmation Dialog");
        alert.setHeaderText(null);
        alert.setContentText(MessageText.RESET_BUTTON_CLICK_CONFIRMATION_MSG);
        ButtonType yes = new ButtonType("Yes",ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll( yes, no);

        //Deactivate Defaultbehavior for yes-Button:
        Button yesButton = (Button) alert.getDialogPane().lookupButton( yes );
        yesButton.setDefaultButton( false );

        //Activate Defaultbehavior for no-Button:
        Button noButton = (Button) alert.getDialogPane().lookupButton( no );
        noButton.setDefaultButton( true );


        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == yes) {
                handleResetTask(id);
            }
        }

    }

    private void rhResetTask() {
        enableRHCaptureButton();
        disableRightHandResetButton();
        ImageSaver.deleteFiles(FileConstant.RIGHT_HAND_FINAL_PATH);
        ImageSaver.deleteFiles(FileConstant.RIGHT_HAND_PREVIEW_PATH);
        updateCaptureStatus(lblRHCaptureStatus, NONE, null);
        updateReviewImage(rhPreviewImg, null);
        updateRHFingerImages(new ArrayList<>());
        MyLogger.writeLog(DashBoardController.class,"RIGHT HAND RESET TASK SUCCESS");
    }

    private void lhResetTask() {
        enableLHCaptureButton();
        disableLeftHandResetButton();
        ImageSaver.deleteFiles(FileConstant.LEFT_HAND_FINAL_PATH);
        ImageSaver.deleteFiles(FileConstant.LEFT_HAND_PREVIEW_PATH);
        updateCaptureStatus(lblLHCaptureStatus, NONE, null);
        updateReviewImage(lhPreviewImg, null);
        updateLHFingerImages(new ArrayList<>());
        MyLogger.writeLog(DashBoardController.class,"LEFT HAND RESET TASK SUCCESS");
    }

    private void lrThumbResetTask() {
        enableLRThumbCaptureButton();
        disableLeftRightThumbResetButton();
        ImageSaver.deleteFiles(FileConstant.LEFT_RIGHT_THUMB_FINAL_PATH);
        ImageSaver.deleteFiles(FileConstant.LEFT_RIGHT_THUMB_PREVIEW_PATH);
        updateCaptureStatus(lblLRThumbCuptureStatus, NONE, null);
        updateReviewImage(lrThumbPreviewImg, null);
        updateLRThumbFingerImages(new ArrayList<>());
        MyLogger.writeLog(DashBoardController.class,"LEFT RIGHT THUMB RESET TASK SUCCESS");
    }


    private void checkFingerprintStatus() {
        try {
            this.device = FingerPrintConnector.openDevice(FingerPrintConnector.getBiometricPassportSdk());
            initDeviceStatusSuccess();
        } catch (Exception e) {
            if (e instanceof FingerPrintConnectException) {
                MyLogger.writeLog(DashBoardController.class,"Device status ::   " + e.getMessage());
                initDeviceStatusError(e.getMessage());
            }
        }
    }


    private void capture(ActionEvent actionEvent) {
        final Node source = (Node) actionEvent.getSource();
        final String ID = source.getId();

        if (fingerDeviceStatus.getIsBusy()) {
            MyLogger.writeLog(DashBoardController.class,fingerDeviceStatus.getCause());
            dialogShow(fingerDeviceStatus.getCause());
            return;
        }

        if (ID.equals(rhCapture.getId())) {
            MyLogger.writeLog(DashBoardController.class,"CLICK ON RIGHT HAND CAPTURE BUTTON");
            rightHandCaptureSubscribe();
            return;
        }

        if (ID.equals(lhCapture.getId())) {
            MyLogger.writeLog(DashBoardController.class,"CLICK ON LEFT HAND CAPTURE BUTTON");
            leftHandCaptureSubscribe();
            return;
        }

        if (ID.equals(lrThumbCapture.getId())) {
            MyLogger.writeLog(DashBoardController.class,"CLICK ON LEFT RIGHT THUMB CAPTURE BUTTON");
            leftRightThumbCaptureSubscribe();
            return;
        }

    }

    private void dialogShow(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(null);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void rightHandCaptureSubscribe() {
        rightHandCapture.subscribeOn(Schedulers.io())
                .observeOn(Schedulers.computation())
                .subscribe(new Observer<Object>() {
                    @Override
                    public void onSubscribe(@NonNull Disposable d) {
                        compositeDisposable.add(d);
                        disableRHCaptureButton();
                        disableRightHandResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(true, MessageText.RIGHT_HAND_DEVICE_STATUS_CASE);
                    }

                    @Override
                    public void onNext(@NonNull Object o) {

                    }

                    @Override
                    public void onError(@NonNull Throwable e) {
                        MyLogger.writeLog(DashBoardController.class,"RIGHT HAND FINGER CAPTURE FAILURE");
                        compositeDisposable.clear();
                        errorTask(e);
                    }

                    @Override
                    public void onComplete() {
                        MyLogger.writeLog(DashBoardController.class,"RIGHT HAND FINGER CAPTURE SUCCESS");
                        compositeDisposable.clear();
                        enableRightHandResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(false, "");
                    }
                });
    }


    private void leftHandCaptureSubscribe() {
        leftHandCapture.subscribeOn(Schedulers.io())
                .observeOn(Schedulers.computation())
                .subscribe(new Observer<Object>() {
                    @Override
                    public void onSubscribe(@NonNull Disposable d) {
                        compositeDisposable.add(d);
                        disableLHCaptureButton();
                        disableLeftHandResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(true, MessageText.LEFT_HAND_DEVICE_STATUS_CASE);
                    }

                    @Override
                    public void onNext(@NonNull Object o) {

                    }

                    @Override
                    public void onError(@NonNull Throwable e) {
                        MyLogger.writeLog(DashBoardController.class,"RIGHT HAND FINGER CAPTURE FAILURE");
                        compositeDisposable.clear();
                        errorTask(e);
                    }

                    @Override
                    public void onComplete() {
                        MyLogger.writeLog(DashBoardController.class,"RIGHT HAND FINGER CAPTURE SUCCESS");
                        compositeDisposable.clear();
                        enableLeftHandResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(false, "");
                    }
                });
    }


    private void leftRightThumbCaptureSubscribe() {
        leftRightThumbCapture.subscribeOn(Schedulers.io())
                .observeOn(Schedulers.computation())
                .subscribe(new Observer<Object>() {
                    @Override
                    public void onSubscribe(@NonNull Disposable d) {
                        compositeDisposable.add(d);
                        disableLRThumbCaptureButton();
                        disableLeftRightThumbResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(true, MessageText.LEFT_RIGHT_THUMB_DEVICE_STATUS_CASE);
                    }

                    @Override
                    public void onNext(@NonNull Object o) {

                    }

                    @Override
                    public void onError(@NonNull Throwable e) {
                        MyLogger.writeLog(DashBoardController.class,"RIGHT HAND FINGER CAPTURE FAILURE");
                        compositeDisposable.clear();
                        errorTask(e);
                    }

                    @Override
                    public void onComplete() {
                        MyLogger.writeLog(DashBoardController.class,"RIGHT HAND FINGER CAPTURE SUCCESS");
                        compositeDisposable.clear();
                        enableLeftRightThumbResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(false, "");
                    }
                });
    }


    private void errorTask(Throwable e) {
        if (e instanceof FingerPrintConnectException) {
            MyLogger.writeLog(DashBoardController.class,"Device status ::   " + e.getMessage());
            initDeviceStatusError(e.getMessage());
            return;
        }
        MyLogger.writeLog(DashBoardController.class,e.toString());
    }



    private void captureStartForRightHand(@NonNull ObservableEmitter<Object> emitter) {
        try {
            MyLogger.writeLog(DashBoardController.class,"device: start");
            initDeviceStatusSuccess();
            DermalogRunner runner = new FingerNFIQScanner();
            runner.setOnRightHandFingerStatus(new FingerprintStatus() {
                @Override
                public void onStart(String message) {
                    updateCaptureStatus(lblRHCaptureStatus, INFO, message);
                }

                @Override
                public void onPreview(File image) {
                    updateCaptureStatus(lblRHCaptureStatus, INFO, "Please retry...");
                    updateReviewImage(rhPreviewImg, image);
                }

                @Override
                public void onCompleted(List<File> images) {
                    MyLogger.writeLog(DashBoardController.class,"onComplete....");
                    updateRHFingerImages(images);
                    updateCaptureStatus(lblRHCaptureStatus, SUCCESS, "Fingerprint successfully captured...");
                    runner.stopCapture();
                }

                @Override
                public void onError(FingerPrintConnectException connectException) {
                    emitter.onError(connectException);
                }
            });
            runner.start();
            MyLogger.writeLog(DashBoardController.class,"device: stop");
        } catch (Exception e) {
            emitter.onError(e);
        }
    }


    private void captureStartForLeftHand(@NonNull ObservableEmitter<Object> emitter) {
        try {
            MyLogger.writeLog(DashBoardController.class,"device: start");
            initDeviceStatusSuccess();
            DermalogRunner runner = new FingerNFIQScanner();
            runner.setOnLeftHandFingerStatus(new FingerprintStatus() {
                @Override
                public void onStart(String message) {
                    updateCaptureStatus(lblLHCaptureStatus, INFO, message);
                }

                @Override
                public void onPreview(File image) {
                    updateCaptureStatus(lblLHCaptureStatus, INFO, "Please retry...");
                    updateReviewImage(lhPreviewImg, image);
                }

                @Override
                public void onCompleted(List<File> images) {
                    MyLogger.writeLog(DashBoardController.class,"onComplete....");
                    updateLHFingerImages(images);
                    updateCaptureStatus(lblLHCaptureStatus, SUCCESS, "Fingerprint successfully captured...");
                    runner.stopCapture();
                }

                @Override
                public void onError(FingerPrintConnectException connectException) {
                    emitter.onError(connectException);
                }
            });
            runner.start();
            MyLogger.writeLog(DashBoardController.class,"device: stop");
        } catch (Exception e) {
            emitter.onError(e);
        }
    }

    private void captureStartForLefRightThumb(@NonNull ObservableEmitter<Object> emitter) {
        try {
            MyLogger.writeLog(DashBoardController.class,"device: start");
            initDeviceStatusSuccess();
            DermalogRunner runner = new FingerNFIQScanner();
            runner.setOnLeftRightThumbFingerStatus(new FingerprintStatus() {
                @Override
                public void onStart(String message) {
                    updateCaptureStatus(lblLRThumbCuptureStatus, INFO, message);
                }

                @Override
                public void onPreview(File image) {
                    updateCaptureStatus(lblLRThumbCuptureStatus, INFO, "Please retry...");
                    updateReviewImage(lrThumbPreviewImg, image);
                }

                @Override
                public void onCompleted(List<File> images) {
                    MyLogger.writeLog(DashBoardController.class,"onComplete....");
                    updateLRThumbFingerImages(images);
                    updateCaptureStatus(lblLRThumbCuptureStatus, SUCCESS, "Fingerprint successfully captured...");
                    runner.stopCapture();
                }

                @Override
                public void onError(FingerPrintConnectException connectException) {
                    emitter.onError(connectException);
                }
            });
            runner.start();
            MyLogger.writeLog(DashBoardController.class,"device: stop");
        } catch (Exception e) {
            emitter.onError(e);
        }
    }

    private void updateCaptureStatus(Label label, InfoStatus infoStatus, String msg) {
        final String message = Optional.ofNullable(msg).orElse("");
        Platform.runLater(() -> {
            switch (infoStatus) {
                case INFO:
                    label.setText(message);
                    label.setTextFill(Paint.valueOf(INFO.getColor()));
                    break;
                case SUCCESS:
                    label.setText(message);
                    label.setTextFill(Paint.valueOf(SUCCESS.getColor()));
                    break;
                case ERROR:
                    label.setText(message);
                    label.setTextFill(Paint.valueOf(ERROR.getColor()));
                    break;
                case NONE:
                    label.setText("");
                    break;
            }
        });

    }

    private void updateRHFingerImages(List<File> images) {
        Platform.runLater(() -> {
            rhLittleImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.RIGHT_LITTLE.toString())));
            rhRingImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.RIGHT_RING.toString())));
            rhMiddleImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.RIGHT_MIDDLE.toString())));
            rhIndexImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.RIGHT_INDEX.toString())));
        });

    }

    private void updateLHFingerImages(List<File> images) {
        Platform.runLater(() -> {
            lhLittleImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.LEFT_LITTLE.toString())));
            lhRingImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.LEFT_RING.toString())));
            lhMiddleImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.LEFT_MIDDLE.toString())));
            lhIndexImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.LEFT_INDEX.toString())));
        });
    }

    private void updateLRThumbFingerImages(List<File> images) {
        Platform.runLater(() -> {
            leftThumbImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.LEFT_THUMB.toString())));
            righThumbImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.RIGHT_THUMB.toString())));
        });
    }

    private void updateReviewImage(ImageView imageView, File imgFile) {
        Platform.runLater(() -> {
            String imgPath;
            if (imgFile == null) {
                imgPath = ViewUtils.getResourceFromDrawable("default_finger.bmp").toString();
            } else {
                imgPath = imgFile.toURI().toString();
            }
            Image img = new Image(imgPath);
            imageView.setImage(img);
        });
    }

    private void initDeviceStatusError(String msg) {
        Platform.runLater(() -> {
            controllerHelper.initDeviceStatus(lblDeviceStatus, msg, ERROR.getColor());
            enableRHCaptureButton();
        });
    }

    private void initDeviceStatusSuccess() {
        Platform.runLater(() -> {
            controllerHelper.initDeviceStatus(lblDeviceStatus, "Device connected..", SUCCESS.getColor());
        });
    }

    //---
    private void disableRHCaptureButton() {
        Platform.runLater(() -> rhCapture.setDisable(true));
    }

    private void enableRHCaptureButton() {
        Platform.runLater(() -> rhCapture.setDisable(false));
    }

    private void disableLHCaptureButton() {
        Platform.runLater(() -> lhCapture.setDisable(true));
    }

    private void enableLHCaptureButton() {
        Platform.runLater(() -> lhCapture.setDisable(false));
    }

    private void disableLRThumbCaptureButton() {
        Platform.runLater(() -> lrThumbCapture.setDisable(true));
    }

    private void enableLRThumbCaptureButton() {
        Platform.runLater(() -> lrThumbCapture.setDisable(false));
    }

    private void enableRightHandResetButton() {
        Platform.runLater(() -> rhReset.setDisable(false));
    }

    private void disableRightHandResetButton() {
        Platform.runLater(() -> rhReset.setDisable(true));
    }

    private void disableLeftHandResetButton() {
        Platform.runLater(() -> lhReset.setDisable(true));
    }

    private void enableLeftHandResetButton() {
        Platform.runLater(() -> lhReset.setDisable(false));
    }

    private void disableLeftRightThumbResetButton() {
        Platform.runLater(() -> lrThumbReset.setDisable(true));
    }

    private void enableLeftRightThumbResetButton() {
        Platform.runLater(() -> lrThumbReset.setDisable(false));
    }



}
