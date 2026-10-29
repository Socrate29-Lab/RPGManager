package fr.socrate.rpgmanager_api.reference.entity;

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

    public Trait(String name, String description, int cost){
        this.name = name;
        this.description = description;
        this.cost = cost;
    }

    public Long getTraitID() { return this.traitID; }
    public TraitType getTraitType() { return this.traitType; }
    public String getName() { return this.name; }
    public String getModulation() { return this.modulation; }
    public String getDescription() { return this.description; }
    public int getCost() { return this.cost; }
}
