package fr.socrate.rpgmanager_desktop.model;

import java.util.List;

public record SkillSummary (Long skillID, String name, String description, List<CharacteristicRef> baseCharacteristics) { }
