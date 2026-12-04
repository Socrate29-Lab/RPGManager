package fr.socrate.rpgmanager_desktop.controller;

import fr.socrate.rpgmanager_desktop.model.ModifierInput;
import fr.socrate.rpgmanager_desktop.model.ModifierView;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ModifierEditor<T> extends VBox {

    private record Row<E>(HBox box, ComboBox<E> target, Spinner<Integer> value) { }

    private final List<T> targets;
    private final Function<T, Long> idOf;
    private final Function<T, String> nameOf;
    private final VBox rowsBox = new VBox(6);
    private final List<Row<T>> rows = new ArrayList<>();

    public ModifierEditor(String title, List<T> targets, Function<T, Long> idOf, Function<T, String> nameOf,
                          List<ModifierView> existing) {
        super(6);
        this.targets = targets;
        this.idOf = idOf;
        this.nameOf = nameOf;

        Button add = new Button("+ Ajouter");
        add.setOnAction(e -> addRow(null, 1));
        getChildren().addAll(new Label(title), rowsBox, add);

        // Pré-remplissage en modification
        for (ModifierView m : existing) {
            targets.stream()
                    .filter(t -> idOf.apply(t).equals(m.refID()))
                    .findFirst()
                    .ifPresent(t -> addRow(t, m.value()));
        }
    }

    private void addRow(T selected, int initialValue) {
        ComboBox<T> target = new ComboBox<>(FXCollections.observableArrayList(targets));
        target.setConverter(new StringConverter<>() {
            @Override public String toString(T t) { return t == null ? "" : nameOf.apply(t); }
            @Override public T fromString(String s) { return null; }
        });
        target.setValue(selected);

        Spinner<Integer> value = new Spinner<>(-5, 5, initialValue);
        Button remove = new Button("✕");
        HBox box = new HBox(6, target, value, remove);

        Row<T> row = new Row<>(box, target, value);
        remove.setOnAction(e -> {
            rowsBox.getChildren().remove(box);
            rows.remove(row);
        });

        rows.add(row);
        rowsBox.getChildren().add(box);
    }

    /** Les modificateurs saisis, en ignorant les lignes incomplètes ou nulles. */
    public List<ModifierInput> getInputs() {
        return rows.stream()
                .filter(r -> r.target().getValue() != null && r.value().getValue() != 0)
                .map(r -> new ModifierInput(idOf.apply(r.target().getValue()), r.value().getValue()))
                .toList();
    }
}