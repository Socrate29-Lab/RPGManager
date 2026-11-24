package fr.socrate.rpgmanager_api.reference.entity;

import java.util.Objects;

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

    public void update(TraitType traitType, String name, String modulation, String description, int cost) {
        this.traitType = traitType;
        this.name = name;
        this.modulation = modulation;
        this.description = Objects.requireNonNullElse(description, "");
        this.cost = Objects.requireNonNullElse(cost, 0);
    }
}
