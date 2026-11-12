package fr.socrate.rpgmanager_api.auth.dto;

import java.time.Instant;

public record LoginResponse(String token, Instant expiresAt) { }
