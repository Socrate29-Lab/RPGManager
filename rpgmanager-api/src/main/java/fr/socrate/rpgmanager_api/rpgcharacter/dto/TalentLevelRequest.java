package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import jakarta.validation.constraints.*;

public record TalentLevelRequest(@NotNull Long talentID, @Min(1) @Max(5) int level) { }
