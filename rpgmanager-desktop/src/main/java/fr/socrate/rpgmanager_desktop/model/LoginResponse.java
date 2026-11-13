package fr.socrate.rpgmanager_desktop.model;

import java.time.Instant;

public record LoginResponse(String token, Instant expiresAt) { }
