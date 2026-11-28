package fr.socrate.rpgmanager_desktop.model;

public record RenownRef(Long renownID, String name) {
    @Override public String toString() { return name; }
}

// le toString qui ne renvoie que name permet de bypasser setCellFactory et setButtonCell