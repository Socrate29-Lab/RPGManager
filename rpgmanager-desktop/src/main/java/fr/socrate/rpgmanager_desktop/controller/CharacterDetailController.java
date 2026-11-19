package fr.socrate.rpgmanager_desktop.controller;

import fr.socrate.rpgmanager_desktop.model.AmountRequest;
import fr.socrate.rpgmanager_desktop.model.EquipRequest;
import fr.socrate.rpgmanager_desktop.model.ItemQuantityRequest;
import fr.socrate.rpgmanager_desktop.model.ItemSummary;
import fr.socrate.rpgmanager_desktop.model.RpgCharacterDetail;
import fr.socrate.rpgmanager_desktop.model.SkillInvestRequest;
import fr.socrate.rpgmanager_desktop.model.TalentLevelRequest;
import fr.socrate.rpgmanager_desktop.model.TalentSummary;
import fr.socrate.rpgmanager_desktop.model.TraitAddRequest;
import fr.socrate.rpgmanager_desktop.model.TraitSummary;
import fr.socrate.rpgmanager_desktop.model.RpgCharacterDetail.*;
import fr.socrate.rpgmanager_desktop.service.ApiClient;
import fr.socrate.rpgmanager_desktop.service.ApiException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import tools.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class CharacterDetailController {
    
    @FXML private Label nameLabel, identityLabel, lifeLabel, exhaustLabel, statsLabel;
    @FXML private ProgressBar lifeBar, exhaustBar;
    @FXML private Button useLuckButton, restoreLuckButton;

    @FXML private TableView<CharacteristicScore> characteristicTable;
    @FXML private TableColumn<CharacteristicScore, String> characteristicNameColumn;
    @FXML private TableColumn<CharacteristicScore, Number> characteristicScoreColumn;

    @FXML private TableView<CharacterTrait> traitTable;
    @FXML private TableColumn<CharacterTrait, String> traitNameColumn, traitTypeColumn, traitModulationColumn;

    @FXML private TableView<SkillScore> skillTable;
    @FXML private TableColumn<SkillScore, String> skillNameColumn;
    @FXML private TableColumn<SkillScore, Number> skillInvestedColumn, skillTotalColumn;

    @FXML private Button investSkillButton, removeTalentButton, removeTraitButton;

    @FXML private TableView<TalentLevel> talentTable;
    @FXML private TableColumn<TalentLevel, String> talentNameColumn;
    @FXML private TableColumn<TalentLevel, Number> talentLevelColumn;

    @FXML private TableView<InventoryItem> inventoryTable;
    @FXML private TableColumn<InventoryItem, String> inventoryNameColumn, inventoryTypeColumn;
    @FXML private TableColumn<InventoryItem, Number> inventoryQuantityColumn, inventoryEquippedColumn;
    @FXML private TableColumn<InventoryItem, Number> inventoryUsesColumn;
    @FXML private Button removeItemButton, equipButton, unequipButton, useItemButton;

    private UUID characterID;

    @FXML 
    private void initialize() {
        characteristicNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        characteristicScoreColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().score()));
        
        traitNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        traitTypeColumn.setCellValueFactory(c -> new SimpleStringProperty(
            "QUALITY".equals(c.getValue().traitType())? "Qualité" : "Défaut"));
        traitModulationColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().modulation()));
        removeTraitButton.disableProperty().bind(traitTable.getSelectionModel().selectedItemProperty().isNull());

        skillNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        skillInvestedColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().investedPoints()));
        skillTotalColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().total()));
        investSkillButton.disableProperty().bind(skillTable.getSelectionModel().selectedItemProperty().isNull());

        talentNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        talentLevelColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().level()));
        removeTalentButton.disableProperty().bind(talentTable.getSelectionModel().selectedItemProperty().isNull());

        inventoryNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        inventoryTypeColumn.setCellValueFactory(c -> new SimpleStringProperty(itemTypeLabel(c.getValue().itemType())));
        inventoryUsesColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().remainingUses()));
        inventoryQuantityColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().quantity()));
        inventoryEquippedColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().equippedQuantity()));

        inventoryTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, item) -> updateInventoryButtons(item));
        updateInventoryButtons(null);
    }
    
    // appelé par HomeController quand la fenêtre charge
    public void setCharacter(UUID characterID) {
        this.characterID = characterID;
        call(() -> ApiClient.get("/api/characters/" + characterID, RpgCharacterDetail.class));
    }

    // ---------- Affichage ----------
    private  void display(RpgCharacterDetail c) {
        nameLabel.setText(c.name());
        identityLabel.setText(c.profession() + " | " + c.height() + " | " + c.renownName());

        lifeLabel.setText("Points de vie : " + c.currentLife() + " / " + c.lifeMax());
        lifeBar.setProgress(ratio(c.currentLife(), c.lifeMax()));

        exhaustLabel.setText("Fatigue : " + c.currentExhaust() + " / " + c.exhaustMax());
        exhaustBar.setProgress(ratio(c.currentExhaust(), c.exhaustMax()));

        if("CREATION".equals(c.status())) {
            statsLabel.setText("En création - Points de compétence : " + c.skillPointsRemaining()
                + "    Points de talent : " + c.talentPointsRemaining());
        } else {
            statsLabel.setText("XP : " + c.xp() + " (total " + c.totalXp() + ")    Chance : "
            + (c.luck() == 1 ? "Disponible" : "Épuisée"));
        }
        
        characteristicTable.setItems(FXCollections.observableArrayList(c.characteristics()));
        skillTable.setItems(FXCollections.observableArrayList(c.skills()));
        talentTable.setItems(FXCollections.observableArrayList(c.talents()));
        traitTable.setItems(FXCollections.observableArrayList(c.traits()));
        inventoryTable.setItems(FXCollections.observableArrayList(c.inventory()));

        
    }
    
    private double ratio(int current, int max) {
        return max == 0 ? 0 : (double) current / max;
    }

    // ---------- Actions du personnage ----------

    @FXML private void onDamage() { amountAction("Dégâts infligés", "damage"); }
    @FXML private void onHeal() { amountAction("Soins", "heal"); }
    @FXML private void onExhaust() { amountAction("Fatigue subie", "exhaust"); }
    @FXML private void onRest() { amountAction("Fatigue reposée", "rest"); }
    @FXML private void onGainXp() { amountAction( "Expérience gagnée", "xp"); }

    @FXML private void onFullHeal() {
        call(() -> ApiClient.put("/api/characters/" + characterID + "/full-heal", null, RpgCharacterDetail.class));
    }

    @FXML private void onFullRest() {
        call(() -> ApiClient.put("/api/characters/" + characterID + "/full-rest", null, RpgCharacterDetail.class));
    }

    @FXML private void onUseLuck() {
        call(() -> ApiClient.post("/api/characters/" + characterID + "/luck/use", RpgCharacterDetail.class));
    }

    @FXML private void onRestoreLuck() {
        call(() -> ApiClient.put("/api/characters/" + characterID + "/luck/restore", null, RpgCharacterDetail.class));
    }

    @FXML private void onClose() {
        nameLabel.getScene().getWindow().hide();
    }

    @FXML 
    private void onInvestSkill() {
        SkillScore skill = skillTable.getSelectionModel().getSelectedItem();
        askAmount("Points à investir dans '" + skill.name() + " '").ifPresent(points ->
                call(() -> ApiClient.post(characterPath() + "/skills",
                        new SkillInvestRequest(skill.skillID(), points), RpgCharacterDetail.class)));
    }

    @FXML
    private void onSetTalent() {
        loadCatalog("/api/talents", new TypeReference<List<TalentSummary>>() {}, catalog ->
                new CatalogPickerDialog<>("Talent", "Choisissez un talent et son niveau", catalog,
                        TalentSummary::name, "Niveau", 1, 5, 1)
                        .showAndWait()
                        .ifPresent(pick -> call(() -> ApiClient.put(characterPath() + "/talents",
                                new TalentLevelRequest(pick.item().talentID(), pick.value()),
                                RpgCharacterDetail.class))));
    }

    @FXML
    private void onRemoveTalent() {
        TalentLevel talent = talentTable.getSelectionModel().getSelectedItem();
        if (confirm("Retirer le talent « " + talent.name() + " » ?")) {
            call(() -> ApiClient.delete(characterPath() + "/talents/" + talent.talentID(), RpgCharacterDetail.class));
        }
    }

    @FXML
    private void onAddTrait() {
        Set<Long> owned = traitTable.getItems().stream()
                .map(CharacterTrait::traitID)
                .collect(Collectors.toSet());

        loadCatalog("/api/traits", new TypeReference<List<TraitSummary>>() {}, catalog -> {
            List<TraitSummary> available = catalog.stream()
                    .filter(t -> !owned.contains(t.traitID()))   // on ne propose pas un trait déjà possédé
                    .toList();

            new CatalogPickerDialog<>("Ajouter un trait", "Choisissez un trait", available,
                    t -> t.name() + "  (" + ("QUALITY".equals(t.traitType()) ? "Qualité" : "Défaut") + ", " + t.cost() + ")")
                    .showAndWait()
                    .ifPresent(pick -> call(() -> ApiClient.post(characterPath() + "/traits",
                            new TraitAddRequest(pick.item().traitID()), RpgCharacterDetail.class)));
        });
    }

    @FXML
    private void onRemoveTrait() {
        CharacterTrait trait = traitTable.getSelectionModel().getSelectedItem();
        if (confirm("Retirer le trait « " + trait.name() + " » ?")) {
            call(() -> ApiClient.delete(characterPath() + "/traits/" + trait.traitID(), RpgCharacterDetail.class));
        }
    }

    // ---------- Méthodes de l'équipement ----------
    private static final Set<String> EQUIPMENT_TYPES = Set.of("WEAPON","ARMOR","ACCESSORY");

    private void updateInventoryButtons(InventoryItem item) {
        boolean none = item == null;
        boolean equipment = !none && EQUIPMENT_TYPES.contains(item.itemType());

        removeItemButton.setDisable(none);
        equipButton.setDisable(!equipment || item.equippedQuantity() >= item.quantity());
        unequipButton.setDisable(!equipment || item.equippedQuantity() == 0);
        useItemButton.setDisable(none || !"CONSUMABLE".equals(item.itemType()));
    }

    private String itemTypeLabel(String type) {
        return switch (type) {
            case "WEAPON" -> "Arme";
            case "ARMOR" -> "Armure";
            case "ACCESSORY" -> "Accessoire";
            case "CONSUMABLE" -> "Consommable";
            case "AMMUNITION" -> "Munition";
            default -> "Divers";
        };
    }

    private InventoryItem selectedItem() {
        return inventoryTable.getSelectionModel().getSelectedItem();
    }

    private String inventoryPath(Long itemID) {
        return "/api/characters/" + characterID + "/inventory/" + itemID;
    }

    @FXML 
    private void onAddItem() {
        loadCatalog("/api/items", new TypeReference<List<ItemSummary>>() {}, catalog ->
            new CatalogPickerDialog<>("Ajouter un objet", "Choisissez un objet et sa quantité", catalog,
                i -> i.name() + " (" + itemTypeLabel(i.itemType()) + ")", "Quantité", 1, 999, 1)
            .showAndWait()
            .ifPresent(pick -> call(() -> ApiClient.post(characterPath() + "/inventory",
                    new ItemQuantityRequest(pick.item().itemID(), pick.value()),
                    RpgCharacterDetail.class))));
    }

    @FXML 
    private void onRemoveItem() {
        InventoryItem item = selectedItem();
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Retirer");
        dialog.setHeaderText("Combien de '" + item.name() + "' retirer ? (" + item.quantity() + " possédés actuellement)");
        
        dialog.showAndWait().flatMap(this::parsePositive).ifPresent(quantity -> 
            call(() -> ApiClient.delete(inventoryPath(item.itemID()) + "?quantity=" + quantity, RpgCharacterDetail.class)));
        }

    @FXML 
    private void onEquip() {
        equip(selectedItem(), null);
    }

    private void equip(InventoryItem item, Long replaceItemId) {
        call(() -> ApiClient.post(inventoryPath(item.itemID()) + "/equip",
                        new EquipRequest(replaceItemId), RpgCharacterDetail.class),
            error -> {
                // Si l'API ne sait pas quel item remplacer, on demande au MJ et on réessaye
                if(error instanceof ApiException api && api.getStatus() == 409 && api.getMessage().startsWith("Précisez")) {
                    askReplacement(item).ifPresent(replace -> equip(item, replace.itemID()));
                } else {
                    showError(error);
                }
            });
    }

    private Optional <InventoryItem> askReplacement(InventoryItem newItem) {
        List<InventoryItem> equipped = inventoryTable.getItems().stream()
                .filter(i -> i.equippedQuantity() > 0 && !i.itemID().equals(newItem.itemID()))
                .toList();
        
        ChoiceDialog<InventoryItem> dialog = new ChoiceDialog<>(equipped.isEmpty() ? null : equipped.get(0), equipped);
        dialog.setTitle("Remplacer un équipement");
        dialog.setHeaderText("Quel objet '" + newItem.name() + "' doit-t-il remplacer ?");
        return dialog.showAndWait();
    }

    @FXML 
    private void onUnequip() {
        call(() -> ApiClient.post(inventoryPath(selectedItem().itemID()) + "/unequip", RpgCharacterDetail.class));
    }

    @FXML
    private void onUseItem() {
        call(() -> ApiClient.post(inventoryPath(selectedItem().itemID()) + "/use", RpgCharacterDetail.class));
    }

    // Demande le montant pour les routes POST puis les appelle
    private void amountAction(String question, String route) {
        askAmount(question).ifPresent(amount -> call(() -> ApiClient.post(
            "/api/characters/" + characterID + "/" + route,
            new AmountRequest(amount),
            RpgCharacterDetail.class)));
    }

    private Optional<Integer> parsePositive(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value > 0 ? Optional.of(value) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        } 
    }

    private Optional<Integer> askAmount(String question) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Montant");
        dialog.setHeaderText(question);
        return dialog.showAndWait().flatMap(this::parsePositive);
    }

    private void call(Supplier<RpgCharacterDetail> request) {
        call(request, this::showError);
    }

    // Execute un appel API, puis affiche le personnage renvoyé
    private void call(Supplier<RpgCharacterDetail> request, Consumer<Throwable> onError) {
        Task<RpgCharacterDetail> task = new Task<>() {
            @Override 
            protected RpgCharacterDetail call() {
                return request.get();
            }
        };
        task.setOnSucceeded(e -> display(task.getValue()));
        task.setOnFailed(e -> onError.accept(task.getException()));
        new Thread(task).start();
    }

    private void showError(Throwable error) {
        new Alert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
    }

    private <T> void loadCatalog(String path, TypeReference<List<T>> type, Consumer<List<T>> then) {
        Task<List<T>> task = new Task<>() {
            @Override protected List<T> call() {
                return ApiClient.get(path, type);
            }
        };
        task.setOnSucceeded(e -> then.accept(task.getValue()));
        task.setOnFailed(e -> showError(task.getException()));
        new Thread(task).start();
    }

    private String characterPath() {
        return "/api/characters/" + characterID;
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }
}
