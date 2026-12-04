package fr.socrate.rpgmanager_api.reference.dto;

import java.util.List;

import fr.socrate.rpgmanager_api.reference.TraitType;

public record TraitResponse(Long traitID, TraitType traitType, String name, String modulation,
                        String description, int cost,
                        List<ModifierView> characteristicModifiers,
                        List<ModifierView> skillModifiers) {
    public record ModifierView(Long refID, String name, int value) { }                        
}
