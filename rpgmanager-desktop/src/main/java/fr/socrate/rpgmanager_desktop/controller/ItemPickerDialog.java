package fr.socrate.rpgmanager_desktop.controller;

import fr.socrate.rpgmanager_desktop.model.ItemSummary;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;

public class ItemPickerDialog extends Dialog<ItemPickerDialog.Pick> {

    public record Pick(ItemSummary item, int quantity) { }

    public ItemPickerDialog(List<ItemSummary> catalog) {
        setTitle("Ajouter un objet");
        setHeaderText("Choisissez une objet et une quantité");

        TextField search = new TextField();
        search.setPromptText("Rechercher...");

        FilteredList<ItemSummary> filtered = new FilteredList<>(FXCollections.observableArrayList(catalog));
        ListView<ItemSummary> list = new ListView<>(filtered);
        list.setPrefHeight(250);
        list.setCellFactory(lv -> new ListCell<>() {
            @Override 
            protected void updateItem(ItemSummary item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.name() + "  (" + item.itemType() + ")");
            }
        });

        search.textProperty().addListener((obs, old, text) -> {
            String q = text.toLowerCase().trim();
            filtered.setPredicate(i -> q.isEmpty() || i.name().toLowerCase().contains(q));
        });

        Spinner<Integer> quantity = new Spinner<>(1, 999, 1);
        quantity.setEditable(true);

        VBox content = new VBox(8, search, list, new Label("Quantité"), quantity);
        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        //Désactive OK tant qu'aucun objet n'est sélectionné
        getDialogPane().lookupButton(ButtonType.OK).disableProperty()
                .bind(list.getSelectionModel().selectedItemProperty().isNull());

                setResultConverter (button -> button == ButtonType.OK
                    ? new Pick(list.getSelectionModel().getSelectedItem(), quantity.getValue())
                    : null);

    }
}
