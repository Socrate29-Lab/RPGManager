package fr.socrate.rpgmanager_desktop.controller;

import fr.socrate.rpgmanager_desktop.SceneManager;
import fr.socrate.rpgmanager_desktop.service.AuthService;
import fr.socrate.rpgmanager_desktop.service.Session;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    
    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    @FXML 
    private void onLogin() {
        errorLabel.setText("");
        loginButton.setDisable(true);

        Task<Void> task = new Task <>() {
            @Override 
            protected Void call() {
                AuthService.login(loginField.getText(), passwordField.getText());
                return null;
            }
        };

        task.setOnSucceeded(e -> SceneManager.show("home.fxml"));
        task.setOnFailed(e -> {
            errorLabel.setText(task.getException().getMessage());
            loginButton.setDisable(false);
        });

        new Thread(task).start();
    }

    @FXML 
    private void initialize() {
        if(Session.consumeExpired()) {
            errorLabel.setText("Votre session a expiré, veuillez vous reconnecter");
        }
    }
}
