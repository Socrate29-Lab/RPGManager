package fr.socrate.rpgmanager_api.rpgcharacter.dto;

public record SkillScore(Long skillID, String name, int investedPoints, int total, int baseValue) { }