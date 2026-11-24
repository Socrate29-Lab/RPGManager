package fr.socrate.rpgmanager_desktop.controller;

import fr.socrate.rpgmanager_desktop.App;
import fr.socrate.rpgmanager_desktop.model.*;
import fr.socrate.rpgmanager_desktop.service.ApiClient;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import tools.jackson.core.type.TypeReference;

import java.io.IOException;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class HomeController {

    //Onglet Personnages
    @FXML private TextField characterSearch;
    @FXML private Button characterDetailButton;
    @FXML private TableView<RpgCharacterSummary> characterTable;
    @FXML private TableColumn<RpgCharacterSummary, String> characterPlayerColumn;
    @FXML private TableColumn<RpgCharacterSummary, String> characterNameColumn;
    @FXML private TableColumn<RpgCharacterSummary, String> characterProfessionColumn;
    @FXML private TableColumn<RpgCharacterSummary, String> characterRenownColumn;
    private final ObservableList<RpgCharacterSummary> characters = FXCollections.observableArrayList();

    //Onglet Objets
    @FXML private TextField itemSearch;
    @FXML private Button itemDetailButton;
    @FXML private TableView<ItemSummary> itemTable;
    @FXML private TableColumn<ItemSummary, String> itemCategoryColumn;
    @FXML private TableColumn<ItemSummary, String> itemNameColumn;
    @FXML private TableColumn<ItemSummary, Number> itemCostColumn;
    @FXML private TableColumn<ItemSummary, String> itemDescriptionColumn;
    private final ObservableList<ItemSummary> items = FXCollections.observableArrayList();

    //Onglet Talents
    @FXML private TextField talentSearch;
    @FXML private Button talentDetailButton;
    @FXML private TableView<TalentSummary> talentTable;
    @FXML private TableColumn<TalentSummary, String> talentNameColumn;
    @FXML private TableColumn<TalentSummary, String> talentDescriptionColumn;
    private final ObservableList<TalentSummary> talents = FXCollections.observableArrayList();
    @FXML private Button deleteTalentButton;

    //Onglet Traits
    @FXML private TextField traitSearch;
    @FXML private Button traitDetailButton;
    @FXML private TableView<TraitSummary> traitTable;
    @FXML private TableColumn<TraitSummary, String> traitTypeColumn;
    @FXML private TableColumn<TraitSummary, String> traitNameColumn;
    @FXML private TableColumn<TraitSummary, String> traitModulationColumn;
    @FXML private TableColumn<TraitSummary, Number> traitCostColumn;
    @FXML private TableColumn<TraitSummary, String> traitDescriptionColumn;
    private final ObservableList<TraitSummary> traits = FXCollections.observableArrayList();
    @FXML private Button deleteTraitButton;

    //onglet Compétences
    @FXML TextField skillSearch;
    @FXML private Button skillDetailButton;
    @FXML private TableView<SkillSummary> skillTable;
    @FXML private TableColumn<SkillSummary, String> skillNameColumn;
    @FXML private TableColumn<SkillSummary, String> skillDescriptionColumn;
    private final ObservableList<SkillSummary> skills = FXCollections.observableArrayList();

    //onglet Joueurs
    @FXML private TextField playerSearch;
    @FXML private Button playerDetailButton;
    @FXML private TableView<PlayerSummary> playerTable;
    @FXML private TableColumn<PlayerSummary, String> playerRoleColumn;
    @FXML private TableColumn<PlayerSummary, String> playerLoginColumn;
    private final ObservableList<PlayerSummary> players = FXCollections.observableArrayList();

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

        load("/api/admin/characters", new TypeReference<List<RpgCharacterSummary>>() {}, characters);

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

        deleteTalentButton.disableProperty().bind(talentTable.getSelectionModel().selectedItemProperty().isNull());

        // ---------- Traits ----------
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
        deleteTraitButton.disableProperty().bind(traitTable.getSelectionModel().selectedItemProperty().isNull());

        // ---------- Compétences ----------
        textColumn(skillNameColumn, SkillSummary::name);
        textColumn(skillDescriptionColumn, SkillSummary::description);

        setupTable(skillTable, skillSearch, skillDetailButton, skills,
            (s, q) -> s.name().toLowerCase().contains(q)
                || s.description().toLowerCase().contains(q),
                this::openSkill);
        
        load("/api/skills", new TypeReference<List<SkillSummary>>() {}, skills);

        // ---------- Joueurs ----------
        textColumn(playerRoleColumn, PlayerSummary::role);
        textColumn(playerLoginColumn, PlayerSummary::login);

        setupTable(playerTable, playerSearch, playerDetailButton, players,
                (p, q) -> p.login().toLowerCase().contains(q)
                    || p.role().toLowerCase().contains(q),
                this::openPlayer);

        load("/api/admin/players", new TypeReference<List<PlayerSummary>>() {}, players);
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
    private void onItemDetail() {
        openItem(itemTable.getSelectionModel().getSelectedItem());
    }
    private void openItem(ItemSummary item) {
        System.out.println("Ouvrir " + item.itemID());
    }

    @FXML 
    private void onTraitDetail() {
        openTrait(traitTable.getSelectionModel().getSelectedItem());
    }

    @FXML 
    private void onSkillDetail() {
        openSkill(skillTable.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void onPlayerDetail() {
        openPlayer(playerTable.getSelectionModel().getSelectedItem());
    }

    // ----------- Personnage -----------
    @FXML
    private void onCharacterDetail() {
        openCharacter(characterTable.getSelectionModel().getSelectedItem());
    }

    private void openCharacter(RpgCharacterSummary character) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/character-detail.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(character.name());

            CharacterDetailController controller = loader.getController();
            controller.setCharacter(character.characterID());

            stage.setOnHidden(e -> load("/api/admin/characters",
                    new TypeReference<List<RpgCharacterSummary>>() {}, characters));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Impossible d'ouvrir la fiche : " + e.getMessage()).showAndWait();
        }
    }

    // ----------- Talents -----------
    @FXML 
    private void onTalentDetail() {
        openTalent(talentTable.getSelectionModel().getSelectedItem());
    }

    private void openTalent(TalentSummary talent) {
        new TalentFormDialog(talent).showAndWait().ifPresent(request -> 
            saveAndReloadTalents(() -> ApiClient.put("/api/admin/talents/" + talent.talentID(), request, TalentSummary.class)));
    }

    @FXML 
    private void onNewTalent() {
        new TalentFormDialog(null).showAndWait().ifPresent(request ->
            saveAndReloadTalents(() -> ApiClient.post("/api/admin/talents", request, TalentSummary.class)));
    }

    @FXML 
    private void onDeleteTalent() {
        TalentSummary talent = talentTable.getSelectionModel().getSelectedItem();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement le talent '" + talent.name() + "' ?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().filter(b -> b == ButtonType.YES).isPresent()) {
            saveAndReloadTalents(() -> ApiClient.delete ("/api/admin/talents/" + talent.talentID(), Void.class));
        }
    }

    private void saveAndReloadTalents(Supplier<?> request) {
            Task<Void> task = new Task<>() {
                @Override 
                protected Void call() {
                    request.get();
                    return null;
                }
            };
            task.setOnSucceeded(e -> load("/api/talents", new TypeReference<List<TalentSummary>>() {}, talents));
            task.setOnFailed(e -> new Alert(Alert.AlertType.ERROR, task.getException().getMessage()).showAndWait());
            new Thread(task).start();
    }

    // ----------- Traits -----------
    @FXML 
    private void onNewTrait() {
        new TraitFormDialog(null).showAndWait().ifPresent(request -> 
            saveAndReloadTraits(() -> ApiClient.post("/api/admin/traits", request, TraitSummary.class)));
    }
    private void openTrait(TraitSummary trait) {
        new TraitFormDialog(trait).showAndWait().ifPresent(request ->
            saveAndReloadTraits(() -> ApiClient.put("/api/admin/traits/" + trait.traitID(), request, TraitSummary.class)));
    }

    @FXML
    private void onDeleteTrait() {
        TraitSummary trait = traitTable.getSelectionModel().getSelectedItem();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement le trait '" + trait.name() + "' ?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().filter(b -> b == ButtonType.YES).isPresent()) {
            saveAndReloadTraits(() -> ApiClient.delete("/api/admin/traits/" + trait.traitID(), Void.class));
        }
    }

    private void saveAndReloadTraits(Supplier<?> request) {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                request.get();
                return null;
            }
        };
        task.setOnSucceeded(e -> load("/api/traits", new TypeReference<List<TraitSummary>>() {}, traits));
        task.setOnFailed(e -> new Alert(Alert.AlertType.ERROR, task.getException().getMessage()).showAndWait());
        new Thread(task).start();
    }

    private void openSkill(SkillSummary skill) {
        System.out.println("Ouvrir " + skill.skillID());
    }

    private void openPlayer(PlayerSummary player) {
        System.out.println("Ouvri " + player.playerID());
    }

    @FXML private void onLogout() { /* à venir */ }
    @FXML private void onQuit() { javafx.application.Platform.exit(); }
    @FXML private void onAbout() { /* à venir */ }
}