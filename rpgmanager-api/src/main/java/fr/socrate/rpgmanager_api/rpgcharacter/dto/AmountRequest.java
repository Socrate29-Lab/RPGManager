package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import jakarta.validation.constraints.Positive;

public record AmountRequest(@Positive  int amount) { }