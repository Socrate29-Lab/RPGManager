package fr.socrate.rpgmanager_api.item;

import jakarta.persistence.*;

@Entity
@Table(name = "Armor")
@PrimaryKeyJoinColumn (name = "itemID")
public class Armor extends Equipment {
    
    @Column (nullable = false)
    private int protection;

    protected Armor() { }

    public Armor(String name, String description, int cost, int protection) {
        super(name, description, cost, EquipmentSlot.TORSO);
        this.protection = protection;
    }

    public int getProtection() { return this.protection; }

    public void update(int protection) { this.protection = protection; }
}
