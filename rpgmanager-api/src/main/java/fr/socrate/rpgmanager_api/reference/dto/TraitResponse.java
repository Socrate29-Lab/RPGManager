package fr.socrate.rpgmanager_api.reference.dto;

import fr.socrate.rpgmanager_api.reference.TraitType;

public record TraitResponse(Long traitID, TraitType traitType, String name, String modulation, String description, int cost) { }
