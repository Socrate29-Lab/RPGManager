package fr.socrate.rpgmanager_api.reference.entities;

import jakarta.persistence.*;

@Entity 
@Table(name="Trait")
public class Trait {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long traitID;

    @Column (nullable = false, unique = true)
    private String name;

    @Column (nullable = false)
    private String description;

    @Column (nullable = false)
    private int cost;

    protected Trait() { }

    public Trait(String name, String description, int cost){
        this.name = name;
        this.description = description;
        this.cost = cost;
    }

    public String GetName() { return this.name; }
    public String GetDescription() { return this.description; }
    public int GetCost() { return this.cost; }
}
