package com.example.groupassignment2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class VehicleIdentificationApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(VehicleIdentificationApplication.class.getResource("main-dashboard.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 560);
        scene.getStylesheets().add(VehicleIdentificationApplication.class.getResource("app.css").toExternalForm());

        stage.setTitle("Vehicle Identification System");
        stage.setResizable(true);
        stage.setMinWidth(960);
        stage.setMinHeight(540);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
