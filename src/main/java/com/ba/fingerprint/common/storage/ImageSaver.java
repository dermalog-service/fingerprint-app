package com.ba.fingerprint.common.storage;

import com.ba.fingerprint.base.FileConstant;
import com.ba.fingerprint.common.ConsolePrinter;
import com.dermalog.biometricpassportsdk.utils.BufferedImageUtil;
import com.dermalog.biometricpassportsdk.wrapped.BitmapInfoHeaderData;
import com.dermalog.biometricpassportsdk.wrapped.arguments.ImageArgument;
import javafx.scene.image.ImageView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.Objects;

import static com.ba.fingerprint.base.FileConstant.SERVER_CITIZEN_IMAGE_NAME;
import static com.ba.fingerprint.base.FileConstant.SERVER_SIGNATURE_IMAGE_NAME;

public class ImageSaver {

    public static SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss_SS");
    public static SimpleDateFormat LOG_FORMAT = new SimpleDateFormat("yyyy-MM-dd :: HH:mm:ss:SS");

    public static String IMAGE_SUFFIX = ".png";
    public static String HOME_PATH;

    static {
        try {
            HOME_PATH = ResourceFileInformation.createUserDir();
        } catch (IOException exc) {
            // TODO Auto-generated catch block
            exc.printStackTrace();
        }
    }

    private static File saveFolder = new File(HOME_PATH);

    public static void setSaveFolder(File folder) {
        if (null != folder && folder.isDirectory()) {
            saveFolder = folder;
        }
        throw new IllegalArgumentException("Given File " + folder + " must be a Folder!");
    }

    private static void checkSaveFolder() throws IOException {
        if (!saveFolder.exists()) {
            if (!saveFolder.mkdirs())
                throw new IOException("Unable to create directory: " + saveFolder.toString());
        }
    }


    public static File writeBytes(String name, byte[] bytes, String suffix) throws IOException {
        checkSaveFolder();
        //  File f = new File(saveFolder, name + "_" + DATE_FORMAT.format(new Date()) + suffix);
        File f = new File(saveFolder, name + suffix);
        writeBytes(f, bytes);
        return f;
    }

    static void writeBytes(File file, byte[] data) throws IOException {
        FileOutputStream fos = new FileOutputStream(file);
        try {
            fos.write(data);
        } finally {
            fos.close();
        }
    }

    public static File writeBitmapBytes(String name, byte[] bytes) throws IOException {
        return writeBytes(name, bytes, IMAGE_SUFFIX);
    }

    public static File writeBitmapInfoHeaderData(String name, BitmapInfoHeaderData data) throws IOException {
        byte[] bitmapFile = BufferedImageUtil.bytesFromInfoHeader(data);
        File f = writeBitmapBytes(name, bitmapFile);
        ConsolePrinter.print("Bitmap written to: " + f.getAbsolutePath());
        return f;
    }

    public static File writeBitmapInfoHeaderData(String subFolder, String name, BitmapInfoHeaderData data) throws IOException {
        checkSaveFolder();
        File dir = new File(saveFolder, subFolder);
        if (dir.exists()) {
            if (!dir.isDirectory())
                throw new IOException("path exists");
        } else {
            dir.mkdirs();
        }

        //convert BitmapInfoHeaderData to Bitmap file
        byte[] bitmapFile = BufferedImageUtil.bytesFromInfoHeader(data);

        //save file
        File f = new File(dir, name + IMAGE_SUFFIX);
        writeBytes(f, bitmapFile);
        ConsolePrinter.print("Bitmap written to: " + f.getAbsolutePath());
        return f;
    }

    public static String createSubFolderName() {
        return DATE_FORMAT.format(new Date());
    }

    public static void initDirectories() throws IOException {
        initPath(FileConstant.RIGHT_HAND_PREVIEW_PATH);
        initPath(FileConstant.RIGHT_HAND_FINAL_PATH);
        initPath(FileConstant.LEFT_HAND_PREVIEW_PATH);
        initPath(FileConstant.LEFT_HAND_FINAL_PATH);
        initPath(FileConstant.LEFT_RIGHT_THUMB_PREVIEW_PATH);
        initPath(FileConstant.LEFT_RIGHT_THUMB_FINAL_PATH);
        initPath(FileConstant.LOG_FOLDER);
        initPath(FileConstant.CONFIGURE_FOLDER);

        initPath(FileConstant.WEBCAM_IMAGE_PREVIEW_PATH);
        initPath(FileConstant.WEBCAM_IMAGE_FINAL_PATH);
        initPath(FileConstant.IMAGE_SERVER_PATH);

        initPath(FileConstant.SIGNATURE_IMAGE_FINAL_PATH);
        initPath(FileConstant.SIGNATURE_IMAGE_PREVIEW_PATH);
        initPath(FileConstant.SIGNATURE_SERVER_PATH);
        System.out.println("All required path successfully created");
    }

    static ImageView imageView;

    private static File initPath(String subFolder) throws IOException {
        checkSaveFolder();
        File dir = new File(saveFolder, subFolder);
        if (dir.exists()) {
            if (!dir.isDirectory())
                throw new IOException("path exists");
        } else {
            dir.mkdirs();
        }
        return dir;
    }

    public static String gePath(String subPath) {
        File dir = new File(saveFolder, subPath);
        if (dir.exists()) {
            return dir.getPath();
        }
        return "";
    }

    public static boolean flushImageSaver() {
        deleteFiles(FileConstant.LEFT_RIGHT_THUMB_PREVIEW_PATH);
        deleteFiles(FileConstant.LEFT_RIGHT_THUMB_FINAL_PATH);
        deleteFiles(FileConstant.RIGHT_HAND_PREVIEW_PATH);
        deleteFiles(FileConstant.RIGHT_HAND_FINAL_PATH);
        deleteFiles(FileConstant.LEFT_HAND_PREVIEW_PATH);
        deleteFiles(FileConstant.LEFT_HAND_FINAL_PATH);

        deleteFiles(FileConstant.WEBCAM_IMAGE_PREVIEW_PATH);
        deleteFiles(FileConstant.WEBCAM_IMAGE_FINAL_PATH);
        deleteFiles(FileConstant.SIGNATURE_IMAGE_FINAL_PATH);
        deleteFiles(FileConstant.SIGNATURE_IMAGE_PREVIEW_PATH);
        deleteFiles(FileConstant.IMAGE_SERVER_PATH);
        deleteFiles(FileConstant.SIGNATURE_SERVER_PATH);

        return true;
    }

    public static boolean deleteFiles(String directoryPath) {
        File dir = new File(saveFolder, directoryPath);
        if (!dir.exists()) {
            throw new RuntimeException("directory not found");
        }
        if (!dir.isDirectory()) {
            throw new RuntimeException("directory not found");
        }
        File[] files = dir.listFiles();
        if (Objects.isNull(files)) {
            return true;
        }
        for (File file : files) {
            if (!file.isDirectory()) {
                file.delete();
            }
        }
        return true;
    }


    public static File saveImage(String path, String fileName, ImageArgument image) {
        if (null != image) {
            try {
                return writeBitmapInfoHeaderData(path, fileName, image.bitmapInfoHeaderData());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return null;
    }

    public static File saveImage(String path, String fileName, BitmapInfoHeaderData image) {
        try {
            return writeBitmapInfoHeaderData(path, fileName, image);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public static void saveServerSignatureImage(final String base64Data) {
        File output;
        byte[] image;
        BufferedImage bufferedImage = null;
        try {
            if(base64Data == null|| base64Data.isEmpty()){
                return;
            }
            String[] parts = base64Data.split(",");
            String base64Image = parts[1];
            output = new File(ImageSaver.HOME_PATH, FileConstant.SIGNATURE_SERVER_PATH + File.separator + SERVER_SIGNATURE_IMAGE_NAME);
            image = Base64.getDecoder().decode(base64Image);
            ByteArrayInputStream bis = new ByteArrayInputStream(image);
            bufferedImage = ImageIO.read(bis);
            bis.close();
            ImageIO.write(bufferedImage, "png", output);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            output = null;
            image = null;
        }
    }

    public static File getServerSignatureImageFile(){
        return new File(ImageSaver.HOME_PATH, FileConstant.SIGNATURE_SERVER_PATH + File.separator + SERVER_SIGNATURE_IMAGE_NAME);
    }

    public static File getServerCitizenImageFile(){
        return new File(ImageSaver.HOME_PATH, FileConstant.IMAGE_SERVER_PATH + File.separator + SERVER_CITIZEN_IMAGE_NAME);
    }

    public static void saveServerCitizenImage(final String base64Data) {
        File output;
        byte[] image;
        BufferedImage bufferedImage = null;
        try {
            if(base64Data == null|| base64Data.isEmpty()){
                return;
            }
            String[] parts = base64Data.split(",");
            String base64Image = parts[1];
            output = new File(ImageSaver.HOME_PATH, FileConstant.IMAGE_SERVER_PATH + File.separator + SERVER_CITIZEN_IMAGE_NAME);
            image = Base64.getDecoder().decode(base64Image);
            ByteArrayInputStream bis = new ByteArrayInputStream(image);
            bufferedImage = ImageIO.read(bis);
            bis.close();
            ImageIO.write(bufferedImage, "png", output);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            output = null;
            image = null;
        }
    }


}
