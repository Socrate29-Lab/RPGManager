package fr.socrate.rpgmanager_desktop.controller.dialogs;

import fr.socrate.rpgmanager_desktop.model.CharacteristicRef;
import fr.socrate.rpgmanager_desktop.model.SkillRequest;
import fr.socrate.rpgmanager_desktop.model.SkillSummary;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;

import java.util.*;
import java.util.stream.Collectors;

public class SkillFormDialog extends Dialog<SkillRequest> {

    public SkillFormDialog(SkillSummary existing, List<CharacteristicRef> allCharacteristics) {
        setTitle(existing == null ? "Nouvelle compétence" : "Modifier la compétence");

        TextField name = new TextField(existing == null ? "" : existing.name());
        TextArea description = new TextArea(existing == null ? "" : existing.description());
        description.setWrapText(true);
        description.setPrefRowCount(4);

        //Les caractéristiques déjà associées, pour pré-cocher les cases
        Set<Long> selected = existing == null ? Set.of()
                : existing.baseCharacteristics().stream().map(CharacteristicRef::characID).collect(Collectors.toSet());

        // une case par caractéristique, et un compteur des cases cochées
        SimpleIntegerProperty checkedCount = new SimpleIntegerProperty(0);
        Map<CheckBox, CharacteristicRef> boxes = new LinkedHashMap<>();
        FlowPane boxPane = new FlowPane(10, 6);

        for (CharacteristicRef c : allCharacteristics) {
            CheckBox box = new CheckBox(c.name());
            box.setSelected(selected.contains(c.characID()));
            box.selectedProperty().addListener((obs, was, now) -> 
                    checkedCount.set(checkedCount.get() + (now ? 1 : -1)));
            boxes.put(box, c);
            boxPane.getChildren().add(box);
        }
        checkedCount.set(selected.size());

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.addRow(0, new Label("Nom"), name);
        grid.addRow(1, new Label("Description"), description);
        grid.addRow(2, new Label("Basée sur (1 ou 2)"), boxPane);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        //OK actif seulement avec un nom et 1 ou 2 cases cochées
        getDialogPane().lookupButton(ButtonType.OK).disableProperty().bind(
                name.textProperty().isEmpty()
                    .or(checkedCount.lessThan(1))
                    .or(checkedCount.greaterThan(2)));
        
        setResultConverter(button -> {
            if (button != ButtonType.OK) return null;
            Set<Long> ids = boxes.entrySet().stream()
                    .filter(e -> e.getKey().isSelected())
                    .map(e -> e.getValue().characID())
                    .collect(Collectors.toSet());
            return new SkillRequest(name.getText().trim(), description.getText().trim(), ids);
        });
    }
}
