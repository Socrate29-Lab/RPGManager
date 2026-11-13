package fr.socrate.rpgmanager_desktop;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    
    @Override 
    public void start(Stage stage) throws Exception {
        SceneManager.init(stage);
        SceneManager.show("login.fxml");
        stage.setTitle("RpgManager");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
