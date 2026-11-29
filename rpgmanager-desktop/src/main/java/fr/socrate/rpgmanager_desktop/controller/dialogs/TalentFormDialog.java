package fr.socrate.rpgmanager_desktop.controller.dialogs;

import fr.socrate.rpgmanager_desktop.model.TalentRequest;
import fr.socrate.rpgmanager_desktop.model.TalentSummary;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class TalentFormDialog extends Dialog<TalentRequest> {

    /** @param existing le talent à modifier, ou null pour une création */
    public TalentFormDialog(TalentSummary existing) {
        setTitle(existing == null ? "Nouveau talent" : "Modifier le talent");

        TextField name = new TextField(existing == null ? "" : existing.name());
        TextArea description = new TextArea(existing == null ? "" : existing.description());
        description.setWrapText(true);
        description.setPrefRowCount(5);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Nom"), name);
        grid.addRow(1, new Label("Description"), description);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        //OK Désactivé tant que le nom est vide
        getDialogPane().lookupButton(ButtonType.OK).disableProperty()
                .bind(name.textProperty().isEmpty());

        setResultConverter(button -> button == ButtonType.OK
                ? new TalentRequest(name.getText().trim(), description.getText().trim())
                : null);
    }
}
