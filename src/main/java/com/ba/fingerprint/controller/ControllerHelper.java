package com.ba.fingerprint.controller;

import com.ba.fingerprint.data.AppConstants;
import com.ba.fingerprint.utils.ViewUtils;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Label;
import javafx.scene.paint.Paint;

import java.io.File;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ControllerHelper {
    final StringProperty versionText = new SimpleStringProperty(AppConstants.VERSION_TEXT);

    public String getVersionText() {
        return versionText.get();
    }

    public StringProperty versionTextProperty() {
        return versionText;
    }

    public void setVersionText(String versionText) {
        this.versionText.set(versionText);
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

    public void initVersionText(Label versionLabel){
        Platform.runLater(()-> versionLabel.textProperty().bind(versionText));
    }
}
