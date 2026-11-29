package fr.socrate.rpgmanager_desktop.controller.dialogs;

import fr.socrate.rpgmanager_desktop.model.IdentityUpdateRequest;
import fr.socrate.rpgmanager_desktop.model.RenownRef;
import fr.socrate.rpgmanager_desktop.model.RpgCharacterDetail;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.List;

public class IdentityFormDialog extends Dialog<IdentityFormDialog.Result> {

    public record Result(IdentityUpdateRequest identity, Long renownID) { }

    public IdentityFormDialog(RpgCharacterDetail character, List<RenownRef> renowns) {
        setTitle("Modifier l'identité");

        TextField name = new TextField(character.name());
        TextField height = new TextField(character.height());
        TextField profession = new TextField(character.profession());

        ComboBox<RenownRef> renown = new ComboBox<>(FXCollections.observableArrayList(renowns));
        renowns.stream()
                .filter(r -> r.renownID().equals(character.renownID()))
                .findFirst()
                .ifPresent(renown::setValue);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Nom"), name);
        grid.addRow(1, new Label("Taille"), height);
        grid.addRow(2, new Label("Profession"), profession);
        grid.addRow(3, new Label("Renommée"), renown);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        getDialogPane().lookupButton(ButtonType.OK).disableProperty().bind(
                name.textProperty().isEmpty()
                        .or(height.textProperty().isEmpty())
                        .or(profession.textProperty().isEmpty())
                        .or(renown.valueProperty().isNull()));

        setResultConverter(button -> button == ButtonType.OK
                ? new Result(
                        new IdentityUpdateRequest(name.getText().trim(), height.getText().trim(), profession.getText().trim()),
                        renown.getValue().renownID())
                : null);
    }
}