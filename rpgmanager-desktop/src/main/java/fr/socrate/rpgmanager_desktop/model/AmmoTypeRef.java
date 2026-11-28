package fr.socrate.rpgmanager_desktop.model;

public record AmmoTypeRef(Long ammoTypeID, String name) {
    @Override public String toString() { return name; }
}
