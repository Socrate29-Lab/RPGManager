package fr.socrate.rpgmanager_api.reference.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TalentRequest (
    @NotBlank @Size(max=100) String name,
    @Size(max = 1000) String description
) { }
