package fr.socrate.rpgmanager_api.item;

import jakarta.persistence.*;

@Entity 
@Table(name = "Weapon")
@PrimaryKeyJoinColumn (name = "itemID")
public class Weapon extends Equipment {

    @Column(nullable = false)
    private int damage;

    @Column (nullable = false)
    private String damageType;

    @Column(nullable = false)
    private String weaponRange;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ammoTypeID")
    private AmmoType ammoType;

    protected Weapon() { }

    public Weapon(String name, String decription, int cost, EquipmentSlot slot, int damage, String damage_type, String weaponRange, AmmoType ammoType){
        super(name, decription, cost, slot);
        this.damage = damage;
        this.damageType = damage_type;
        this.weaponRange = weaponRange;
        this.ammoType = ammoType;
    }

    public int getDamage() { return this.damage; }
    public String getDamageType() { return  this.damageType; }
    public String getWeaponRange() { return this.weaponRange; }
    public AmmoType getAmmoType() { return this.ammoType; }
}
