package com.ba.fingerprint.utils.system;

public class SystemInfo {

    public static void printSystemInfo(){
        System.out.println("--------APP RUNNING ON----------");
        System.out.println("Java: " +javaVersion());
        System.out.println("JavaFx: " +javafxVersion());
        System.out.println("---------------------------------");
    }
    private static String javaVersion() {
        return System.getProperty("java.version");
    }

    private static String javafxVersion() {
        return System.getProperty("javafx.version");
    }
}
