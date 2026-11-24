package fr.socrate.rpgmanager_api.reference.dto;

import fr.socrate.rpgmanager_api.reference.TraitType;
import jakarta.validation.constraints.*;

public record TraitRequest(
    @NotNull TraitType traitType,
    @NotBlank @Size(max = 100) String name,
    @Size(max = 100) String modulation,
    @Size(max = 1000) String description,
    @PositiveOrZero  int cost 
) { }
