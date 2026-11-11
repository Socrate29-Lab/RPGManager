package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemQuantityRequest(
    @NotNull Long itemID,
    @Positive int quantity
) { }
