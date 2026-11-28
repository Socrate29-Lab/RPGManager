package fr.socrate.rpgmanager_api.item.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import fr.socrate.rpgmanager_api.item.EquipmentSlot;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "itemType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = ItemResponse.Weapon.class, name = "WEAPON"),
    @JsonSubTypes.Type(value = ItemResponse.Armor.class, name = "ARMOR"),
    @JsonSubTypes.Type(value = ItemResponse.Accessory.class, name = "ACCESSORY"),
    @JsonSubTypes.Type(value = ItemResponse.Consumable.class, name = "CONSUMABLE"),
    @JsonSubTypes.Type(value = ItemResponse.Ammunition.class, name = "AMMUNITION"),
    @JsonSubTypes.Type(value = ItemResponse.Misc.class, name = "MISC")
})

//sealed --> Seulement ces 6 records peuvent implémenter l'interface, équivalent d'un switch pour le compilateur
public sealed interface ItemResponse {
    
    Long itemID();
    String name();
    String description();
    int cost();

    record Weapon(Long itemID, String name, String description, int cost, EquipmentSlot slot, int damage,
        String damageType, String weaponRange, Long ammoTypeID, String ammoTypeName) implements ItemResponse { }

    record Armor(Long itemID, String name, String description, int cost, EquipmentSlot slot,
        int protection) implements ItemResponse { }
    
    record Accessory(Long itemID, String name, String description, int cost, EquipmentSlot slot,
        String effect) implements ItemResponse { }
    
    record Consumable(Long itemID, String name, String description, int cost, String effect,
        int uses) implements ItemResponse { }

    record Ammunition(Long itemID, String name, String description, int cost, String effect, Long ammoTypeID,
        String ammoTypeName) implements ItemResponse { }

    record Misc(Long itemID, String name, String description, int cost) implements ItemResponse { }
}
