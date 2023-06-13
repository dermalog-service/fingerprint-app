package com.ba.fingerprint.common.storage;

import java.io.File;
import java.io.IOException;


public class ResourceFileInformation {

    public static String HOME_PATH = "";

    {
        try {
            HOME_PATH = createUserDir();
        } catch (IOException exc) {
            exc.printStackTrace();
        }
    }

    public static String createUserDir() throws IOException {

        final String dirName = "FingerprintApplication";
        final File homeDir = new File(System.getProperty("user.home"));
        final File dir = new File(homeDir, dirName);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Unable to create " + dir.getAbsolutePath());
        }
        System.out.println("FingerprintApplication  path: " + dir.getAbsolutePath());
        return dir.getAbsolutePath();
    }

}
