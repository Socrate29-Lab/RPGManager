package fr.socrate.rpgmanager_desktop.controller.dialogs;

import fr.socrate.rpgmanager_desktop.model.AmmoTypeRef;
import fr.socrate.rpgmanager_desktop.model.ItemDetail;
import fr.socrate.rpgmanager_desktop.model.ItemRequest;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.*;

public class ItemFormDialog extends Dialog<ItemRequest> { 
    
    private static final Map<String, String> CATEGORIES = new LinkedHashMap<>();
    static {
        CATEGORIES.put("WEAPON", "Arme");
        CATEGORIES.put("ARMOR", "Armure");
        CATEGORIES.put("ACCESSORY", "Accessoire");
        CATEGORIES.put("CONSUMABLE", "Consommable");
        CATEGORIES.put("AMMUNITION", "Munition");
        CATEGORIES.put("MISC", "Divers");
    }

    public ItemFormDialog(ItemDetail existing, List<AmmoTypeRef> ammoTypes) {
        setTitle(existing == null ? "Nouvel objet" : "Modifier l'objet");

        // ----- Champs en commun à tous les items -----
        ComboBox<String> category = new ComboBox<>(FXCollections.observableArrayList(CATEGORIES.keySet()));
        category.setConverter(converter(CATEGORIES::get));
        TextField name = new TextField();
        TextArea description = new TextArea();
        description.setWrapText(true);
        description.setPrefRowCount(3);
        Spinner<Integer> cost = new Spinner<>(0, 100_000, 0);

        // ----- Arme -----
        ComboBox<String> slot = new ComboBox<>(FXCollections.observableArrayList("ONE_HAND", "TWO_HANDS"));
        slot.setConverter(converter(v -> "ONE_HAND".equals(v) ? "Une main" : "Deux mains"));
        Spinner<Integer> damage = new Spinner<>(0, 100, 0);
        TextField damageType = new TextField();
        TextField weaponRange = new TextField();
        List<AmmoTypeRef> ammoWithNone = new ArrayList<>();
        ammoWithNone.add(null);
        ammoWithNone.addAll(ammoTypes);
        ComboBox<AmmoTypeRef> weaponAmmo = new ComboBox<>(FXCollections.observableArrayList(ammoWithNone));
        weaponAmmo.setConverter(converter(a -> a == null ? "Aucune" : a.name()));

        // ----- Armure -----
        Spinner<Integer> protection = new Spinner<>(0, 100, 0);

        // ----- Accessoire, consommable, munition -----
        TextField effect = new TextField();
        Spinner<Integer> uses = new Spinner<>(1, 100, 1);
        ComboBox<AmmoTypeRef> ammoType = new ComboBox<>(FXCollections.observableArrayList(ammoTypes));

        // ----- Pré-remplissabe en modification -----
        cost.setEditable(true);
        damage.setEditable(true);
        protection.setEditable(true);
        uses.setEditable(true);

        if (existing != null) {
            category.setValue(existing.itemType());
            category.setDisable(true); //Pour verrouiller la catégorie
            name.setText(existing.name());
            description.setText(existing.description());
            cost.getValueFactory().setValue(existing.cost());
            if (existing.slot() != null) slot.setValue(existing.slot());
            if (existing.damage() != null) damage.getValueFactory().setValue(existing.damage());
            if (existing.damageType() != null) damageType.setText(existing.damageType());
            if (existing.weaponRange() != null) weaponRange.setText(existing.weaponRange());
            if (existing.protection() != null) protection.getValueFactory().setValue(existing.protection());
            if (existing.effect() != null) effect.setText(existing.effect());
            if (existing.uses() != null) uses.getValueFactory().setValue(existing.uses());
            ammoTypes.stream()
                    .filter(a -> a.ammoTypeID().equals(existing.ammoTypeID()))
                    .findFirst()
                    .ifPresent(a -> {weaponAmmo.setValue(a); ammoType.setValue(a); });
        }

        // ----- Mise en page -----
        GridPane common = grid();
        common.addRow(0, new Label("Catégorie"), category);
        common.addRow(1, new Label("Nom"), name);
        common.addRow(2, new Label("Description"), description);
        common.addRow(3, new Label("Coût"), cost);

        GridPane weaponGrid = grid();
        weaponGrid.addRow(0, new Label("Prise en main"), slot);
        weaponGrid.addRow(1, new Label("Dégâts"), damage);
        weaponGrid.addRow(2, new Label("Type de dégâts"), damageType);
        weaponGrid.addRow(3, new Label("Portée"), weaponRange);
        weaponGrid.addRow(4, new Label("Munition"), weaponAmmo);

        GridPane armorGrid = grid();
        armorGrid.addRow(0, new Label("Protection"), protection);

        GridPane effectGrid = grid();
        effectGrid.addRow(0, new Label("Effet"), effect);

        GridPane usesGrid = grid();
        usesGrid.addRow(0, new Label("Utilisations"), uses);

        GridPane ammoGrid = grid();
        ammoGrid.addRow(0, new Label("Type de munition"), ammoType);

        VBox content = new VBox(12, common, weaponGrid, armorGrid, effectGrid, usesGrid, ammoGrid);
        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // ----- Affichage selon la catégorie -----
        Runnable refresh = () -> {
            String t = category.getValue();
            show(weaponGrid, "WEAPON".equals(t));
            show(armorGrid, "ARMOR".equals(t));
            show(effectGrid, "ACCESSORY".equals(t) || "CONSUMABLE".equals(t) || "AMMUNITION".equals(t));
            show(usesGrid, "CONSUMABLE".equals(t));
            show(ammoGrid, "AMMUNITION".equals(t));
            if (getDialogPane().getScene() != null) getDialogPane().getScene().getWindow().sizeToScene();
        };
        category.valueProperty().addListener((obs, old, val) -> refresh.run());
        refresh.run();

        // ----- Bouton OK -----
        getDialogPane().lookupButton(ButtonType.OK).disableProperty().bind(Bindings.createBooleanBinding(() -> {
            String t = category.getValue();
            if (t == null || name.getText().isBlank()) return true;
            if("WEAPON".equals(t)) return slot.getValue() == null
                || damageType.getText().isBlank() || weaponRange.getText().isBlank();
            if("AMMUNITION".equals(t)) return ammoType.getValue() == null;
            return false;
        }, category.valueProperty(), name.textProperty(), slot.valueProperty(),
        damageType.textProperty(), weaponRange.textProperty(), ammoType.valueProperty()));

        // ----- Résultat -----
        setResultConverter(button -> {
            if (button != ButtonType.OK) return null;
            cost.commitValue();
            damage.commitValue();
            protection.commitValue();
            uses.commitValue();
            String t = category.getValue();
            boolean weapon = "WEAPON".equals(t);
            boolean hasEffect = "ACCESSORY".equals(t) || "CONSUMABLE".equals(t) || "AMMUNITION".equals(t);
            Long ammoID = weapon
                    ? (weaponAmmo.getValue() == null ? null : weaponAmmo.getValue().ammoTypeID())
                    : "AMMUNITION".equals(t) ? ammoType.getValue().ammoTypeID() : null;

            return new ItemRequest(t, name.getText().trim(), description.getText().trim(), cost.getValue(),
                    weapon ? slot.getValue() : null,
                    weapon ? damage.getValue() : null,
                    weapon ? damageType.getText() : null,
                    weapon ? weaponRange.getText() : null,
                    ammoID,
                    "ARMOR".equals(t) ? protection.getValue() : null,
                    hasEffect ? effect.getText().trim() : null,
                    "CONSUMABLE".equals(t) ? uses.getValue() : null);
        });
    }

    private static GridPane grid() {
        GridPane g = new GridPane();
        g.setHgap(8);
        g.setVgap(8);
        return g;
    }

    private static void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible); // un noeud non géré ne prend plus de place dans la mise en page
    }

    private static <T> StringConverter<T> converter(java.util.function.Function<T, String> toText) {
        return new StringConverter<T>() {
            @Override public String toString(T value) {return toText.apply(value); }
            @Override public T fromString(String text) {return null; }
        };
    }
}
