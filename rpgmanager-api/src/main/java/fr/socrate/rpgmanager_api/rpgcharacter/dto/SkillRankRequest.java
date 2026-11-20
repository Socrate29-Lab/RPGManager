package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import jakarta.validation.constraints.*;

public record SkillRankRequest(@NotNull Long skillID, @Min(0) @Max(5) int rank) { }
