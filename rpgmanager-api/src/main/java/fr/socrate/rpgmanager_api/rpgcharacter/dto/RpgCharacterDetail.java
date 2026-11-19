package fr.socrate.rpgmanager_api.rpgcharacter.dto;

import java.util.List;
import java.util.UUID;

import fr.socrate.rpgmanager_api.rpgcharacter.CharacterStatus;

public record RpgCharacterDetail(
        UUID characterID,
        String name,
        String height,
        String profession,
        int lifeMax, int currentLife,
        int exhaustMax, int currentExhaust,
        int xp, int totalXp, int luck,
        Long renownID, String renownName,
        CharacterStatus status,
        int skillPointsRemaining, int talentPointsRemaining,
        List<CharacteristicScore> characteristics,
        List<SkillScore> skills,
        List<TalentLevel> talents,
        List<TraitSummary> traits,
        List<InventoryItem> inventory
) { }