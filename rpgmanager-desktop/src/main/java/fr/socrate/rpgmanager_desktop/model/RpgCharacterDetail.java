package fr.socrate.rpgmanager_desktop.model;

import java.util.List;
import java.util.UUID;

public record RpgCharacterDetail (
    UUID characterID, String name, String height, String profession, int lifeMax, int currentLife,
    int exhaustMax, int currentExhaust, int xp, int totalXp, int luck, Long renownID, String renownName,
    String status, int skillPointsRemaining, int talentPointsRemaining,

    List<CharacteristicScore> characteristics,
    List<SkillScore> skills,
    List<TalentLevel> talents,
    List<CharacterTrait> traits,
    List<InventoryItem> inventory
) {
    public record CharacteristicScore(Long characID, String name, int baseScore, int score) { }
    public record SkillScore(Long skillID, String name, int investedPoints, int total) { }
    public record TalentLevel(Long talentID, String name, int level) { }
    public record CharacterTrait(Long traitID, String name, String traitType, int cost, String modulation, String description) { }
    public record InventoryItem(Long itemID, String name, String itemType, int quantity, 
        int equippedQuantity, int remainingUses, int usesPerUnit) {
             @Override public String toString() { return name; } 
            }
}
