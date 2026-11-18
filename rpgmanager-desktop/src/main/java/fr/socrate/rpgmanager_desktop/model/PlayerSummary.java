package fr.socrate.rpgmanager_desktop.model;
import java.util.UUID;

public record PlayerSummary(UUID playerID, String login, String role) { }