package fr.socrate.rpgmanager_api.reference.entity;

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
    
    public Long getTalentID() { return this.talentID; }
    public String getName() { return this.name; }
    public String getDescription() { return this.description; }
}
