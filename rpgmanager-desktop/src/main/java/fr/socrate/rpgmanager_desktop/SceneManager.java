package fr.socrate.rpgmanager_desktop;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class SceneManager {

    private static Stage stage;

    private SceneManager() { }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }
    
    public static void show(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/" + fxml));
            stage.setScene(new Scene(loader.load()));
            stage.sizeToScene();
        }catch (Exception e) {
            throw new IllegalStateException("Impossible de charger la vue" + fxml, e);
        }
    }
}
