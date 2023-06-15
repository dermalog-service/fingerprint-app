package com.ba.fingerprint.webcam;

import com.ba.fingerprint.exception.WebcamException;
import com.ba.fingerprint.utils.logger.MyLogger;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.ImageView;
import lombok.Getter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Base64;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

@Getter
public class WebcamTask extends Thread {
    private WebcamStatus webcamStatus;
    private ImageView imageView;
    private WebcamPanel webcamPanel;
    private Webcam webcam;


    public WebcamTask(Webcam webcam,WebcamPanel webcamPanel, ImageView imageView) {
        this.imageView = imageView;
        this.webcam = webcam;
        this.webcamPanel = webcamPanel;
        setDefultWebPannelConfigure();
    }


    private void setDefultWebPannelConfigure() {
        webcamPanel.setFPSDisplayed(true);
      //  webcamPanel.setDisplayDebugInfo(true);
      //  webcamPanel.setImageSizeDisplayed(true);
      //  webcamPanel.setMirrored(true);
    }

    @Override
    public void run() {
        super.run();
        webcamPanel = new WebcamPanel(webcam);

        MyLogger.writeLog(Thread.class, "webcamPanelStart");
        webcamPanel.start();
        while (!Thread.interrupted()) {
            BufferedImage image = webcam.getImage();
            if (Objects.isNull(image)) {
                return;
            }
            Platform.runLater(() -> {
                imageView.setImage(SwingFXUtils.toFXImage(webcam.getImage(), null));
            });
        }
        MyLogger.writeLog(Thread.class, "webcamPanelStop");
        webcamPanel.stop();

    }

    private void scanFace() {
        if (webcam == null) {
            return;
        }

        BufferedImage image = webcam.getImage();

    }

    public void setOnWebcamStatus(WebcamStatus onWebcamStatus) {
        this.webcamStatus = onWebcamStatus;
    }
}
