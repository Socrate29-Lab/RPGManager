package fr.socrate.rpgmanager_api.reference.entity;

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

    protected Skill() {}

    public Skill(String name, String description){
        this.name = name;
        this.description = description;
    }

    public Long getSkillID() { return this.skillID; }
    public String getName() { return this.name; }
    public String getDescription() { return this.description; }
}
