package com.ba.fingerprint.controller;

import com.ba.fingerprint.utils.ViewUtils;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.ba.fingerprint.data.AppConstants.versionText;

public class ControllerHelper {
    private ProgressIndicator progressIndicator;
    private VBox mainContentPane;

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

    public void visibleImageCaptureContainer(FlowPane imageCapturePane){
        Platform.runLater(()->{
            imageCapturePane.setVisible(true);
        });
    }


    public void hideImageCaptureContainer(FlowPane imageCapturePane){
        Platform.runLater(()->{
            imageCapturePane.setVisible(false);
        });
    }


}
