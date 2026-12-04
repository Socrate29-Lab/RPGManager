package fr.socrate.rpgmanager_desktop.model;

import java.util.List;

public record TraitSummary(Long traitID, String traitType, String name, String modulation, String description, int cost,
                List<ModifierView> characteristicModifiers,
                List<ModifierView> skillModifiers) { }
