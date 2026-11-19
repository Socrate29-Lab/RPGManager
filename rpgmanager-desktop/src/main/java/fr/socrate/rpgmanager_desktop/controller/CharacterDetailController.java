package fr.socrate.rpgmanager_desktop.controller;

import fr.socrate.rpgmanager_desktop.model.AmountRequest;
import fr.socrate.rpgmanager_desktop.model.EquipRequest;
import fr.socrate.rpgmanager_desktop.model.ItemQuantityRequest;
import fr.socrate.rpgmanager_desktop.model.ItemSummary;
import fr.socrate.rpgmanager_desktop.model.RpgCharacterDetail;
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

        skillNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        skillInvestedColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().investedPoints()));
        skillTotalColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().total()));

        talentNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        talentLevelColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().level()));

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

        statsLabel.setText("Expérience : " + c.xp() + "    Chance : " + (c.luck() == 1 ? "Disponible" : "Epuisée"));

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

    // ---------- Méthodes de l'équipement ----------
    private static final Set<String> EQUIPMENT_TYPES = Set.of("WEAPON","ARMOR","ACCESSORY");

    private void updateInventoryButtons(InventoryItem item) {
        boolean none = item == null;
        boolean equipment = !none & EQUIPMENT_TYPES.contains(item.itemType());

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
        Task<List<ItemSummary>> task = new Task<>() {
            @Override 
            protected List<ItemSummary> call() {
                return ApiClient.get("/api/items", new TypeReference<List<ItemSummary>>() {});
            }
        };
        task.setOnSucceeded(e -> new ItemPickerDialog(task.getValue()).showAndWait()
                .ifPresent(pick -> call(() -> ApiClient.post(
                    "/api/characters/" + characterID + "/inventory",
                    new ItemQuantityRequest(pick.item().itemID(), pick.quantity()),
                    RpgCharacterDetail.class))));
        task.setOnFailed(e -> showError(task.getException()));
        new Thread(task).start();
    }

    @FXML 
    private void onRemoveItem() {
        InventoryItem item = selectedItem();
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Retirer");
        dialog.setHeaderText("Combien de '" + item.name() + "' retirer ? (" + item.quantity() + "possédés actuellement)");
        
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
        dialog.setHeaderText("Quel objet '" + newItem.name() + "' doit-til remplacer ?");
        return dialog.showAndWait();
    }

    @FXML 
    private void onUnequip() {
        call(() -> ApiClient.post(inventoryPath(selectedItem().itemID()) + "/unequip", RpgCharacterDetail.class));
    }

    @FXML
    private void OnUseItem() {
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
        return dialog.showAndWait().flatMap(text -> {
            try {
                int value = Integer.parseInt(text.trim());
                return value > 0 ? Optional.of(value) : Optional.empty();
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        });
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
}
