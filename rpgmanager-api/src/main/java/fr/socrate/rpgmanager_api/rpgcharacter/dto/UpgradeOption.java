package fr.socrate.rpgmanager_api.rpgcharacter.dto;

public record UpgradeOption(
        String kind,          // "CHARACTERISTIC", "SKILL" ou "TALENT"
        Long refID,
        String name,
        int currentRank,
        int targetRank,
        int cost
) { }
