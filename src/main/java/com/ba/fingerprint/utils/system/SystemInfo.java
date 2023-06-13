package com.ba.fingerprint.utils.system;

import com.ba.fingerprint.utils.logger.MyLogger;

public class SystemInfo {

    public static void printSystemInfo(){
        MyLogger.writeLog("--------APP RUNNING ON----------");
        MyLogger.writeLog("Java: " +javaVersion());
        MyLogger.writeLog("JavaFx: " +javafxVersion());
        MyLogger.writeLog("---------------------------------");
    }
    private static String javaVersion() {
        return System.getProperty("java.version");
    }

    private static String javafxVersion() {
        return System.getProperty("javafx.version");
    }
}
