package fr.socrate.rpgmanager_api.item;

import java.util.Objects;

import jakarta.persistence.*;

@Entity
@Table(name = "Accessory")
@PrimaryKeyJoinColumn (name = "itemID")
public class Accessory extends Equipment {
    
    @Column (nullable = false)
    private String effect = "";

    protected Accessory() { }

    public Accessory(String name, String description, int cost, String effect) {
        super(name, description, cost, EquipmentSlot.ACCESSORY);
        this.effect = Objects.requireNonNullElse("", effect);
    }

    public String getEffect() { return this.effect; }

    public void update(String effect) { this.effect = Objects.requireNonNullElse(effect, ""); }
}
