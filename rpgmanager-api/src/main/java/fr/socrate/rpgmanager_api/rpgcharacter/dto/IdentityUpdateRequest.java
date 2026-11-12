package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IdentityUpdateRequest(
    @NotBlank @Size(max = 100) String name,
    @NotBlank String height,
    @NotBlank String profession
) { }