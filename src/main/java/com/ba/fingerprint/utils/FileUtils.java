package com.ba.fingerprint.utils;

import com.ba.fingerprint.common.storage.FileConstant;
import com.ba.fingerprint.common.storage.ImageSaver;
import com.ba.fingerprint.exception.WebcamException;
import com.ba.fingerprint.utils.logger.MyLogger;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Base64;
import java.util.Objects;

public class FileUtils {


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

    public static String fileToBase64String(File file) throws IOException {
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
            MyLogger.writeLog(FileUtils.class, e.toString());
            return null;
        } finally {
            if (Objects.nonNull(fileInputStream)) {
                fileInputStream.close();
            }
        }
    }

    public static ByteArrayInputStream convertBase64Image(String base64Data){
        if(Objects.isNull(base64Data) || base64Data.isEmpty()){
            return null;
        }
        String[] parts = base64Data.split(",");
        String imageString = parts[1];

        byte[] imageData = Base64.getDecoder().decode(imageString);
        ByteArrayInputStream bis = new ByteArrayInputStream(imageData);
        return bis;
    }
}
