package com.ba.fingerprint.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;

import java.net.URL;
import java.util.ResourceBundle;

public class HomePageSceneController implements Initializable {
    @FXML
    private BorderPane basePanel;

    @FXML
    private Label lblDeviceStatus;

    @FXML
    private Button rhReset;

    @FXML
    private Button rhCapture;

    @FXML
    private ImageView rhPreviewImg;

    @FXML
    private Label lblRHCuptureStatus;

    @FXML
    private ImageView rhLittleImg;

    @FXML
    private ImageView rhRingImg;

    @FXML
    private ImageView rhMiddleImg;

    @FXML
    private ImageView rhIndexImg;

    @FXML
    private Button lhReset;

    @FXML
    private Button lhCapture;

    @FXML
    private ImageView lhPreviewImg;

    @FXML
    private Label lblLHCuptureStatus;

    @FXML
    private ImageView lhLittleImg;

    @FXML
    private ImageView lhRingImg;

    @FXML
    private ImageView lhMiddleImg;

    @FXML
    private ImageView lhIndexImg;

    @FXML
    private Button lrThumbReset;

    @FXML
    private Button lrThumbCapture;

    @FXML
    private ImageView lrThumbPreviewImg;

    @FXML
    private Label lblLRThumbCuptureStatus;

    @FXML
    private ImageView leftThumbImg;

    @FXML
    private ImageView righThumbImg;

    @FXML
    private Label lblVersionText;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
 
    }


}
