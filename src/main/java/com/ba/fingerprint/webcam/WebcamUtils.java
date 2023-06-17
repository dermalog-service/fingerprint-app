package com.ba.fingerprint.webcam;

import com.ba.fingerprint.common.storage.FileConstant;
import com.ba.fingerprint.common.storage.ImageSaver;
import com.ba.fingerprint.exception.WebcamException;
import com.ba.fingerprint.utils.logger.MyLogger;
import com.github.sarxos.webcam.Webcam;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Base64;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WebcamUtils {


    public static File convertBufferImageToFile(BufferedImage image) {
        final String previewPath = ImageSaver.gePath(FileConstant.WEBCAM_IMAGE_FINAL_PATH);
        if (Objects.isNull(previewPath) || previewPath.isEmpty()) {
            throw new WebcamException("Invalid file path");
        }
        try {
            File file = new File(previewPath + "/face.png");
            ImageIO.write(image, "PNG", file);
            return file;
        } catch (IOException e) {
            throw new WebcamException("Could not generate image file.");
        }
    }

    public String fileToBase64String(File file) throws IOException {
        if (file == null) {
            throw new FileNotFoundException("File not found");
        }
        FileInputStream fileInputStream = null;
        try {
            fileInputStream = new FileInputStream(file);
            byte[] imageData = new byte[(int) file.length()];
            fileInputStream.read(imageData);
            return Base64.getEncoder().encodeToString(imageData);
        } catch (IOException e) {
            MyLogger.writeLog(this.getClass(), e.toString());
            return null;
        } finally {
            if (Objects.nonNull(fileInputStream)) {
                fileInputStream.close();
            }
        }
    }
}
