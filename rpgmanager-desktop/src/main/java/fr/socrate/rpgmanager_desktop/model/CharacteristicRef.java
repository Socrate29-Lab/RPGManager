package fr.socrate.rpgmanager_desktop.model;

public record CharacteristicRef(Long characID, String name) {
    @Override public String toString() { return name; }
}