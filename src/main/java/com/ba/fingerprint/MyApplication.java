package com.ba.fingerprint;

import com.ba.fingerprint.callback.FetchDataStatus;
import com.ba.fingerprint.common.storage.ImageSaver;
import com.ba.fingerprint.exception.WebcamException;
import com.ba.fingerprint.model.User;
import com.ba.fingerprint.utils.PageLoader;
import com.ba.fingerprint.utils.lacalization.AppLanguage;
import com.ba.fingerprint.utils.logger.MyLogger;
import com.ba.fingerprint.utils.system.SystemInfo;
import com.ba.fingerprint.viewmodel.HomeViewModel;
import com.ba.fingerprint.webcam.WebcamFactory;
import com.ba.fingerprint.webcam.WebcamStatus;
import com.ba.fingerprint.webcam.WebcamTask;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;
import com.sun.javafx.scene.CameraHelper;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.scene.Camera;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Locale;

public class MyApplication extends javafx.application.Application {
    private static Stage primaryStage;
    private final Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();


    @Override
    public void start(Stage stage) throws Exception {
        MyApplication.primaryStage = stage;
        primaryStage.setTitle("FINGER PRINT APPLICATION");

        // viewConfigure(stage);

        //  PageLoader.loadHomePage(stage);

        //   PageLoader.loadDemoPage(stage);
        webCam(stage);

    }

    private void webCam(Stage stage) {
//        Webcam webcam = Webcam.getDefault();
//        webcam.setViewSize(WebcamResolution.VGA.getSize());
//
//        WebcamPanel webcamPanel = new WebcamPanel(webcam);
//        webcamPanel.setFPSDisplayed(true);
//        webcamPanel.setDisplayDebugInfo(true);
//        webcamPanel.setImageSizeDisplayed(true);
//        webcamPanel.setMirrored(true);

        ImageView imageView = new ImageView();
        imageView.setFitWidth(1080);
        imageView.setFitHeight(800);

        StackPane root = new StackPane();
        root.getChildren().add(imageView);

        primaryStage.setScene(new Scene(root));
        primaryStage.show();

//        Thread webcamThread = new Thread(() -> {
//            MyLogger.writeLog(Thread.class,"webcamPanelStart");
//            webcamPanel.start();
//            while (!Thread.interrupted()) {
//                imageView.setImage(SwingFXUtils.toFXImage(webcam.getImage(), null));
//            }
//            MyLogger.writeLog(Thread.class,"webcamPanelStop");
//            webcamPanel.stop();
//        });

//        webcamThread.setDaemon(true);
//        webcamThread.start();

        Webcam webcam = Webcam.getDefault();

        if (webcam != null) {
           // webcam.setViewSize(WebcamResolution.VGA.getSize());
            WebcamPanel webcamPanel = new WebcamPanel(webcam);
            Platform.runLater(() -> {
                WebcamTask webcamTask = new WebcamTask(webcam,webcamPanel,imageView);
                webcamTask.start();
            });
        }


    }

    final WebcamStatus status = new WebcamStatus() {

        @Override
        public void onPreview(BufferedImage image) {
            System.out.println("OnPreview");
        }

        @Override
        public void onCapture(BufferedImage image) {

        }

        @Override
        public void onError(WebcamException webcamException) {
            MyLogger.writeLog(WebcamStatus.class, webcamException.getMessage());
        }
    };




    private void viewConfigure(Stage stage) {
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setX(visualBounds.getMinX());//visualBounds.getMinX()
        stage.setY(visualBounds.getMinY());//visualBounds.getMinY()
        stage.setWidth(1920);//visualBounds.getWidth()
        stage.setHeight(1080);//visualBounds.getHeight()
//        primaryStage.setFullScreen(true);
        stage.setMaximized(true);
    }


    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        try {
            ImageSaver.initDirectories();
            ImageSaver.flushImageSaver();
        } catch (Exception e) {
            e.printStackTrace();
        }
        //  testApi();


        MyLogger.writeLog(MyApplication.class, "Application is running....");
        SystemInfo.printSystemInfo();
        AppLanguage.setLocale(Locale.US);
        launch(args);
        MyLogger.writeLog(MyApplication.class, "Application is stopped....");

    }

    private static void testApi() {
        HomeViewModel homeViewModel = new HomeViewModel();
        homeViewModel.fetchUserData(1, new FetchDataStatus<User>() {
            @Override
            public void loading(User data) {
                MyLogger.writeLog(MyApplication.class, "loading==> " + data);
            }

            @Override
            public void success(User data) {
                MyLogger.writeLog(MyApplication.class, "success==> " + data);
            }

            @Override
            public void error(String msg, User data) {
                MyLogger.writeLog(MyApplication.class, "error==> " + msg);

            }
        });

//        homeViewModel.fetchUserDataSimple(1, new FetchDataStatus<User>() {
//            @Override
//            public void loading(User data) {
//                MyLogger.writeLog("Simple.loading==> "+data);
//            }
//
//            @Override
//            public void success(User data) {
//                MyLogger.writeLog("Simple.success==> "+data);
//            }
//
//            @Override
//            public void error(String msg, User data) {
//                MyLogger.writeLog("Simple.error==> "+msg);
//
//            }
//        });
    }
}