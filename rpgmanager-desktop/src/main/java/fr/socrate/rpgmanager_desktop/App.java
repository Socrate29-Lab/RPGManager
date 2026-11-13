package fr.socrate.rpgmanager_desktop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    
    @Override 
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/login.fxml"));
        stage.setScene(new Scene(loader.load(), 400, 300));
        stage.setTitle("RPGManager");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
