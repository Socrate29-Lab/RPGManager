package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import jakarta.validation.constraints.NotNull;

public record TraitAddRequest (@NotNull Long traitID) { }