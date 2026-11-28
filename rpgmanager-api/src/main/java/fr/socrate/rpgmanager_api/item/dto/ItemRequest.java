package fr.socrate.rpgmanager_api.item.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import fr.socrate.rpgmanager_api.item.EquipmentSlot;
import jakarta.validation.constraints.*;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "itemType")
@JsonSubTypes({
    @JsonSubTypes .Type(value = ItemRequest.Weapon.class, name = "WEAPON"),
    @JsonSubTypes .Type(value = ItemRequest.Armor.class, name = "ARMOR"),
    @JsonSubTypes .Type(value = ItemRequest.Accessory.class, name = "ACCESSORY"),
    @JsonSubTypes .Type(value = ItemRequest.Consumable.class, name = "CONSUMABLE"),
    @JsonSubTypes .Type(value = ItemRequest.Ammunition.class, name = "AMMUNITION"),
    @JsonSubTypes .Type(value = ItemRequest.Misc.class, name = "MISC")
})

//sealed --> Seulement ces 6 records peuvent implémenter l'interface, équivalent d'un switch pour le compilateur
public sealed interface ItemRequest {

    String name();
    String description();
    int cost();

    record Weapon(@NotBlank String name, String description, @PositiveOrZero int cost, @NotNull EquipmentSlot slot,
                  @PositiveOrZero  int damage, @NotBlank String damageType, @NotBlank String weaponRange,
                  Long ammoTypeID) implements ItemRequest { }
    
    record Armor (@NotBlank String name, String description, @PositiveOrZero int cost, @PositiveOrZero int protection)
        implements ItemRequest { }

    record Accessory(@NotBlank String name, String description, @PositiveOrZero int cost, String effect)
        implements ItemRequest { }

    record Consumable(@NotBlank String name, String description, @PositiveOrZero int cost, String effect,
                      @Min(1) int uses) implements ItemRequest { }

    record Ammunition(@NotBlank String name, String description, @PositiveOrZero int cost, String effect,
                      @NotNull Long ammoTypeID) implements ItemRequest { }

    record Misc(@NotBlank String name, String description, @PositiveOrZero int cost) implements ItemRequest { }
}
