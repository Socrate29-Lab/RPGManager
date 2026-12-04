package fr.socrate.rpgmanager_desktop.controller.dialogs;

import java.util.List;
import java.util.function.Function;

import fr.socrate.rpgmanager_desktop.controller.ModifierEditor;
import fr.socrate.rpgmanager_desktop.model.CharacteristicRef;
import fr.socrate.rpgmanager_desktop.model.SkillSummary;
import fr.socrate.rpgmanager_desktop.model.TraitRequest;
import fr.socrate.rpgmanager_desktop.model.TraitSummary;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class TraitFormDialog extends Dialog<TraitRequest> {

    /** @param existing le trait à modifier, ou null pour une création */
    public TraitFormDialog(TraitSummary existing, List<CharacteristicRef> characteristics, List<SkillSummary> skills) {
        setTitle(existing == null ? "Nouveau trait" : "Modifier le trait");

        //Création d'une comboBox pour le choix qualité/défaut
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("QUALITY", "FLAW"));
        type.setPromptText("Choisir...");
        if (existing != null) {
            type.setValue(existing.traitType());
        }
        Function<String, String> label = v -> "QUALITY".equals(v)? "Qualité" : "Défaut";
        type.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : label.apply(item));
            }
        });
        type.setButtonCell(new ListCell<>() {
            @Override 
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? type.getPromptText() : label.apply(item));
            }
        });
        TextField name = new TextField(existing == null ? "" : existing.name());
        TextField modulation = new TextField(existing == null ? "" : existing.modulation());
        TextArea description = new TextArea(existing == null ? "" : existing.description());
        Spinner<Integer> cost = new Spinner<>(0, 10, existing == null ? 0 : existing.cost());
        description.setWrapText(true);
        description.setPrefRowCount(5);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Type"), type);
        grid.addRow(1, new Label("Nom"), name);
        grid.addRow(2, new Label("Modulation"), modulation);
        grid.addRow(3, new Label("Description"), description);
        grid.addRow(4, new Label("Coût"), cost);

        ModifierEditor<CharacteristicRef> characteristicEditor = new ModifierEditor<>(
        "Modificateurs de caractéristiques", characteristics,
        CharacteristicRef::characID, CharacteristicRef::name,
        existing == null ? List.of() : existing.characteristicModifiers());

        ModifierEditor<SkillSummary> skillEditor = new ModifierEditor<>(
                "Modificateurs de compétences", skills,
                SkillSummary::skillID, SkillSummary::name,
                existing == null ? List.of() : existing.skillModifiers());

        getDialogPane().setContent(new VBox(12, grid, characteristicEditor, skillEditor));
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // OK désactivé tant que le nom et le type sont vides
        getDialogPane().lookupButton(ButtonType.OK).disableProperty()
            .bind(name.textProperty().isEmpty().or(type.valueProperty().isNull()));

        setResultConverter(button -> button == ButtonType.OK
                ? new TraitRequest(type.getValue(), name.getText().trim(), modulation.getText().trim(), description.getText().trim(), cost.getValue(),
                                    characteristicEditor.getInputs(), skillEditor.getInputs())
                : null);
    }
}
