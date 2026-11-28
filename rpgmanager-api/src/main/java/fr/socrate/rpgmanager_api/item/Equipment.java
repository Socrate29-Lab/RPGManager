package fr.socrate.rpgmanager_api.item;

import jakarta.persistence.*;

@Entity 
@Table(name = "Equipment")
@PrimaryKeyJoinColumn(name = "itemID")
public abstract class Equipment extends Item {

    @Enumerated(EnumType.STRING) //EnumType.STRING Pour stocker le String et pas sa position dans la liste (1, 2 .. )
    @Column(nullable = false)
    private EquipmentSlot slot;

    protected Equipment() { }

    protected Equipment(String name, String description, int cost, EquipmentSlot slot){
        super(name, description, cost);
        this.slot = slot;
    }

    public EquipmentSlot getSlot() { return this.slot; }

    public void changeSlot(EquipmentSlot slot) {
        this.slot = slot;
    }
}