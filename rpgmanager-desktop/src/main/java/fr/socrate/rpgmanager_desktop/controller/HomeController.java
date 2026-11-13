package fr.socrate.rpgmanager_desktop.controller;

import fr.socrate.rpgmanager_desktop.model.ItemSummary;
import fr.socrate.rpgmanager_desktop.model.RpgCharacterSummary;
import fr.socrate.rpgmanager_desktop.model.TalentSummary;
import fr.socrate.rpgmanager_desktop.model.TraitSummary;
import fr.socrate.rpgmanager_desktop.service.ApiClient;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import tools.jackson.core.type.TypeReference;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;

public class HomeController {

    //Onglet Personnages
    @FXML private TextField characterSearch;
    @FXML private Button characterDetailButton;
    @FXML private TableView<RpgCharacterSummary> characterTable;
    @FXML private TableColumn<RpgCharacterSummary, String> characterPlayerColumn;
    @FXML private TableColumn<RpgCharacterSummary, String> characterNameColumn;
    @FXML private TableColumn<RpgCharacterSummary, String> characterProfessionColumn;
    @FXML private TableColumn<RpgCharacterSummary, String> characterRenownColumn;

    //Onglet Objets
    @FXML private TextField itemSearch;
    @FXML private Button itemDetailButton;
    @FXML private TableView<ItemSummary> itemTable;
    @FXML private TableColumn<ItemSummary, String> itemCategoryColumn;
    @FXML private TableColumn<ItemSummary, String> itemNameColumn;
    @FXML private TableColumn<ItemSummary, Number> itemCostColumn;
    @FXML private TableColumn<ItemSummary, String> itemDescriptionColumn;

    //Onglet Talents
    @FXML private TextField talentSearch;
    @FXML private Button talentDetailButton;
    @FXML private TableView<TalentSummary> talentTable;
    @FXML private TableColumn<TalentSummary, String> talentNameColumn;
    @FXML private TableColumn<TalentSummary, String> talentDescriptionColumn;

    //Onglet Traits
    @FXML private TextField traitSearch;
    @FXML private Button traitDetailButton;
    @FXML private TableView<TraitSummary> traitTable;
    @FXML private TableColumn<TraitSummary, String> traitTypeColumn;
    @FXML private TableColumn<TraitSummary, String> traitNameColumn;
    @FXML private TableColumn<TraitSummary, String> traitModulationColumn;
    @FXML private TableColumn<TraitSummary, Number> traitCostColumn;
    @FXML private TableColumn<TraitSummary, String> traitDescriptionColumn;

    private final ObservableList<RpgCharacterSummary> characters = FXCollections.observableArrayList();
    private final ObservableList<ItemSummary> items = FXCollections.observableArrayList();
    private final ObservableList<TalentSummary> talents = FXCollections.observableArrayList();
    private final ObservableList<TraitSummary> traits = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // ---------- Personnages ----------
        textColumn(characterPlayerColumn, RpgCharacterSummary::playerLogin);
        textColumn(characterNameColumn, RpgCharacterSummary::name);
        textColumn(characterProfessionColumn, RpgCharacterSummary::profession);
        textColumn(characterRenownColumn, RpgCharacterSummary::renownName);

        setupTable(characterTable, characterSearch, characterDetailButton, characters,
                (c, q) -> c.name().toLowerCase().contains(q)
                    || c.profession().toLowerCase().contains(q)
                    || c.renownName().toLowerCase().contains(q)
                    || c.playerLogin().toLowerCase().contains(q),
                this::openCharacter);

        load("/api/me/characters", new TypeReference<List<RpgCharacterSummary>>() {}, characters);

        // ---------- Objets ----------
        textColumn(itemCategoryColumn, ItemSummary::itemType);
        textColumn(itemNameColumn, ItemSummary::name);
        itemCostColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().cost()));
        textColumn(itemDescriptionColumn, ItemSummary::description);

        setupTable(itemTable, itemSearch, itemDetailButton, items,
                (i, q) -> i.itemType().toLowerCase().contains(q)
                    || i.name().toLowerCase().contains(q)
                    || matchesCost(i.cost(), q)
                    || i.description().toLowerCase().contains(q),
                this::openItem);

        load("/api/items", new TypeReference<List<ItemSummary>>() {}, items);

        // ---------- Talents ----------
        textColumn(talentNameColumn, TalentSummary::name);
        textColumn(talentDescriptionColumn, TalentSummary::description);

        setupTable(talentTable, talentSearch, talentDetailButton, talents,
            (t,q) -> t.name().toLowerCase().contains(q)
                || t.description().toLowerCase().contains(q),
            this::openTalent);

        load("/api/talents", new TypeReference<List<TalentSummary>>() {}, talents);

        textColumn(traitTypeColumn, TraitSummary::traitType);
        textColumn(traitNameColumn, TraitSummary::name);
        textColumn(traitModulationColumn, TraitSummary::modulation);
        traitCostColumn.setCellValueFactory(tr -> new SimpleIntegerProperty(tr.getValue().cost()));
        textColumn(traitDescriptionColumn, TraitSummary::description);

        setupTable(traitTable, traitSearch, traitDetailButton, traits,
            (tr,q) -> tr.traitType().toLowerCase().contains(q)
                || tr.name().toLowerCase().contains(q)
                || tr.modulation().toLowerCase().contains(q)
                || matchesCost(tr.cost(), q)
                || tr.description().toLowerCase().contains(q),
                this::openTrait);

        load("/api/traits", new TypeReference<List<TraitSummary>>() {}, traits);

        // ---------- Traits, Compétences : même modèle ----------
    }

    private <T> void textColumn(TableColumn<T, String> column, Function<T, String> getter) {
        column.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
    }

    private boolean matchesCost(int cost, String query) {
        try {
            if (query.startsWith("<=")) return cost <= Integer.parseInt(query.substring(2).trim());
            if (query.startsWith(">=")) return cost >= Integer.parseInt(query.substring(2).trim());
            if (query.startsWith("<"))  return cost <  Integer.parseInt(query.substring(1).trim());
            if (query.startsWith(">"))  return cost >  Integer.parseInt(query.substring(1).trim());
            return cost == Integer.parseInt(query);
        } catch (NumberFormatException e) {
            return false;   // la recherche n'est pas un nombre : pas de correspondance sur le coût
        }
    }

    private <T> void load(String path, TypeReference<List<T>> type, ObservableList<T> target) {
        Task<List<T>> task = new Task<>() {
            @Override
            protected List<T> call() {
                return ApiClient.get(path, type);
            }
        };
        task.setOnSucceeded(e -> target.setAll(task.getValue()));
        task.setOnFailed(e -> new Alert(Alert.AlertType.ERROR, task.getException().getMessage()).showAndWait());
        new Thread(task).start();
    }

    private <T> void setupTable(TableView<T> table, TextField search, Button detailButton,
                            ObservableList<T> data,
                            BiPredicate<T, String> matches,
                            Consumer<T> onOpen) {
        // Filtrage
        FilteredList<T> filtered = new FilteredList<>(data, x -> true);
        search.textProperty().addListener((obs, old, text) -> {
            String query = text.toLowerCase().trim();
            filtered.setPredicate(x -> query.isEmpty() || matches.test(x, query));
        });

        // Tri
        SortedList<T> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        // Bouton « Voir détail »
        detailButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        detailButton.setOnAction(e -> onOpen.accept(table.getSelectionModel().getSelectedItem()));

        // Double-clic
        table.setRowFactory(t -> {
            TableRow<T> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) onOpen.accept(row.getItem());
            });
            return row;
        });
    }

    @FXML
    private void onCharacterDetail() {
        openCharacter(characterTable.getSelectionModel().getSelectedItem());
    }

    @FXML 
    private void onItemDetail() 
    {
        openItem(itemTable.getSelectionModel().getSelectedItem());
    }

    @FXML 
    private void onTalentDetail() 
    {
        openTalent(talentTable.getSelectionModel().getSelectedItem());
    }

    @FXML 
    private void onTraitDetail() 
    {
        openTrait(traitTable.getSelectionModel().getSelectedItem());
    }

    private void openCharacter(RpgCharacterSummary character) {
        // Prochaine étape : ouvrir la fiche du personnage
        System.out.println("Ouvrir " + character.characterID());
    }

    private void openItem(ItemSummary item) {
        System.out.println("Ouvrir " + item.itemID());
    }

    private void openTalent(TalentSummary talent) {
        System.out.println("Ouvrir " + talent.talentID());
    }

    private void openTrait(TraitSummary trait) {
        System.out.println("Ouvrir " + trait.traitID());
    }

    @FXML 
    private void onSkillDetail() { }

    @FXML private void onLogout() { /* à venir */ }
    @FXML private void onQuit() { javafx.application.Platform.exit(); }
    @FXML private void onAbout() { /* à venir */ }
}