package fr.socrate.rpgmanager_desktop.controller.dialogs;

import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Function;

public class CatalogPickerDialog<T> extends Dialog<CatalogPickerDialog.Pick<T>> {

    public record Pick<T>(T item, int value) { }
    
    /**
     * @param label      texte affiché pour chaque élément, et utilisé pour la recherche
     * @param valueLabel libellé du nombre à saisir (« Quantité », « Niveau »), ou null s'il n'y en a pas
     */
    public CatalogPickerDialog(String title, String header, List<T> catalog, Function<T, String> label,
                               String valueLabel, int min, int max, int initial) {
        setTitle(title);
        setHeaderText(header);

        TextField search = new TextField();
        search.setPromptText("Rechercher…");

        FilteredList<T> filtered = new FilteredList<>(FXCollections.observableArrayList(catalog));
        ListView<T> list = new ListView<>(filtered);
        list.setPrefHeight(250);
        list.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : label.apply(item));
            }
        });

        search.textProperty().addListener((obs, old, text) -> {
            String q = text.toLowerCase().trim();
            filtered.setPredicate(x -> q.isEmpty() || label.apply(x).toLowerCase().contains(q));
        });

        VBox content = new VBox(8, search, list);
        Spinner<Integer> spinner = new Spinner<>(min, max, initial);
        if (valueLabel != null) {
            spinner.setEditable(true);
            content.getChildren().addAll(new Label(valueLabel), spinner);
        }

        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        getDialogPane().lookupButton(ButtonType.OK).disableProperty()
                .bind(list.getSelectionModel().selectedItemProperty().isNull());

        setResultConverter(button -> button == ButtonType.OK
                ? new Pick<>(list.getSelectionModel().getSelectedItem(), spinner.getValue())
                : null);
    }

    /** Variante sans nombre à saisir (ajout d'un trait, par exemple). */
    public CatalogPickerDialog(String title, String header, List<T> catalog, Function<T, String> label) {
        this(title, header, catalog, label, null, 1, 1, 1);
    }
}
