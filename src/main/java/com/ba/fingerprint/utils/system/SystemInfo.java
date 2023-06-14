package com.ba.fingerprint.utils.system;

import com.ba.fingerprint.utils.logger.MyLogger;

public class SystemInfo {

    public static void printSystemInfo(){
        MyLogger.writeLog(SystemInfo.class,"--------APP RUNNING ON----------");
        MyLogger.writeLog(SystemInfo.class,"Java: " +javaVersion());
        MyLogger.writeLog(SystemInfo.class,"JavaFx: " +javafxVersion());
        MyLogger.writeLog(SystemInfo.class,"---------------------------------");
    }
    private static String javaVersion() {
        return System.getProperty("java.version");
    }

    private static String javafxVersion() {
        return System.getProperty("javafx.version");
    }
}
