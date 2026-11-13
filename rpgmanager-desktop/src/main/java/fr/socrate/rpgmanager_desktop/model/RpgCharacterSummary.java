package fr.socrate.rpgmanager_desktop.model;

import java.util.UUID;

public record RpgCharacterSummary(String playerLogin, UUID characterID, String name, String profession,
      String renownName, int currentLife, int lifeMax) { }