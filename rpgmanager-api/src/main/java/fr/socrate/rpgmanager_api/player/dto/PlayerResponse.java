package fr.socrate.rpgmanager_api.player.dto;
import java.util.UUID;

public record PlayerResponse(UUID playerID, String login) {}