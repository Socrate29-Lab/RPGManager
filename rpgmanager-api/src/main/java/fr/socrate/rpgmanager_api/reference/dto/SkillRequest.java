package fr.socrate.rpgmanager_api.reference.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillRequest(
    @NotBlank @Size(max = 100) String name,
    @Size(max = 1000) String description,
    @NotNull @Size(min = 1, max =2) Set<Long> baseCharacteristicIDs
) { }
