package fr.socrate.rpgmanager_api.reference.entities;

import jakarta.persistence.*;

@Entity 
@Table(name = "Talent")
public class Talent {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long talentID;

    @Column (nullable = false, unique = true)
    private String name;

    @Column (nullable = false)
    private String description;

    protected Talent() { }

    public Talent(String name, String description){
        this.name = name;
        this.description = description;
    }
    
    public String GetName() { return this.name; }
    public String GetDescription() { return this.description; }
}
