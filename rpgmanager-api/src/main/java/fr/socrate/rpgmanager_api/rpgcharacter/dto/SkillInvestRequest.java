package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SkillInvestRequest(
        @NotNull Long skillID,
        @Positive int points
) { }
