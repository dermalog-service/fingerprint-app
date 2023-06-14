package com.ba.fingerprint.utils.logger;

import com.ba.fingerprint.common.storage.FileConstant;
import com.ba.fingerprint.common.storage.ImageSaver;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;
import java.util.Objects;

import static com.ba.fingerprint.common.storage.ImageSaver.DATE_FORMAT;
import static com.ba.fingerprint.common.storage.ImageSaver.LOG_FORMAT;

public class MyLogger {
    public static Boolean logEnabled = false;

    public static void writeLog(Class<?> cls,String data) {
        if(Objects.isNull(logEnabled)){
            return;
        }
        if (logEnabled) {
            writeToFile(cls,data, FileConstant.LOG_FOLDER);
        }else {
            System.out.println(LOG_FORMAT.format(new Date()) + "        : "+cls.getSimpleName()+"   :" + data + "\r\n");
        }
    }

    private static void writeToFile(Class<?> cls,final String data, String logFolder) {
        FileWriter fw = null;
        try {//2010-02-22 13:03:41
            fw = new FileWriter(new File(ImageSaver.HOME_PATH + "\\" + logFolder + "\\" + "LOG_" + DATE_FORMAT.format(new Date()).substring(0, 10) + ".log"), true);
            fw.write(LOG_FORMAT.format(new Date()) + "        : "+cls.getSimpleName()+"   :" + data + "\r\n"); //appends the string to the file
            fw.close();
        } catch (IOException ioe) {
            System.err.println("IOException: " + ioe.getMessage());
            ioe.printStackTrace();
        } finally {
            fw = null;
        }
    }
}
