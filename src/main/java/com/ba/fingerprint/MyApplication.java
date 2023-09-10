package com.ba.fingerprint;

import com.ba.fingerprint.base.AppConstants;
import com.ba.fingerprint.callback.FetchDataStatus;
import com.ba.fingerprint.common.storage.ImageSaver;
import com.ba.fingerprint.model.ConfigBean;
import com.ba.fingerprint.model.User;
import com.ba.fingerprint.utils.AppUtils;
import com.ba.fingerprint.utils.FileUtils;
import com.ba.fingerprint.utils.PageLoader;
import com.ba.fingerprint.utils.ViewUtils;
import com.ba.fingerprint.utils.lacalization.AppLanguage;
import com.ba.fingerprint.utils.logger.MyLogger;
import com.ba.fingerprint.utils.system.SystemInfo;
import com.ba.fingerprint.controller.RemoteDataHelper;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.Locale;

public class MyApplication extends javafx.application.Application {
    private static Stage primaryStage;
    private final Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();


    @Override
    public void start(Stage stage) throws Exception {
        MyApplication.primaryStage = stage;
        primaryStage.setTitle("ATTENDANCE APPLICATION");
    //    primaryStage.getIcons().add(new Image(ViewUtils.getResourceFromDrawable("image/logo/logo.png").toString()));
         viewConfigure(stage);

          PageLoader.loadDashboardPage(stage);

        //   PageLoader.loadDemoPage(stage);


    }


    private void viewConfigure(Stage stage) {
//        stage.initStyle(StageStyle.TRANSPARENT);
//        stage.setX(visualBounds.getMinX());//visualBounds.getMinX()
//        stage.setY(visualBounds.getMinY());//visualBounds.getMinY()
//        stage.setWidth(1920);//visualBounds.getWidth()
//        stage.setHeight(1080);//visualBounds.getHeight()
  //      primaryStage.setFullScreen(true);
        stage.setResizable(false);
    }


    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        try {
            ImageSaver.initDirectories();
            ImageSaver.flushImageSaver();
            AppUtils.initConfigFile();
            ConfigBean configBean = AppUtils.loadConfigFile();
            AppConstants.setBaseUrl(configBean.getBaseUrl());
            AppConstants.setBaseUrlForImageMatch(configBean.getBaseUrlForImageMatch());
        } catch (Exception e) {
           MyLogger.writeLog(MyApplication.class,"main:: "+e.getMessage());
           dialogShow(e.getMessage(), Alert.AlertType.ERROR);
           return;
        }
        MyLogger.writeLog(MyApplication.class, "Application is running....");
        SystemInfo.printSystemInfo();
        AppLanguage.setLocale(Locale.US);
        launch(args);
        MyLogger.writeLog(MyApplication.class, "Application is stopped....");
    }

    public static void dialogShow(String msg, Alert.AlertType alertType) {
        Platform.runLater(() -> {
            Alert alert = new Alert(alertType);
            alert.setTitle(null);
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
        });
    }

}
