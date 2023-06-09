package com.ba.fingerprint.utils;

import javafx.scene.control.Button;

public class CustomStyle {
    private CustomStyle() {
    }

    public static void setSelectedBackground(Button button) {
        button.setStyle(
                " -fx-text-fill: white;" +
                        " -fx-background-color:#ffa500"

        );
    }

    public static void setUnSelectedBackground(Button button) {
        button.setStyle(
                " -fx-text-fill: black;" +
                        " -fx-background-color:#FFFFFF"

        );
    }
}
