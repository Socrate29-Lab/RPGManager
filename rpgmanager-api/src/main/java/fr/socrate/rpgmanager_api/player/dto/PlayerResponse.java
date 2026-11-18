package fr.socrate.rpgmanager_api.player.dto;
import fr.socrate.rpgmanager_api.player.Role;
import java.util.UUID;

public record PlayerResponse(UUID playerID, String login, Role role) {}