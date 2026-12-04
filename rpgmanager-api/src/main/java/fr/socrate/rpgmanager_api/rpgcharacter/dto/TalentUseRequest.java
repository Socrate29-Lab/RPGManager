package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record TalentUseRequest(@Min(1) @Max(5) int level) { }