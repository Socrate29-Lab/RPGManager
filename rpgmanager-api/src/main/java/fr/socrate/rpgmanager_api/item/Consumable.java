package fr.socrate.rpgmanager_api.item;

import java.util.Objects;

import jakarta.persistence.*;

@Entity 
@Table(name = "Consumable")
@PrimaryKeyJoinColumn (name = "itemID")
public class Consumable extends Item {
    
    @Column (nullable = false)
    private String effect = "";

    @Column (nullable = false)
    private int uses = 1;

    protected Consumable() { }

    public Consumable(String name, String description, int cost, String effect, int uses){
        super(name, description, cost);
        this.effect = Objects.requireNonNullElse(effect,"");
        this.uses = uses;
    }

    public String getEffect() { return this.effect; }
    public int getUses() { return this.uses; }

    public void update(String effect, int uses) {
        this.effect = Objects.requireNonNullElse(effect, "");
        this.uses = uses;
    }
}
