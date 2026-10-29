package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record RpgCharacterCreateRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank String height,
        @NotBlank String profession,
        @Positive int lifeMax,
        @Positive int exhaustMax,
        @PositiveOrZero int luck,
        @NotNull Long renownID,
        @NotNull @Size(min = 8, max = 8) @Valid List<CharacteristicInput> characteristics
) {
    public record CharacteristicInput(
            @NotNull Long characID,
            @PositiveOrZero int score
    ) { }
}