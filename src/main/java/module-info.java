module com.example.groupassignment2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.groupassignment2 to javafx.fxml;
    opens com.example.groupassignment2.controller to javafx.fxml;
    opens com.example.groupassignment2.controller.portal to javafx.fxml;
    exports com.example.groupassignment2;
    exports com.example.groupassignment2.controller;
    exports com.example.groupassignment2.controller.portal;
    exports com.example.groupassignment2.model;
    exports com.example.groupassignment2.service;
    exports com.example.groupassignment2.util;
}
