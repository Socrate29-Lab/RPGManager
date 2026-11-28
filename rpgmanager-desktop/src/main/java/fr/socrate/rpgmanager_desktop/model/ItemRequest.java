package fr.socrate.rpgmanager_desktop.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ItemRequest(String itemType, String name, String description, int cost, String slot, Integer damage,
                          String damageType, String weaponRange, Long ammoTypeID, Integer protection, String effect,
                          Integer uses) { } 