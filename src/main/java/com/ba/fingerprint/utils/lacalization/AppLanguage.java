package com.ba.fingerprint.utils.lacalization;

import java.util.Locale;

public class AppLanguage {
    private AppLanguage(){

    }

   private static Locale locale;

    public static void setLocale(Locale locale) {
        AppLanguage.locale = locale;
    }

    public static Locale getLocale() {
        return locale;
    }

    public static boolean isBangla(){
        if(locale == null){
            System.out.println("Language is null ref..");
        }
        if(!locale.getLanguage().equals("en")){
            return true;
        }else {
            return false;
        }
    }
}
