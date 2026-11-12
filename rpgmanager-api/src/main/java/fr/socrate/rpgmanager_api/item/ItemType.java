package fr.socrate.rpgmanager_api.item;

import org.hibernate.Hibernate;

public enum ItemType {
    WEAPON, ARMOR, ACCESSORY, CONSUMABLE, AMMUNITION, MISC;

    public static ItemType of(Item item) {
        return switch(Hibernate.unproxy(item)) {
            case Weapon w -> WEAPON;
            case Armor a -> ARMOR;
            case Accessory a -> ACCESSORY;
            case Consumable c -> CONSUMABLE;
            case Ammunition a -> AMMUNITION;
            default -> MISC;
        };
    }
}
