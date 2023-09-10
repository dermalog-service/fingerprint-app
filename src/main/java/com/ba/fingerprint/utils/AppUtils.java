package com.ba.fingerprint.utils;

import com.ba.fingerprint.base.AppConstants;
import com.ba.fingerprint.base.FileConstant;
import com.ba.fingerprint.common.storage.ImageSaver;
import com.ba.fingerprint.model.ConfigBean;
import com.google.gson.Gson;

import java.io.*;
import java.util.Optional;

public class AppUtils {
    public static final String APP_CONFIG  = "app_config.json";
    private AppUtils() {
    }


    public static void initConfigFile() throws IOException {
        File configFile = new File(ImageSaver.HOME_PATH+"\\"+FileConstant.CONFIGURE_FOLDER+"\\"+APP_CONFIG);
        if (configFile.exists()) {
            return;
        }
        writeDefaultDataIntoConfigFile(configFile);
    }

    private static void writeDefaultDataIntoConfigFile(File configFile) {
        final ConfigBean configBean = ConfigBean.builder()
                .baseUrl(AppConstants.getBaseUrl())
                .baseUrlForImageMatch(AppConstants.getBaseUrlForImageMatch())
                .enableSignatureMatch(Boolean.TRUE)
                .enableImageMatch(Boolean.TRUE)
                .build();
        final Gson gson = new Gson();
        final String json = gson.toJson(configBean);
        FileWriter fw = null;
        try {
            fw = new FileWriter(configFile, true);
            fw.write(json); //appends the string to the file
            fw.close();
        } catch (IOException ioe) {
            ioe.printStackTrace();
        } finally {
            fw = null;
        }
    }


    public static ConfigBean loadConfigFile() {
        final Gson gson = new Gson();
        String json = null;
        try {
            final File file = new File(ImageSaver.HOME_PATH, FileConstant.CONFIGURE_FOLDER + "/" + APP_CONFIG);
            final InputStream is = new FileInputStream(file);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }

        Optional<String> optional = Optional.ofNullable(json);
        if (optional.isPresent()) {
            return gson.fromJson(json, ConfigBean.class);
        }
        return null;
    }
}
