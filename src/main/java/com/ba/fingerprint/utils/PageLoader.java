package com.ba.fingerprint.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class PageLoader {

    private PageLoader(){

    }


    public static void loadDashboardPage(Stage stage) throws IOException {
        FXMLLoader dashboardLoader = new FXMLLoader(PageLoader.class.getResource("/com/ba/fingerprint/layout/layout-dashboard.fxml"));
      //  homeLoader.setController(new HomePageSceneController());
        Parent root = dashboardLoader.load();
        Scene scene = new Scene(root);

//                scene.getStylesheets().add(HomeController.class.getResource("/com/bat/feedback/style/home.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }




}
