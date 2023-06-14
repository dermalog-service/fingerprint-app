package com.ba.fingerprint.common;

import com.ba.fingerprint.utils.logger.MyLogger;

public class ConsolePrinter {

    public static final void print(String message){
        MyLogger.writeLog(ConsolePrinter.class,message);
    }


    public static void error(String s, Throwable e){
        error(s, e, 0);
    }

    public static void error(String s, Throwable e, int exit) {
        MyLogger.writeLog(ConsolePrinter.class,s);
        if (null != e){
            MyLogger.writeLog(ConsolePrinter.class,"Reason:");
            e.printStackTrace();
        }
        if (exit != 0){
            System.exit(exit);
        }
    }
}
