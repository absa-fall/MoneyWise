package com.moneywise.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

public class WelcomeController {

    @FXML
    private void goToLogin(ActionEvent event) {
        changeScene(event, "/com/moneywise/view/login.fxml");
    }

    @FXML
    private void goToRegister(ActionEvent event) {
        changeScene(event, "/com/moneywise/view/register.fxml");
    }

    private void changeScene(ActionEvent event, String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}