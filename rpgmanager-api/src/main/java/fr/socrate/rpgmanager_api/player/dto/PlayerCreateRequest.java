package fr.socrate.rpgmanager_api.player.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlayerCreateRequest(
        @NotBlank @Size (min=3, max = 50) String login,
        @NotBlank @Size  (min=8) String password
) {}