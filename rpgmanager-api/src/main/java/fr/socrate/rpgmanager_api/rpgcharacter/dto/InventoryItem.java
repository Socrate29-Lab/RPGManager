package fr.socrate.rpgmanager_api.rpgcharacter.dto;

public record InventoryItem(
        Long itemID,
        String name,
        String itemType,
        int quantity,
        int equippedQuantity,
        int remainingUses,
        int usesPerUnit
) { }