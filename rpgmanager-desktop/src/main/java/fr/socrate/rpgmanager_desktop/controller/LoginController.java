package fr.socrate.rpgmanager_desktop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML 
    private void onLogin() {
        errorLabel.setText("Connexion de " + loginField.getText() + "...");
    }
}
