package com.ba.fingerprint.utils;

import com.ba.fingerprint.utils.logger.MyLogger;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.util.Iterator;
import java.util.Objects;
import java.util.zip.DeflaterOutputStream;

public class FileCompress {

    public static File imageCompress(File inputImageFile) {
        OutputStream os = null;
        ImageOutputStream ios = null;
        ImageWriter writer = null;
        try {
            BufferedImage image = ImageIO.read(inputImageFile);
            File compressedImageFile = new File(inputImageFile.getAbsolutePath());
            os = Files.newOutputStream(compressedImageFile.toPath());
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
            writer = (ImageWriter) writers.next();
            ios = ImageIO.createImageOutputStream(os);
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(0.3f);  // Change the quality value you prefer [0.05]
            writer.write(null, new IIOImage(image, null, null), param);
        } catch (IOException ioException) {
            MyLogger.writeLog(FileCompress.class, ioException.getMessage());
        } finally {
            try {
                if (Objects.nonNull(os)) {
                    os.close();
                    os = null;
                }

                if (Objects.nonNull(ios)) {
                    ios.close();
                    ios = null;
                }

                if (Objects.nonNull(writer)) {
                    writer.dispose();
                    writer = null;
                }
            } catch (IOException exception) {
                MyLogger.writeLog(FileCompress.class, exception.getMessage());
            }
        }


        return inputImageFile;
    }

    public static File imageCompress(File inputImageFile, float compressQuality) {
        OutputStream os = null;
        ImageOutputStream ios = null;
        ImageWriter writer = null;
        try {
            BufferedImage image = ImageIO.read(inputImageFile);
            File compressedImageFile = new File(inputImageFile.getAbsolutePath());
            os = Files.newOutputStream(compressedImageFile.toPath());
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
            writer = (ImageWriter) writers.next();
            ios = ImageIO.createImageOutputStream(os);
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(compressQuality == 0 ? 1 : compressQuality);  // Change the quality value you prefer
            writer.write(null, new IIOImage(image, null, null), param);
        } catch (IOException ioException) {
            MyLogger.writeLog(FileCompress.class, ioException.getMessage());
        } finally {
            try {
                if (Objects.nonNull(os)) {
                    os.close();
                    os = null;
                }

                if (Objects.nonNull(ios)) {
                    ios.close();
                    ios = null;
                }

                if (Objects.nonNull(writer)) {
                    writer.dispose();
                    writer = null;
                }
            } catch (IOException exception) {
                MyLogger.writeLog(FileCompress.class, exception.getMessage());
            }
        }


        return inputImageFile;
    }
}

