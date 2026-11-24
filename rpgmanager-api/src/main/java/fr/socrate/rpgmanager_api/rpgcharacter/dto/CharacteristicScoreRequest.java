package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CharacteristicScoreRequest(
    @NotNull Long characID,
    @Min(0) @Max(5) int score
) { }
