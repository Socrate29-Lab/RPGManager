package fr.socrate.rpgmanager_desktop.model;

import java.util.Set;

public record SkillRequest(String name, String description, Set<Long> baseCharacteristicIDs) { }
