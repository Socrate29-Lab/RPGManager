package fr.socrate.rpgmanager_api.reference.entity;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.*;

@Entity
@Table(name = "Skill")
public class Skill {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long skillID;

    @Column (nullable = false, unique = true)
    private String name;

    @Column (nullable = false)
    private String description;

    @ManyToMany
    @JoinTable(
            name = "skillCharacteristic",
            joinColumns = @JoinColumn(name = "skillID"),
            inverseJoinColumns = @JoinColumn(name = "characID")
    )

    private Set<Characteristic> baseCharacteristics = new HashSet<>();
    
    public Set<Characteristic> getBaseCharacteristics() {
        return Collections.unmodifiableSet(baseCharacteristics);
    }

    protected Skill() {}

    public Skill(String name, String description, Set<Characteristic> baseCharacteristics) {
        update(name, description, baseCharacteristics);
    }

    public void update(String name, String description, Set<Characteristic> baseCharacteristics) {
        if (baseCharacteristics.isEmpty() || baseCharacteristics.size() > 2) {
            throw new IllegalArgumentException("Une compétence repose sur 1 ou 2 caractéristiques");
        }
        this.name = name;
        this.description = Objects.requireNonNullElse(description, "");
        this.baseCharacteristics.clear();
        this.baseCharacteristics.addAll(baseCharacteristics);
    }

    public Long getSkillID() { return this.skillID; }
    public String getName() { return this.name; }
    public String getDescription() { return this.description; }

}