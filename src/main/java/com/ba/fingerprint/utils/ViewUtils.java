package com.ba.fingerprint.utils;

import java.net.URL;

public class ViewUtils {


   public static URL getResourceFromDrawable(String name){
      return ViewUtils.class.getResource("/com/ba/fingerprint/drawable/" +name);
   }
}
