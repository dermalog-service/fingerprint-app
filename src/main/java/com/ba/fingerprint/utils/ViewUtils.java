package com.ba.fingerprint.utils;

import java.net.URL;

public class ViewUtils {

    public static String getFeedbackImageName(int i) {
        switch (i) {
            case 1:
                return getResourceFromDrawable("Poor.png").toString();
            case 2:
                return getResourceFromDrawable("Average.png").toString();
            case 3:
                return getResourceFromDrawable("Satisfactory.png").toString();
            case 4:
                return getResourceFromDrawable("Very Good.png").toString();
            case 5:
                return getResourceFromDrawable("Excellent.png").toString();
            default:
                return getResourceFromDrawable("Poor.png").toString();

        }
    }
   public static URL getResourceFromDrawable(String name){
      return ViewUtils.class.getResource("/com/ba/fingerprint/drawable/" +name);
   }
}
