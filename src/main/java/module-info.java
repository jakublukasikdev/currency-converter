module com.currencyapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires com.google.gson;
    requires java.net.http;

    opens com.currencyapp to javafx.fxml;
    opens com.currencyapp.controller to javafx.fxml;
    opens com.currencyapp.model to com.google.gson;

    exports com.currencyapp;
    exports com.currencyapp.controller;
    exports com.currencyapp.model;
    exports com.currencyapp.service;
    exports com.currencyapp.util;
}
