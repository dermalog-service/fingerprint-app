package com.ba.fingerprint.utils;

import com.ba.fingerprint.controller.HomePageSceneController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class PageLoader {

    private PageLoader(){

    }


    public static void loadHomePage(Stage stage) throws IOException {
        FXMLLoader homeLoader = new FXMLLoader(PageLoader.class.getResource("/com/ba/fingerprint/layout/layout-home.fxml"));
        homeLoader.setController(new HomePageSceneController());
        Parent root = homeLoader.load();
        Scene scene = new Scene(root);

//                scene.getStylesheets().add(HomeController.class.getResource("/com/bat/feedback/style/home.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }




}
