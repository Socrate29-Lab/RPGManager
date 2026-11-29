package fr.socrate.rpgmanager_desktop.controller.dialogs;

import fr.socrate.rpgmanager_desktop.service.SessionExpiredException;
import javafx.scene.control.Alert;

public final class ErrorDialog {
    
    private ErrorDialog() { }

    public static void show(Throwable error) {
        if (error instanceof SessionExpiredException) return;
        new Alert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
    }
}
