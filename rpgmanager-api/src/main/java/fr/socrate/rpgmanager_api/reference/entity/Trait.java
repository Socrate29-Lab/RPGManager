package fr.socrate.rpgmanager_api.reference.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import fr.socrate.rpgmanager_api.reference.TraitType;
import jakarta.persistence.*;

@Entity 
@Table(name="Trait")
public class Trait {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long traitID;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TraitType traitType = TraitType.FLAW;

    @Column (nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String modulation = "";

    @Column (nullable = false)
    private String description = "";

    @Column (nullable = false)
    private int cost;

    @OneToMany(mappedBy = "trait", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TraitCharacteristicModifier> characteristicModifiers = new ArrayList<>();

    @OneToMany(mappedBy = "trait", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TraitSkillModifier> skillModifiers = new ArrayList<>();

    protected Trait() { }

    public Trait(TraitType traitType, String name, String modulation, String description, int cost){
        this.traitType = traitType;
        this.name = name;
        this.modulation = modulation;
        this.description = Objects.requireNonNullElse(description, "");
        this.cost = Objects.requireNonNullElse(cost, 0);
    }

    public Long getTraitID() { return this.traitID; }
    public TraitType getTraitType() { return this.traitType; }
    public String getName() { return this.name; }
    public String getModulation() { return this.modulation; }
    public String getDescription() { return this.description; }
    public int getCost() { return this.cost; }
    public List<TraitCharacteristicModifier> getCharacteristicModifiers() { return List.copyOf(characteristicModifiers); }
    public List<TraitSkillModifier> getSkillModifiers() { return List.copyOf(skillModifiers); }

    public void update(TraitType traitType, String name, String modulation, String description, int cost) {
        this.traitType = traitType;
        this.name = name;
        this.modulation = modulation;
        this.description = Objects.requireNonNullElse(description, "");
        this.cost = Objects.requireNonNullElse(cost, 0);
    }

    public int characteristicModifier(Long characID) {
        return characteristicModifiers.stream()
                .filter(m -> m.getCharacteristic().getCharacID().equals(characID))
                .mapToInt(TraitCharacteristicModifier::getModifier)
                .sum();
    }

    public int skillModifier(Long skillID) {
        return skillModifiers.stream()
                .filter(m -> m.getSkill().getSkillID().equals(skillID))
                .mapToInt(TraitSkillModifier::getModifier)
                .sum();
    }

    public void replaceCharacteristicModifiers(Map<Characteristic, Integer> wanted) {
        //On retire ceux que ne sont plus voulus et on met à jour ceux qui restent ...
        characteristicModifiers.removeIf(m -> !wanted.containsKey(m.getCharacteristic()));
        for (TraitCharacteristicModifier m : characteristicModifiers) {
            m.changeModifier(wanted.get(m.getCharacteristic()));
        }
        // puis on ajoute seulement les nouveaux
        Set<Characteristic> existing = characteristicModifiers.stream()
                .map(TraitCharacteristicModifier::getCharacteristic)
                .collect(Collectors.toSet());
        wanted.forEach((c, value) -> {
            if (!existing.contains(c)) characteristicModifiers.add(new TraitCharacteristicModifier(this, c, value));
        });
    }

    // Meme méthode mais pour les compétences
    public void replaceSkillModifiers(Map<Skill, Integer> wanted) {
        skillModifiers.removeIf(m -> !wanted.containsKey(m.getSkill()));
        for (TraitSkillModifier m : skillModifiers) {
            m.changeModifier(wanted.get(m.getSkill()));
        }
        Set<Skill> existing = skillModifiers.stream()
                .map(TraitSkillModifier::getSkill)
                .collect(Collectors.toSet());
        wanted.forEach((s, value) -> {
            if (!existing.contains(s)) skillModifiers.add(new TraitSkillModifier(this, s, value));
        });
    }
}
