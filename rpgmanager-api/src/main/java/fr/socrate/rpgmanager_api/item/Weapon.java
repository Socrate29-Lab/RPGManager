package fr.socrate.rpgmanager_api.item;

import java.util.Optional;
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

    public Weapon(String name, String description, int cost, EquipmentSlot slot, int damage, String damageType, String weaponRange, AmmoType ammoType){
        super(name, description, cost, slot);
        this.damage = damage;
        this.damageType = damageType;
        this.weaponRange = weaponRange;
        this.ammoType = ammoType;
    }

    public int getDamage() { return this.damage; }
    public String getDamageType() { return  this.damageType; }
    public String getWeaponRange() { return this.weaponRange; }
    public Optional<AmmoType> getAmmoType() { return Optional.ofNullable(this.ammoType); }

    public void update(EquipmentSlot slot, int damage, String damageType, String weaponRange, AmmoType ammoType) {
        changeSlot(slot);
        this.damage = damage;
        this.damageType = damageType;
        this.weaponRange = weaponRange;
        this.ammoType = ammoType;
    }
}
