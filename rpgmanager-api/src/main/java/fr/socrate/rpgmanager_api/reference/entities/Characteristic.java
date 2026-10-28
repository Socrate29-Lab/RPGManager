package fr.socrate.rpgmanager_api.reference.entities;

import jakarta.persistence.*;

@Entity 
@Table(name = "Characteristic")
public class Characteristic {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long characID;

    @Column (nullable = false, unique = true)
    private String name;

    @Column (nullable = false)
    private String description;

    protected Characteristic() {}

    public Characteristic(String name, String description){
        this.name = name;
        this.description = description;
    }

    public String getName() { return this.name; }
    public String getDescription() { return this.description; }
}