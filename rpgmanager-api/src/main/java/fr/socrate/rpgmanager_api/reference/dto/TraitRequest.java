package fr.socrate.rpgmanager_api.reference.dto;

import java.util.List;

import fr.socrate.rpgmanager_api.reference.TraitType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record TraitRequest(
    @NotNull TraitType traitType,
    @NotBlank @Size(max = 100) String name,
    @Size(max = 100) String modulation,
    @Size(max = 1000) String description,
    @PositiveOrZero  int cost ,
    @NotNull @Valid List<ModifierInput> characteristicModifiers,
    @NotNull @Valid List<ModifierInput> skillModifiers
) {
    public record ModifierInput(@NotNull Long refID, @Min(-5) @Max(5) int value) { }
 }
