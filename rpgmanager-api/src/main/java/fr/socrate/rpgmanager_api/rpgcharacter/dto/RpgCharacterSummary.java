package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import java.util.UUID;

public record RpgCharacterSummary(
        String playerLogin,
        UUID characterID,
        String name,
        String profession,
        String renownName,
        int currentLife,
        int lifeMax
) { }