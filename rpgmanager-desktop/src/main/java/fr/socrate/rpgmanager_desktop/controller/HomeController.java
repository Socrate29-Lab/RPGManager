package fr.socrate.rpgmanager_desktop.controller;

import fr.socrate.rpgmanager_desktop.App;
import fr.socrate.rpgmanager_desktop.SceneManager;
import fr.socrate.rpgmanager_desktop.controller.dialogs.ErrorDialog;
import fr.socrate.rpgmanager_desktop.controller.dialogs.ItemFormDialog;
import fr.socrate.rpgmanager_desktop.controller.dialogs.SkillFormDialog;
import fr.socrate.rpgmanager_desktop.controller.dialogs.TalentFormDialog;
import fr.socrate.rpgmanager_desktop.controller.dialogs.TraitFormDialog;
import fr.socrate.rpgmanager_desktop.model.*;
import fr.socrate.rpgmanager_desktop.service.ApiClient;
import fr.socrate.rpgmanager_desktop.service.Session;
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
import java.util.stream.Collectors;

public class HomeController {

    //Onglet Personnages
    @FXML private TextField characterSearch;
    @FXML private TableView<RpgCharacterSummary> characterTable;
    @FXML private TableColumn<RpgCharacterSummary, String> characterPlayerColumn;
    @FXML private TableColumn<RpgCharacterSummary, String> characterNameColumn;
    @FXML private TableColumn<RpgCharacterSummary, String> characterProfessionColumn;
    @FXML private TableColumn<RpgCharacterSummary, String> characterRenownColumn;
    private final ObservableList<RpgCharacterSummary> characters = FXCollections.observableArrayList();
    @FXML private Button characterDetailButton;

    //Onglet Objets
    @FXML private TextField itemSearch;
    @FXML private TableView<ItemSummary> itemTable;
    @FXML private TableColumn<ItemSummary, String> itemCategoryColumn;
    @FXML private TableColumn<ItemSummary, String> itemNameColumn;
    @FXML private TableColumn<ItemSummary, Number> itemCostColumn;
    @FXML private TableColumn<ItemSummary, String> itemDescriptionColumn;
    private final ObservableList<ItemSummary> items = FXCollections.observableArrayList();
    @FXML private Button itemDetailButton, deleteItemButton;

    //Onglet Talents
    @FXML private TextField talentSearch;
    @FXML private TableView<TalentSummary> talentTable;
    @FXML private TableColumn<TalentSummary, String> talentNameColumn;
    @FXML private TableColumn<TalentSummary, String> talentDescriptionColumn;
    private final ObservableList<TalentSummary> talents = FXCollections.observableArrayList();
    @FXML private Button talentDetailButton, deleteTalentButton;

    //Onglet Traits
    @FXML private TextField traitSearch;
    @FXML private TableView<TraitSummary> traitTable;
    @FXML private TableColumn<TraitSummary, String> traitTypeColumn;
    @FXML private TableColumn<TraitSummary, String> traitNameColumn;
    @FXML private TableColumn<TraitSummary, String> traitModulationColumn;
    @FXML private TableColumn<TraitSummary, Number> traitCostColumn;
    @FXML private TableColumn<TraitSummary, String> traitDescriptionColumn;
    private final ObservableList<TraitSummary> traits = FXCollections.observableArrayList();
    @FXML private Button traitDetailButton, deleteTraitButton;

    //onglet Compétences
    @FXML private TextField skillSearch;
    @FXML private TableView<SkillSummary> skillTable;
    @FXML private TableColumn<SkillSummary, String> skillNameColumn;
    @FXML private TableColumn<SkillSummary, String> skillDescriptionColumn;
    @FXML private TableColumn<SkillSummary, String> skillBaseColumn;
    private final ObservableList<SkillSummary> skills = FXCollections.observableArrayList();
    @FXML private Button skillDetailButton, deleteSkillButton;

    //onglet Joueurs
    @FXML private TextField playerSearch;
    @FXML private TableView<PlayerSummary> playerTable;
    @FXML private TableColumn<PlayerSummary, String> playerRoleColumn;
    @FXML private TableColumn<PlayerSummary, String> playerLoginColumn;
    private final ObservableList<PlayerSummary> players = FXCollections.observableArrayList();
    @FXML private Button playerDetailButton, deletePlayerButton;

    private record ItemEditData(ItemDetail item, List<AmmoTypeRef> ammoTypes) {}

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

        reloadCharacters();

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

        reloadItems();
        deleteItemButton.disableProperty().bind(itemTable.getSelectionModel().selectedItemProperty().isNull());

        // ---------- Talents ----------
        textColumn(talentNameColumn, TalentSummary::name);
        textColumn(talentDescriptionColumn, TalentSummary::description);

        setupTable(talentTable, talentSearch, talentDetailButton, talents,
            (t,q) -> t.name().toLowerCase().contains(q)
                || t.description().toLowerCase().contains(q),
            this::openTalent);

        reloadTalents();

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

        reloadTraits();
        deleteTraitButton.disableProperty().bind(traitTable.getSelectionModel().selectedItemProperty().isNull());

        // ---------- Compétences ----------
        textColumn(skillNameColumn, SkillSummary::name);
        textColumn(skillDescriptionColumn, SkillSummary::description);
        textColumn(skillBaseColumn, s -> s.baseCharacteristics().stream()
            .map(CharacteristicRef::name).collect(Collectors.joining(", ")));

        setupTable(skillTable, skillSearch, skillDetailButton, skills,
            (s, q) -> s.name().toLowerCase().contains(q)
                || s.description().toLowerCase().contains(q),
                this::openSkill);
        
        reloadSkills();
        deleteSkillButton.disableProperty().bind(skillTable.getSelectionModel().selectedItemProperty().isNull());

        // ---------- Joueurs ----------
        textColumn(playerRoleColumn, PlayerSummary::role);
        textColumn(playerLoginColumn, PlayerSummary::login);

        setupTable(playerTable, playerSearch, playerDetailButton, players,
                (p, q) -> p.login().toLowerCase().contains(q)
                    || p.role().toLowerCase().contains(q),
                this::openPlayer);

        reloadPlayers();
        deletePlayerButton.disableProperty().bind(playerTable.getSelectionModel().selectedItemProperty().isNull());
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
        task.setOnFailed(e -> ErrorDialog.show(task.getException()));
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

    private <T> void fetch(Supplier<T> request, Consumer<T> then) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() {
                return request.get();
            }
        };
        task.setOnSucceeded(e -> then.accept(task.getValue()));
        task.setOnFailed(e -> ErrorDialog.show(task.getException()));
        new Thread(task).start();
    }

    private List<AmmoTypeRef> fetchAmmoTypes() {
        return ApiClient.get("/api/ammo-types", new TypeReference<List<AmmoTypeRef>>() {});
    }

    // ----------- Joueurs -----------
    private void reloadPlayers() {
        load("/api/admin/players", new TypeReference<List<PlayerSummary>>() {}, players);
    }

    @FXML
    private void onDeletePlayer() {
        PlayerSummary player = playerTable.getSelectionModel().getSelectedItem();
        long count = characters.stream().filter(c -> c.playerLogin().equals(player.login())).count();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement le joueur '" + player.login() + "' et ses "
                        + count + " personnage(s) ?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().filter(b -> b == ButtonType.YES).isPresent()) {
            saveAndReload(() -> ApiClient.delete("/api/admin/players/" + player.playerID(), Void.class),
                    () -> { reloadPlayers(); reloadCharacters(); });
        }
    }

    // ----------- Personnage -----------
    private void openCharacter(RpgCharacterSummary character) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/character-detail.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(character.name());

            CharacterDetailController controller = loader.getController();
            controller.setCharacter(character.characterID());

            stage.setOnHidden(e -> reloadCharacters());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Impossible d'ouvrir la fiche : " + e.getMessage()).showAndWait();
        }
    }

    private void reloadCharacters () {
        load("/api/admin/characters", new TypeReference<List<RpgCharacterSummary>>() {}, characters);
    }

    // ----------- Talents -----------
    private void openTalent(TalentSummary talent) {
        new TalentFormDialog(talent).showAndWait().ifPresent(request -> 
            saveAndReload(() -> ApiClient.put("/api/admin/talents/" + talent.talentID(), request, TalentSummary.class), this::reloadTalents));
    }

    @FXML 
    private void onNewTalent() {
        new TalentFormDialog(null).showAndWait().ifPresent(request ->
            saveAndReload(() -> ApiClient.post("/api/admin/talents", request, TalentSummary.class), this::reloadTalents));
    }

    @FXML 
    private void onDeleteTalent() {
        TalentSummary talent = talentTable.getSelectionModel().getSelectedItem();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement le talent '" + talent.name() + "' ?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().filter(b -> b == ButtonType.YES).isPresent()) {
            saveAndReload(() -> ApiClient.delete ("/api/admin/talents/" + talent.talentID(), Void.class), this::reloadTalents);
        }
    }

    private void reloadTalents() {
        load("/api/talents", new TypeReference<List<TalentSummary>>() {}, talents);
    }

    // ----------- Traits -----------
    @FXML 
    private void onNewTrait() {
        withCharacteristics(all -> new TraitFormDialog(null, all, List.copyOf(skills)).showAndWait().ifPresent(request ->
            saveAndReload(() -> ApiClient.post("/api/admin/traits", request, TraitSummary.class), this::reloadTraits)));
}   

    private void openTrait(TraitSummary trait) {
        withCharacteristics(all -> new TraitFormDialog(trait, all, List.copyOf(skills)).showAndWait().ifPresent(request ->
                saveAndReload(() -> ApiClient.put("/api/admin/traits/" + trait.traitID(), request, TraitSummary.class),
                        this::reloadTraits)));
    }

    @FXML
    private void onDeleteTrait() {
        TraitSummary trait = traitTable.getSelectionModel().getSelectedItem();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement le trait '" + trait.name() + "' ?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().filter(b -> b == ButtonType.YES).isPresent()) {
            saveAndReload(() -> ApiClient.delete("/api/admin/traits/" + trait.traitID(), Void.class), this::reloadTraits);
        }
    }

    private void reloadTraits() {
        load("/api/traits", new TypeReference<List<TraitSummary>>() {}, traits);
    }

    // ----------- Compétences -----------
    @FXML 
    private void onNewSkill() {
        withCharacteristics(all -> new SkillFormDialog(null, all).showAndWait().ifPresent(request -> 
            saveAndReload(() -> ApiClient.post("/api/admin/skills", request, SkillSummary.class), this::reloadSkills)));
    }

    private void openSkill(SkillSummary skill) {
        withCharacteristics(all -> new SkillFormDialog(skill, all).showAndWait().ifPresent(request ->
            saveAndReload(() -> ApiClient.put("/api/admin/skills/" + skill.skillID(), request, SkillSummary.class), this::reloadSkills)));
    }

    @FXML
    private void onDeleteSkill() {
        SkillSummary skill = skillTable.getSelectionModel().getSelectedItem();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement la compétence '" + skill.name() + "' ?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().filter(b -> b == ButtonType.YES).isPresent()) {
            saveAndReload(() -> ApiClient.delete("/api/admin/skills/" + skill.skillID(), Void.class), this::reloadSkills);
        }
    }

    private void reloadSkills() {
        load("/api/skills", new TypeReference<List<SkillSummary>>() {}, skills);
    }

    private void withCharacteristics(Consumer<List<CharacteristicRef>> then) {
        Task<List<CharacteristicRef>> task = new Task<>() {
            @Override 
            protected List<CharacteristicRef> call() {
                return ApiClient.get("/api/characteristics", new TypeReference<List<CharacteristicRef>>() {});
            }
        };
        task.setOnSucceeded(e -> then.accept(task.getValue()));
        task.setOnFailed(e -> ErrorDialog.show(task.getException()));
        new Thread(task).start();
    }

    private void openPlayer(PlayerSummary player) {
        System.out.println("Ouvrir " + player.playerID());
    }

    private void saveAndReload(Supplier<?> request, Runnable reload) { //Runnable -> Une action sans paramètre ni résultat
        Task<Void> task = new Task<>() {
            @Override 
            protected Void call() {
                request.get();
                return null;
            }
        };
        task.setOnSucceeded(e -> reload.run());
        task.setOnFailed(e -> ErrorDialog.show(task.getException()));
        new Thread(task).start();
    }

    // ----------- Objets -----------
    @FXML 
    private void onNewItem() {
        fetch(this::fetchAmmoTypes, ammoTypes -> 
                new ItemFormDialog(null, ammoTypes).showAndWait().ifPresent(request -> {
                    saveAndReload(() -> ApiClient.post("/api/admin/items", request, ItemDetail.class), this::reloadItems);
                }));
    }

    private void openItem(ItemSummary item) {
        fetch(() -> new ItemEditData(ApiClient.get("/api/items/" + item.itemID(), ItemDetail.class), fetchAmmoTypes()),
            data -> new ItemFormDialog(data.item(), data.ammoTypes()).showAndWait().ifPresent(request ->
                    saveAndReload(() -> ApiClient.put("/api/admin/items/" + item.itemID(), request, ItemDetail.class),
                            this::reloadItems)));
    }

    @FXML 
    private void onDeleteItem() {
        ItemSummary item = itemTable.getSelectionModel().getSelectedItem();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement l'objet'" + item.name() + "' ?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().filter(b -> b == ButtonType.YES).isPresent()) {
            saveAndReload(() -> ApiClient.delete("/api/admin/items/" + item.itemID(), Void.class), this::reloadItems);
        }
    }

    private void reloadItems() {
        load("/api/items", new TypeReference<List<ItemSummary>>() {}, items);
    }

    @FXML private void onLogout() {
        Session.close();
        SceneManager.backToLogin();
    }
    @FXML private void onQuit() { javafx.application.Platform.exit(); }
    @FXML
    private void onAbout() {
        Alert about = new Alert(Alert.AlertType.INFORMATION);
        about.setTitle("À propos");
        about.setHeaderText("RPGManager");
        about.setContentText("Outil du maître du jeu : gestion des fiches de personnages "
                + "et du contenu du jeu.\n\nProjet réalisé par Guillaume.");
        about.showAndWait();
    }
}