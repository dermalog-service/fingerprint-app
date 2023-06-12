package com.ba.fingerprint.controller;

import com.ba.fingerprint.MyApplication;
import com.ba.fingerprint.exception.FingerPrintConnectException;
import com.ba.fingerprint.interfaces.DermalogRunner;
import com.ba.fingerprint.interfaces.FingerprintStatus;
import com.ba.fingerprint.scan.FingerNFIQScanner;
import com.ba.fingerprint.scan.FingerPrintConnector;
import com.dermalog.biometricpassportsdk.BiometricPassportException;
import com.dermalog.biometricpassportsdk.Device;
import com.dermalog.biometricpassportsdk.enums.NistFingerPosition;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableEmitter;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class HomePageSceneController implements Initializable {
    private final CompositeDisposable compositeDisposable = new CompositeDisposable();
    private ControllerHelper controllerHelper;
    private Device device;
    @FXML
    private BorderPane basePanel;

    @FXML
    private Label lblDeviceStatus;

    @FXML
    private Button rhReset;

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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        controllerHelper = new ControllerHelper();
        checkFingerprintStatus();

        initBtnEvent();
        MyApplication.getPrimaryStage().setOnCloseRequest(we -> {
            System.out.println("Stage is closing");
            checkFingerprintStatus();
        });
    }

    private void initBtnEvent() {
        rhCapture.setOnAction(this::capture);
    }


    private void checkFingerprintStatus() {
        try {
            this.device = FingerPrintConnector.openDevice(FingerPrintConnector.getBiometricPassportSdk());
            controllerHelper.initDeviceStatus(lblDeviceStatus, "Device connected..", "#08f834");
        } catch (Exception e) {
            if (e instanceof FingerPrintConnectException) {
                System.out.println("Device status ::   " + e.getMessage());
                controllerHelper.initDeviceStatus(lblDeviceStatus, e.getMessage(), "CD1818");
            }
        }
    }


    private void capture(ActionEvent actionEvent) {
        final Node source = (Node) actionEvent.getSource();
        final String ID = source.getId();
        if (ID.equals(rhCapture.getId())) {
            rhCapture.setDisable(true);
            Observable<Object> objectObservable = Observable.create(new ObservableOnSubscribe<Object>() {
                @Override
                public void subscribe(@NonNull ObservableEmitter<Object> emitter) throws Throwable {
                    captureStart(emitter);
                    emitter.onComplete();
                }
            });


            objectObservable
                    .subscribeOn(Schedulers.io())
                    .observeOn(Schedulers.computation())
                    .subscribe(new Observer<Object>() {
                        @Override
                        public void onSubscribe(@NonNull Disposable d) {
                            System.out.println("ssssss");
                            compositeDisposable.add(d);
                            rhCapture.setDisable(true);
                        }

                        @Override
                        public void onNext(@NonNull Object o) {

                        }

                        @Override
                        public void onError(@NonNull Throwable e) {
                            System.out.println("error");
                            compositeDisposable.clear();
                            if (e instanceof FingerPrintConnectException) {
                                System.out.println("Device status ::   " + e.getMessage());
                                errorStatus(e.getMessage());
                                return;
                            }
                            e.printStackTrace();
                        }

                        @Override
                        public void onComplete() {
                            System.out.println("success...");
                            rhCapture.setDisable(false);
                            compositeDisposable.clear();
                        }
                    });

        }

    }

    private void captureStart(@NonNull ObservableEmitter<Object> emitter) {
        try {
            System.out.println("ssss: start");
            DermalogRunner runner = new FingerNFIQScanner();
            runner.setOnRightHandFingerStatus(new FingerprintStatus() {
                @Override
                public void onPreview(File image) {
                    Image img = new Image(image.toURI().toString());
                    updateRHPreviewImage(img);
                }

                @Override
                public void onCompleted(List<File> images) {
                    System.out.println("onComplete....");
                    updateRHFingerImages(images);
                    try {
                        runner.stopCapture();
                    } catch (BiometricPassportException e) {
                        emitter.onError(e);
                    }
                }
            });
            runner.start();
            System.out.println("ssss: start end");
        } catch (Exception e) {
            emitter.onError(e);
        }
    }

    private void updateRHFingerImages(List<File> images) {
        Platform.runLater(() -> {
            rhLittleImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.RIGHT_LITTLE.toString())));
            rhRingImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.RIGHT_RING.toString())));
            rhMiddleImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.RIGHT_MIDDLE.toString())));
            rhIndexImg.setImage(new Image(controllerHelper.getFPImage(images, NistFingerPosition.RIGHT_INDEX.toString())));
        });

    }

    private void updateRHPreviewImage(Image img) {
        Platform.runLater(() -> rhPreviewImg.setImage(img));
    }

    private void errorStatus(String msg) {
        Platform.runLater(() -> {
            controllerHelper.initDeviceStatus(lblDeviceStatus, msg, "CD1818");
            rhCapture.setDisable(false);
        });


    }


}
