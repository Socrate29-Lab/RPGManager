package fr.socrate.rpgmanager_api.reference.entities;

import jakarta.persistence.*;

@Entity 
@Table(name="Renown")
public class Renown {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long renownID;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    protected Renown() { }

    public Renown(String name, String description){
        this.name = name;
        this.description = description;
    }

    public String getName() { return this.name; }
    public String getDescription() { return this.description; }
}
