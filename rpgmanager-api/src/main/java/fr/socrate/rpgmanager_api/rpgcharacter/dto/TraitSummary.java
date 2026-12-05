package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import fr.socrate.rpgmanager_api.reference.TraitType;

public record TraitSummary(Long traitID, String name, TraitType traitType, int cost, String malus, String description) { }