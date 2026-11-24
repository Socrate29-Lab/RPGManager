package fr.socrate.rpgmanager_api.reference.dto;

import java.util.List;

public record SkillResponse(Long skillID, String name, String description, List<CharacteristicRef> baseCharacteristics) { }