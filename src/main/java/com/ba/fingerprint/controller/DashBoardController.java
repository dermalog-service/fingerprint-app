package com.ba.fingerprint.controller;

import com.ba.fingerprint.MyApplication;
import com.ba.fingerprint.base.FileConstant;
import com.ba.fingerprint.base.FingerDeviceStatus;
import com.ba.fingerprint.base.InfoStatus;
import com.ba.fingerprint.callback.FetchDataStatus;
import com.ba.fingerprint.common.storage.ImageSaver;
import com.ba.fingerprint.enums.Constant;
import com.ba.fingerprint.exception.FingerprintException;
import com.ba.fingerprint.exception.SingnatureException;
import com.ba.fingerprint.interfaces.DermalogRunner;
import com.ba.fingerprint.interfaces.FingerprintStatus;
import com.ba.fingerprint.interfaces.SignatureStatus;
import com.ba.fingerprint.interfaces.SingnatureRunner;
import com.ba.fingerprint.model.remote.*;
import com.ba.fingerprint.scan.FingerNFIQScanner;
import com.ba.fingerprint.scan.FingerPrintConnector;
import com.ba.fingerprint.scan.SignatureTask;
import com.ba.fingerprint.utils.FileCompress;
import com.ba.fingerprint.utils.FileUtils;
import com.ba.fingerprint.utils.MessageText;
import com.ba.fingerprint.utils.ViewUtils;
import com.ba.fingerprint.utils.logger.MyLogger;
import com.dermalog.biometricpassportsdk.Device;
import com.dermalog.biometricpassportsdk.enums.NistFingerPosition;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamResolution;
import com.github.sarxos.webcam.WebcamUtils;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableEmitter;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Task;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.util.StringConverter;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.ba.fingerprint.base.InfoStatus.*;
import static com.ba.fingerprint.utils.MessageText.WEB_CAM_NOT_FONUND_MSG;

public class DashBoardController implements Initializable {

    private final CompositeDisposable compositeDisposable = new CompositeDisposable();
    private ControllerHelper controllerHelper;
    private RemoteDataHelper dataHelper;

    private FingerDeviceStatus fingerDeviceStatus;
    private Device device;
    @FXML
    private BorderPane basePanel;

    @FXML
    private VBox mainContentPane;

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
    private Label lblLRThumbCaptureStatus;

    @FXML
    private ImageView leftThumbImg;

    @FXML
    private ImageView righThumbImg;

    @FXML
    private Label lblVersionText;

    @FXML
    private TextField inputId;

    @FXML
    private Button btnCheck;

    @FXML
    private ImageView imgServer;

    @FXML
    private Button imageReset;

    @FXML
    private Button btnImgCapture;

    @FXML
    private ImageView imgWebCamCapturedImage;

    @FXML
    private Label lblErrorWebCam;

    @FXML
    private ProgressIndicator webcamProgressIndicator;

    @FXML
    private ProgressIndicator progressIndicator;

    @FXML
    private Button btnSignatureReset;

    @FXML
    private Button btnSignatureCapture;

    @FXML
    private ImageView imgSignature;
    @FXML
    private ImageView imgServerSignature;

    @FXML
    private Label lblSignatureCaptureStatus;

    @FXML
    private FlowPane imageCapturePane;

    @FXML
    private ComboBox<Citizen> comboCitizen;

    @FXML
    private Label lblNIDNo;
    @FXML
    private Label lblFatherName;

    @FXML
    private Label lblErrorServerImage;
    @FXML
    private Label lblErrorServerSignatureImage;

    private Observable<Object> rightHandCapture;
    private Observable<Object> leftHandCapture;
    private Observable<Object> leftRightThumbCapture;
    private Observable<Object> signatureCapture;
    private boolean webcamCaptureBtnFlag;

    private Webcam webcam;
    private boolean stopCamera = true;
    private final ObjectProperty<Image> imageProperty = new SimpleObjectProperty<Image>();
    private final BooleanProperty isVisibleWebcamErrorLbl = new SimpleBooleanProperty(false);
    private final BooleanProperty isVisibleWebcamProgressIndicator = new SimpleBooleanProperty(false);
    private final StringProperty webcamErrorMessage = new SimpleStringProperty();
    private final DoubleProperty width = new SimpleDoubleProperty();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dataHelper = new RemoteDataHelper();
        fingerDeviceStatus = new FingerDeviceStatus(false, "");
        controllerHelper = new ControllerHelper(progressIndicator, mainContentPane);
        controllerHelper.initVersionText(lblVersionText);
        checkFingerprintStatus();
        initBtnEvent();
        MyApplication.getPrimaryStage().setOnCloseRequest(we -> {
            MyLogger.writeLog(DashBoardController.class, "Stage is closing");
            checkFingerprintStatus();
            disposeWebCamCamera();
        });
        initObserver();
        initComboBox();

    }

    private void initObserver() {
        rightHandCapture = Observable.create(emitter -> {
            startCaptureForRightHand(emitter);
            emitter.onComplete();
        });
        leftHandCapture = Observable.create(emitter -> {
            startCaptureForLeftHand(emitter);
            emitter.onComplete();
        });

        leftRightThumbCapture = Observable.create(emitter -> {
            startCaptureForLefRightThumb(emitter);
            emitter.onComplete();
        });
        signatureCapture = Observable.create((emitter -> {
            startCaptureForSignature(emitter);
            emitter.onComplete();
        }));
    }

    private void initComboBox() {
        comboCitizen.setCellFactory(param -> new ListCell<Citizen>() {
            @Override
            protected void updateItem(Citizen citizen, boolean empty) {
                super.updateItem(citizen, empty);
                if (empty || citizen == null) {
                    setText(null);
                } else {
                    setText(citizen.getName());
                }
            }
        });

        comboCitizen.setConverter(new StringConverter<Citizen>() {
            @Override
            public String toString(Citizen citizen) {
                if (citizen == null) {
                    return null;
                } else {
                    return citizen.getName();
                }
            }

            @Override
            public Citizen fromString(String string) {
                return null;
            }
        });

        comboCitizen.valueProperty().addListener(new ChangeListener<Citizen>() {
            @Override
            public void changed(ObservableValue<? extends Citizen> observable, Citizen oldValue, Citizen newValue) {
                if (Objects.isNull(newValue)) {
                    MyLogger.writeLog(this.getClass(), "initComboBox :" + "Selected citizen :: " + newValue);
                    return;
                }
                MyLogger.writeLog(this.getClass(), "initComboBox :" + "Selected citizen :: " + newValue.getName());
                controllerHelper.setSelectedTrackNo(newValue.getTrackingNo());
                controllerHelper.setCitizenId(newValue.getCitizenId());
                webcamCaptureBtnFlag = true;
                viewResetTaskV2();
                initView();
                initServerImage(newValue);
                initSignatureServerImage(newValue);
                initNIDLabel(newValue);
            }
        });
    }

    private void initNIDLabel(Citizen citizen) {
        final String identificationType = Optional.ofNullable(citizen.getIdentificationType()).orElse("").toUpperCase();
        final String identityNumber = Optional.ofNullable(citizen.getIdentityNumber()).orElse("");
        final String NID = identificationType + ": " + identityNumber;
        final String FName = "Father's Name: " + Optional.ofNullable(citizen.getFatherName()).orElse("");

        updateLabelText(lblNIDNo, INFO, NID);
        updateLabelText(lblFatherName, INFO, FName);
    }

    private void initServerImage(Citizen newValue) {
        final String base64Photo = newValue.getBase64Photo();
        if (Objects.isNull(base64Photo) || base64Photo.isEmpty()) {
            updatePreviewImage(imgServer, null, true);
            lblErrorServerImage.setVisible(true);
            return;
        }
        lblErrorServerImage.setVisible(false);
        final ByteArrayInputStream byteArrayInputStream = FileUtils.convertBase64Image(base64Photo);
        Platform.runLater(() -> ImageSaver.saveServerCitizenImage(base64Photo));
        imgServer.setImage(new Image(byteArrayInputStream));
    }

    private void initSignatureServerImage(Citizen newValue) {
        final String base64Photo = newValue.getBase64Signature();
        if (Objects.isNull(base64Photo) || base64Photo.isEmpty()) {
            updatePreviewImage(imgServerSignature, null, true);
            lblErrorServerSignatureImage.setVisible(true);
            return;
        }
        lblErrorServerSignatureImage.setVisible(false);
        final ByteArrayInputStream byteArrayInputStream = FileUtils.convertBase64Image(base64Photo);
        Platform.runLater(() -> ImageSaver.saveServerSignatureImage(base64Photo));
        imgServerSignature.setImage(new Image(byteArrayInputStream));
    }

    private void resetServerImage() {
        updatePreviewImage(imgServer, null, true);
        lblErrorServerImage.setVisible(false);
    }

    private void resetServerSignatureImage() {
        updatePreviewImage(imgServerSignature, null, true);
        lblErrorServerSignatureImage.setVisible(false);
    }

    private void initView() {
        enableSignatureCaptureButton();
        enableLHCaptureButton();
        enableRHCaptureButton();
        enableLRThumbCaptureButton();

        lblErrorWebCam.visibleProperty().bind(isVisibleWebcamErrorLbl);
        lblErrorWebCam.textProperty().bind(webcamErrorMessage);
        webcamProgressIndicator.visibleProperty().bind(isVisibleWebcamProgressIndicator);
        isVisibleWebcamProgressIndicator.addListener(((observable, oldValue, newValue) -> {
            if (!newValue && webcamCaptureBtnFlag) {
                btnImgCapture.setDisable(false);
            }
        }));

        controllerHelper.visibleImageCaptureContainer(imageCapturePane);
        initializeWebCam();
    }


    private void initBtnEvent() {
        rhCapture.setOnAction(this::fingerAndSignatureCapture);
        rhReset.setOnAction(this::resetBtn);

        lhCapture.setOnAction(this::fingerAndSignatureCapture);
        lhReset.setOnAction(this::resetBtn);

        lrThumbCapture.setOnAction(this::fingerAndSignatureCapture);
        lrThumbReset.setOnAction(this::resetBtn);

        btnCheck.setOnAction(this::onClickCheckBtn);

        btnImgCapture.setOnAction(this::onClickImageCapture);
        imageReset.setOnAction(this::resetBtn);

        btnSignatureCapture.setOnAction(this::fingerAndSignatureCapture);
        btnSignatureReset.setOnAction(this::resetBtn);


        btnSubmit.setOnAction(event -> {
            AttendanceInfoRB attendanceInfoRB = controllerHelper.readyAttendInfoRBBean();
            String errorMsg = controllerHelper.isValidAttendanceRBData();
            if (!errorMsg.isEmpty()) {
                controllerHelper.dialogShow(errorMsg, Alert.AlertType.ERROR);
                return;
            }
            observeAttendanceSenderResponse(attendanceInfoRB);
        });

    }

    //API CALL
    private void observeAttendanceInfo(String trackNo) {
        TrackBean trackBean = new TrackBean();
        trackBean.setTrackingNo(trackNo);
        dataHelper.fetchAttendanceInfo(trackBean, new FetchDataStatus<AttendanceInfoResB>() {
            @Override
            public void loading(AttendanceInfoResB data) {
                controllerHelper.showProgress();
            }

            @Override
            public void success(AttendanceInfoResB data) {
                controllerHelper.hideProgress();

                if (Objects.isNull(data)) {
                    return;
                }
                AttendanceInfo attendanceInfo = data.getAttendanceInfo();
                if (Objects.isNull(attendanceInfo)) {
                    return;
                }

                List<Citizen> citizenList = attendanceInfo.getCitizenList();
                if (Objects.isNull(citizenList) || citizenList.isEmpty()) {
                    this.error("Data not found", null);

                    return;
                }

                List<Citizen> modifyCititzenList = citizenList.stream().map(m -> {
                    m.setTrackingNo(attendanceInfo.getTrackingNo());
                    return m;
                }).collect(Collectors.toList());

                initComboData(modifyCititzenList);
                viewResetTask();
            }

            @Override
            public void error(String msg, AttendanceInfoResB data) {
                controllerHelper.hideProgress();
                initComboData(new ArrayList<>());
                controllerHelper.dialogShow(msg, Alert.AlertType.ERROR);
                viewResetTask();
                inputId.setText("");
            }
        });
    }

    //API CALL
    private void observeAttendanceSenderResponse(AttendanceInfoRB attendanceInfoRB) {

        dataHelper.sendAttendanceInfo(attendanceInfoRB, new FetchDataStatus<SimpleResponse>() {
            @Override
            public void loading(SimpleResponse data) {
                controllerHelper.showProgress();
            }

            @Override
            public void success(SimpleResponse data) {
                controllerHelper.hideProgress();
                Object status = data.getStatus();
                if (Objects.isNull(status)) {
                    error("Fail to send attendance info.", null);
                    return;
                }

                if (!Objects.equals(status, "success")) {
                    error("Fail to send attendance info.", null);
                    return;
                }

                controllerHelper.dialogShow("Attendance info successfully submitted.");
                viewResetTask();
                initComboData(new ArrayList<>());
                inputId.setText("");
                webcamCaptureBtnFlag = false;
            }

            @Override
            public void error(String msg, SimpleResponse data) {
                controllerHelper.hideProgress();
                controllerHelper.dialogShow(msg, Alert.AlertType.ERROR);
            }
        });

    }


    //API CALL
    private void compareImage(File image1, File image2) {
        dataHelper.compareImage(image1, image2, new FetchDataStatus<CompareStatus>() {
            @Override
            public void loading(CompareStatus data) {
                controllerHelper.showProgress();
            }

            @Override
            public void success(CompareStatus data) {
                controllerHelper.hideProgress();
                final Boolean isMatch = Optional.ofNullable(data.getMatch()).orElse(false);
                final String result = Optional.ofNullable(data.getResult()).orElse("");
                if (!isMatch) {
                    error(result, null);
                }
            }

            @Override
            public void error(String msg, CompareStatus data) {
                controllerHelper.hideProgress();
                controllerHelper.setIsImgMatched(0);
                controllerHelper.dialogShow(msg, Alert.AlertType.ERROR);
            }
        });

    }


    //API CALL
    private void compareSignatureImage(File image1, File image2) {
        dataHelper.compareSignature(image1, image2, new FetchDataStatus<CompareStatus>() {
            @Override
            public void loading(CompareStatus data) {
                controllerHelper.showProgress();
            }

            @Override
            public void success(CompareStatus data) {
                controllerHelper.hideProgress();
                final Boolean isMatch = Optional.ofNullable(data.getMatch()).orElse(false);
                final String result = Optional.ofNullable(data.getResult()).orElse("");
                if (!isMatch) {
                    error(result, null);
                }
            }

            @Override
            public void error(String msg, CompareStatus data) {
                controllerHelper.hideProgress();
                controllerHelper.setIsSignMatched(0);
                controllerHelper.dialogShow(msg, Alert.AlertType.ERROR);
            }
        });

    }

    private void viewResetTask() {
        controllerHelper.setSelectedTrackNo(null);
        controllerHelper.setCitizenId(null);
        resetServerImage();
        resetServerSignatureImage();
        signatureResetTask();
        btnImgCapture.setDisable(true);
        rhResetTask();
        lhResetTask();
        lrThumbResetTask();
        disableLHCaptureButton();
        disableRHCaptureButton();
        disableLRThumbCaptureButton();
        disableSignatureCaptureButton();
        updateLabelText(lblNIDNo, NONE, "");
        updateLabelText(lblFatherName, NONE, "");
        webcamReset();
    }

    private void viewResetTaskV2() {
        signatureResetTask();
        btnImgCapture.setDisable(true);
        rhResetTask();
        lhResetTask();
        lrThumbResetTask();
        disableLHCaptureButton();
        disableRHCaptureButton();
        disableLRThumbCaptureButton();
        disableSignatureCaptureButton();
        updateLabelText(lblNIDNo, NONE, "");
        updateLabelText(lblFatherName, NONE, "");
    }


    private void initComboData(List<Citizen> citizenList) {
        Platform.runLater(() -> {
            comboCitizen.getItems().clear();
            if (citizenList.isEmpty()) {
                disableComboCitizen();
                return;
            }
            comboCitizen.getItems().addAll(citizenList);
            enableComboCitizen();
        });
    }

    private void enableComboCitizen() {
        Platform.runLater(() -> {
            comboCitizen.setDisable(false);
        });
    }

    private void disableComboCitizen() {
        Platform.runLater(() -> {
            comboCitizen.setDisable(true);
        });
    }


    private void onClickCheckBtn(ActionEvent actionEvent) {
        String trackNo = inputId.getText().trim();
        if (trackNo.isEmpty()) {
            controllerHelper.dialogShow("Please insert track no", Alert.AlertType.ERROR);
            return;
        }
        observeAttendanceInfo(trackNo);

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

        if (ID.equals(imageReset.getId())) {
            webcamReset();
            return;
        }

        if (ID.equals(btnSignatureReset.getId())) {
            signatureResetTask();
            return;
        }
    }

    private void dialogForConfirmation(String id) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        // alert.setTitle("Confirmation Dialog");
        alert.setHeaderText(null);
        alert.setContentText(MessageText.RESET_BUTTON_CLICK_CONFIRMATION_MSG);
        ButtonType yes = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(yes, no);

        //Deactivate Defaultbehavior for yes-Button:
        Button yesButton = (Button) alert.getDialogPane().lookupButton(yes);
        yesButton.setDefaultButton(false);

        //Activate Defaultbehavior for no-Button:
        Button noButton = (Button) alert.getDialogPane().lookupButton(no);
        noButton.setDefaultButton(true);


        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == yes) {
                handleResetTask(id);
            }
        }
    }

    private void rhResetTask() {
        controllerHelper.setAttendanceRightFingerprint(null);
        enableRHCaptureButton();
        disableRightHandResetButton();
        ImageSaver.deleteFiles(FileConstant.RIGHT_HAND_FINAL_PATH);
        ImageSaver.deleteFiles(FileConstant.RIGHT_HAND_PREVIEW_PATH);
        updateLabelText(lblRHCaptureStatus, NONE, null);
        updatePreviewImage(rhPreviewImg, null, true);
        updateRHFingerImages(new ArrayList<>());
        MyLogger.writeLog(DashBoardController.class, "RIGHT HAND RESET TASK SUCCESS");
    }

    private void lhResetTask() {
        controllerHelper.setAttendanceLeftFingerprint(null);
        enableLHCaptureButton();
        disableLeftHandResetButton();
        ImageSaver.deleteFiles(FileConstant.LEFT_HAND_FINAL_PATH);
        ImageSaver.deleteFiles(FileConstant.LEFT_HAND_PREVIEW_PATH);
        updateLabelText(lblLHCaptureStatus, NONE, null);
        updatePreviewImage(lhPreviewImg, null, true);
        updateLHFingerImages(new ArrayList<>());
        MyLogger.writeLog(DashBoardController.class, "LEFT HAND RESET TASK SUCCESS");
    }

    private void lrThumbResetTask() {
        controllerHelper.setAttendanceThumbFingerprint(null);
        enableLRThumbCaptureButton();
        disableLeftRightThumbResetButton();
        ImageSaver.deleteFiles(FileConstant.LEFT_RIGHT_THUMB_FINAL_PATH);
        ImageSaver.deleteFiles(FileConstant.LEFT_RIGHT_THUMB_PREVIEW_PATH);
        updateLabelText(lblLRThumbCaptureStatus, NONE, null);
        updatePreviewImage(lrThumbPreviewImg, null, true);
        updateLRThumbFingerImages(new ArrayList<>());
        MyLogger.writeLog(DashBoardController.class, "LEFT RIGHT THUMB RESET TASK SUCCESS");
    }

    private void signatureResetTask() {
        controllerHelper.setAttendanceSignature(null);
        enableSignatureCaptureButton();
        disableSignatureResetButton();
        ImageSaver.deleteFiles(FileConstant.SIGNATURE_IMAGE_FINAL_PATH);
        ImageSaver.deleteFiles(FileConstant.SIGNATURE_IMAGE_PREVIEW_PATH);
        updateLabelText(lblSignatureCaptureStatus, NONE, null);
        updatePreviewImage(imgSignature, null, true);
        MyLogger.writeLog(DashBoardController.class, "SIGNATURE RESET TASK SUCCESS");
    }


    private void checkFingerprintStatus() {
        try {
            this.device = FingerPrintConnector.openDevice(FingerPrintConnector.getBiometricPassportSdk());
            initDeviceStatusSuccess();
        } catch (Exception e) {
            if (e instanceof FingerprintException) {
                MyLogger.writeLog(DashBoardController.class, "Device status ::   " + e.getMessage());
                initDeviceStatusError(e.getMessage());
            }
        }
    }


    private void fingerAndSignatureCapture(ActionEvent actionEvent) {
        final Node source = (Node) actionEvent.getSource();
        final String ID = source.getId();

        if (fingerDeviceStatus.getIsBusy()) {
            MyLogger.writeLog(DashBoardController.class, fingerDeviceStatus.getCause());
            controllerHelper.dialogShow(fingerDeviceStatus.getCause());
            return;
        }

        if (ID.equals(rhCapture.getId())) {
            MyLogger.writeLog(DashBoardController.class, "CLICK ON RIGHT HAND CAPTURE BUTTON");
            subscribeAsRightHandCapture();
            return;
        }

        if (ID.equals(lhCapture.getId())) {
            MyLogger.writeLog(DashBoardController.class, "CLICK ON LEFT HAND CAPTURE BUTTON");
            subscribeAsLeftHandCapture();
            return;
        }

        if (ID.equals(lrThumbCapture.getId())) {
            MyLogger.writeLog(DashBoardController.class, "CLICK ON LEFT RIGHT THUMB CAPTURE BUTTON");
            subscribeAsLeftRightThumbCapture();
            return;
        }

        if (ID.equals(btnSignatureCapture.getId())) {
            signatureCapture();
            return;
        }

    }

    private void signatureCapture() {
        MyLogger.writeLog(DashBoardController.class, "CLICK ON SIGNATURE CAPTURE BUTTON");
        if (fingerDeviceStatus.getIsBusy()) {
            MyLogger.writeLog(DashBoardController.class, fingerDeviceStatus.getCause());
            controllerHelper.dialogShow(fingerDeviceStatus.getCause());
            return;
        }
        subscribeAsSignature();
    }


    private void subscribeAsRightHandCapture() {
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
                        MyLogger.writeLog(DashBoardController.class, "RIGHT HAND FINGER CAPTURE FAILURE");
                        compositeDisposable.clear();
                        enableRHCaptureButton();
                        errorTask(e);
                    }

                    @Override
                    public void onComplete() {
                        MyLogger.writeLog(DashBoardController.class, "RIGHT HAND FINGER CAPTURE SUCCESS");
                        compositeDisposable.clear();
                        enableRightHandResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(false, "");
                    }
                });
    }


    private void subscribeAsLeftHandCapture() {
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
                        MyLogger.writeLog(DashBoardController.class, "LEFT HAND FINGER CAPTURE FAILURE");
                        compositeDisposable.clear();
                        enableLHCaptureButton();
                        errorTask(e);
                    }

                    @Override
                    public void onComplete() {
                        MyLogger.writeLog(DashBoardController.class, "RIGHT HAND FINGER CAPTURE SUCCESS");
                        compositeDisposable.clear();
                        enableLeftHandResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(false, "");
                    }
                });
    }


    private void subscribeAsLeftRightThumbCapture() {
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
                        MyLogger.writeLog(DashBoardController.class, "RIGHT HAND FINGER CAPTURE FAILURE");
                        compositeDisposable.clear();
                        enableLRThumbCaptureButton();
                        errorTask(e);
                    }

                    @Override
                    public void onComplete() {
                        MyLogger.writeLog(DashBoardController.class, "RIGHT HAND FINGER CAPTURE SUCCESS");
                        compositeDisposable.clear();
                        enableLeftRightThumbResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(false, "");
                    }
                });
    }

    private void subscribeAsSignature() {
        signatureCapture.subscribeOn(Schedulers.io())
                .observeOn(Schedulers.computation())
                .subscribe(new Observer<Object>() {
                    @Override
                    public void onSubscribe(@NonNull Disposable d) {
                        compositeDisposable.add(d);
                        disableSignatureCaptureButton();
                        disableSignatureResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(true, MessageText.SINGNATURE_STATUS_CASE);
                    }

                    @Override
                    public void onNext(@NonNull Object o) {

                    }

                    @Override
                    public void onError(@NonNull Throwable e) {
                        MyLogger.writeLog(DashBoardController.class, "SIGNATURE CAPTURE FAILURE");
                        compositeDisposable.clear();
                        enableSignatureCaptureButton();
                        errorTask(e);
                    }

                    @Override
                    public void onComplete() {
                        MyLogger.writeLog(DashBoardController.class, "SIGNATURE CAPTURE SUCCESS");
                        compositeDisposable.clear();
                        enableSignatureResetButton();
                        fingerDeviceStatus = new FingerDeviceStatus(false, "");
                    }
                });
    }


    private void errorTask(Throwable e) {
        fingerDeviceStatus = new FingerDeviceStatus(false, "");
        if (e instanceof FingerprintException) {
            MyLogger.writeLog(DashBoardController.class, "Device status ::   " + e.getMessage());
            initDeviceStatusError(e.getMessage());
            return;
        }

        if (e instanceof SingnatureException) {
            updateLabelText(lblSignatureCaptureStatus, ERROR, e.getMessage());
            return;
        }
        MyLogger.writeLog(DashBoardController.class, e.toString());
    }


    private void startCaptureForRightHand(@NonNull ObservableEmitter<Object> emitter) {
        try {
            MyLogger.writeLog(DashBoardController.class, "device: start");
            DermalogRunner runner = new FingerNFIQScanner();
            runner.setOnRightHandFingerStatus(new FingerprintStatus() {
                @Override
                public void onStart(String message) {
                    initDeviceStatusSuccess();
                    updateLabelText(lblRHCaptureStatus, INFO, message);
                }

                @Override
                public void onPreview(File image) {
                    updateLabelText(lblRHCaptureStatus, INFO, "Please retry...");
                    updatePreviewImage(rhPreviewImg, image);
                }

                @Override
                public void onCompleted(List<File> images) {
                    MyLogger.writeLog(DashBoardController.class, "onComplete....");
                    updateRHFingerImages(images);
                    updateLabelText(lblRHCaptureStatus, SUCCESS, "Fingerprint successfully captured...");

                    final File file = controllerHelper.filterImageByImageName(images, FileConstant.RIGHT_HAND_FULL_IMAGE_NAME);
                    final String base64String = FileUtils.fileToBase64String(FileCompress.imageCompress(file));
                    controllerHelper.setAttendanceRightFingerprint(base64String);

                    runner.stopCapture();
                }

                @Override
                public void onError(FingerprintException connectException) {
                    emitter.onError(connectException);
                }
            });
            runner.start();
            MyLogger.writeLog(DashBoardController.class, "device: stop");
        } catch (Exception e) {
            emitter.onError(e);
        }
    }

    private void startCaptureForLeftHand(@NonNull ObservableEmitter<Object> emitter) {
        try {
            MyLogger.writeLog(DashBoardController.class, "device: start");
            DermalogRunner runner = new FingerNFIQScanner();
            runner.setOnLeftHandFingerStatus(new FingerprintStatus() {
                @Override
                public void onStart(String message) {
                    initDeviceStatusSuccess();
                    updateLabelText(lblLHCaptureStatus, INFO, message);
                }

                @Override
                public void onPreview(File image) {
                    updateLabelText(lblLHCaptureStatus, INFO, "Please retry...");
                    updatePreviewImage(lhPreviewImg, image);
                }

                @Override
                public void onCompleted(List<File> images) {
                    MyLogger.writeLog(DashBoardController.class, "onComplete....");
                    updateLHFingerImages(images);
                    updateLabelText(lblLHCaptureStatus, SUCCESS, "Fingerprint successfully captured...");

                    final File file = controllerHelper.filterImageByImageName(images, FileConstant.LEFT_HAND_FULL_IMAGE_NAME);
                    final String base64String = FileUtils.fileToBase64String(FileCompress.imageCompress(file));
                    controllerHelper.setAttendanceLeftFingerprint(base64String);

                    runner.stopCapture();
                }

                @Override
                public void onError(FingerprintException connectException) {
                    emitter.onError(connectException);
                }
            });
            runner.start();
            MyLogger.writeLog(DashBoardController.class, "device: stop");
        } catch (Exception e) {
            emitter.onError(e);
        }
    }

    private void startCaptureForLefRightThumb(@NonNull ObservableEmitter<Object> emitter) {
        try {
            MyLogger.writeLog(DashBoardController.class, "device: start");
            DermalogRunner runner = new FingerNFIQScanner();
            runner.setOnLeftRightThumbFingerStatus(new FingerprintStatus() {
                @Override
                public void onStart(String message) {
                    initDeviceStatusSuccess();
                    updateLabelText(lblLRThumbCaptureStatus, INFO, message);
                }

                @Override
                public void onPreview(File image) {
                    updateLabelText(lblLRThumbCaptureStatus, INFO, "Please retry...");
                    updatePreviewImage(lrThumbPreviewImg, image);
                }

                @Override
                public void onCompleted(List<File> images) {
                    MyLogger.writeLog(DashBoardController.class, "onComplete....");
                    updateLRThumbFingerImages(images);
                    updateLabelText(lblLRThumbCaptureStatus, SUCCESS, "Fingerprint successfully captured...");

                    final File image = controllerHelper.filterImageByImageName(images, FileConstant.LEFT_RIGHT_THUMB_FULL_IMAGE_NAME);
                    final String base64String = FileUtils.fileToBase64String(FileCompress.imageCompress(image));
                    controllerHelper.setAttendanceThumbFingerprint(base64String);

                    runner.stopCapture();
                }

                @Override
                public void onError(FingerprintException connectException) {
                    emitter.onError(connectException);
                }
            });
            runner.start();
            MyLogger.writeLog(DashBoardController.class, "device: stop");
        } catch (Exception e) {
            emitter.onError(e);
        }
    }


    private void startCaptureForSignature(ObservableEmitter<Object> emitter) {
        try {
            MyLogger.writeLog(DashBoardController.class, "device: start");
            SingnatureRunner runner = new SignatureTask();
            runner.setSignatureStatus(new SignatureStatus() {
                @Override
                public void onStart(String message) {
                    initDeviceStatusSuccess();
                    updateLabelText(lblSignatureCaptureStatus, INFO, message);
                }

                @Override
                public void onPreview(File image) {
                    updateLabelText(lblSignatureCaptureStatus, INFO, "Signature capturing...");
                    updatePreviewImage(imgSignature, image);
                }

                @Override
                public void onCompleted(File image) {
                    MyLogger.writeLog(DashBoardController.class, "onCompleted....");
                    updatePreviewImage(imgSignature, image);
                    updateLabelText(lblSignatureCaptureStatus, SUCCESS, "Signature successfully captured...");
                    File file = FileCompress.imageCompress(image);
                    final String base64String = FileUtils.fileToBase64String(file);
                    updatePreviewImage(imgSignature, image);
                    matchData(file, Constant.SIGNATURE_COMPARE);
                    controllerHelper.setAttendanceSignature(base64String);

                }

                @Override
                public void onError(SingnatureException singnatureException) {
                    emitter.onError(singnatureException);
                }
            });
            runner.start();
            MyLogger.writeLog(DashBoardController.class, "device: stop");
        } catch (Exception e) {
            emitter.onError(e);
        }
    }


    private void updateLabelText(Label label, InfoStatus infoStatus, String msg) {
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

    private void updatePreviewImage(ImageView imageView, File imgFile) {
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

    private void updatePreviewImage(ImageView imageView, File imgFile, boolean isPreview) {
        Platform.runLater(() -> {
            String imgPath;
            if (imgFile == null) {
                if (isPreview) {
                    imgPath = ViewUtils.getResourceFromDrawable("default_preview.bmp").toString();
                } else {
                    imgPath = ViewUtils.getResourceFromDrawable("default_finger.bmp").toString();
                }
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

    private void enableSignatureResetButton() {
        Platform.runLater(() -> btnSignatureReset.setDisable(false));
    }


    private void disableSignatureResetButton() {
        Platform.runLater(() -> btnSignatureReset.setDisable(true));
    }

    private void disableSignatureCaptureButton() {
        Platform.runLater(() -> btnSignatureCapture.setDisable(true));
    }

    private void enableSignatureCaptureButton() {
        Platform.runLater(() -> btnSignatureCapture.setDisable(false));
    }


    //image capture task start ...
    private void webcamReset() {
        controllerHelper.setAttendancePhoto(null);
        imageReset.setDisable(true);
        ImageSaver.deleteFiles(FileConstant.WEBCAM_IMAGE_FINAL_PATH);
        initializeWebCam();
        MyLogger.writeLog(this.getClass(), "Image reset successful..");
    }

    private void onClickImageCapture(ActionEvent actionEvent) {
        captureWebcamImage();
    }


    private void initializeWebCam() {

        Task<Void> webCamTask = new Task<Void>() {

            @Override
            protected Void call() throws Exception {

                if (webcam != null) {
                    disposeWebCamCamera();
                }

                webcam = Webcam.getDefault();
                if (webcam == null) {
                    MyLogger.writeLog(this.getClass(), "initializeWebCam :: Webcam not found");
                    Platform.runLater(() -> {
                        webcamErrorMessage.set(WEB_CAM_NOT_FONUND_MSG);
                        isVisibleWebcamErrorLbl.set(true);
                        imageProperty.set(new Image(ViewUtils.getResourceFromDrawable("default_preview.bmp").toString()));
                    });
                    return null;
                }

                Platform.runLater(() -> {
                            isVisibleWebcamErrorLbl.set(false);
                            isVisibleWebcamProgressIndicator.set(true);
                        }
                );
                webcam.setViewSize(WebcamResolution.VGA.getSize());
                webcam.open();
                startWebCamStream();
                return null;
            }
        };

        Thread webCamThread = new Thread(webCamTask);
        webCamThread.setDaemon(true);
        webCamThread.start();

        //  bottomCameraControlPane.setDisable(false);
        //  btnCamreaStart.setDisable(true);
    }

    private void captureWebcamImage() {
        btnImgCapture.setDisable(true);
        BufferedImage image = webcam.getImage();
        if (image == null) {
            btnImgCapture.setDisable(false);
            return;
        }
        stopCamera = true;
        String path = ImageSaver.gePath(FileConstant.WEBCAM_IMAGE_FINAL_PATH);
        File file = new File(path + "/face.png");
        WebcamUtils.capture(webcam, file);
        MyLogger.writeLog(this.getClass(), "webcam-capture Image path :: " + file.getAbsolutePath());
        imageReset.setDisable(false);
        File file1 = FileCompress.imageCompress(file, 0.8f);
        final String base64String = FileUtils.fileToBase64String(file1);
        controllerHelper.setAttendancePhoto(base64String);
        matchData(file1, Constant.IMAGE_COMPARE);

        MyLogger.writeLog(this.getClass(), "Image capture successfully..");
    }

    private void matchData(File currentImageFile, Constant constant) {
        try {
            switch (constant) {
                case IMAGE_COMPARE:
                    Boolean enableImageMatch = dataHelper.getConfigBean().getEnableImageMatch();
                    if (Objects.equals(enableImageMatch, Boolean.TRUE)) {
                        controllerHelper.setIsImgMatched(1);
                        compareImage(currentImageFile, ImageSaver.getServerCitizenImageFile());
                    }
                    break;
                case SIGNATURE_COMPARE:
                    Boolean enableSignatureMatch = dataHelper.getConfigBean().getEnableSignatureMatch();
                    if (Objects.equals(enableSignatureMatch, Boolean.TRUE)) {
                        controllerHelper.setIsSignMatched(1);
                        compareSignatureImage(currentImageFile, ImageSaver.getServerSignatureImageFile());
                    }
                    break;
            }

        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }


    protected void startWebCamStream() {

        stopCamera = false;

        Task<Void> task = new Task<Void>() {

            @Override
            protected Void call() throws Exception {

                final AtomicReference<WritableImage> ref = new AtomicReference<>();
                BufferedImage img = null;

                while (!stopCamera) {
                    try {
                        if ((img = webcam.getImage()) != null) {
                            ref.set(SwingFXUtils.toFXImage(img, ref.get()));
                            img.flush();
                            Platform.runLater(() -> {
                                if (isVisibleWebcamProgressIndicator.get()) {
                                    isVisibleWebcamProgressIndicator.set(false);
                                }
                            });
                            Platform.runLater(new Runnable() {

                                @Override
                                public void run() {
                                    imageProperty.set(ref.get());
                                }
                            });
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                return null;
            }
        };

        Thread th = new Thread(task);
        th.setDaemon(true);
        th.start();
        imgWebCamCapturedImage.imageProperty().bind(imageProperty);

    }


    protected void disposeWebCamCamera() {
        stopCamera = true;
        if (webcam != null) {
            webcam.close();
        }
    }

    protected void startWebCamCamera() {
        stopCamera = false;
        startWebCamStream();
    }


    protected void stopWebCamCamera() {
        stopCamera = true;
    }


}
