package fr.socrate.rpgmanager_desktop.model;

public record ItemDetail(String itemType, Long itemID, String name, String description, int cost, String slot,
                         Integer damage, String damageType, String weaponRange, Long ammoTypeID, String ammoTypeName,
                         Integer protection, String effect, Integer uses) { }
