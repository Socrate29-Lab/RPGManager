package fr.socrate.rpgmanager_api.item;

import java.util.Objects;

import jakarta.persistence.*;

@Entity 
@Table(name = "Ammunition")
@PrimaryKeyJoinColumn (name = "itemID")
public class Ammunition extends Item {

    @Column (nullable = false)
    private String effect = "";

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ammoTypeID")
    private AmmoType ammoType;
    
    protected Ammunition() { }

    public Ammunition(String name, String description, int cost, String effect, AmmoType ammoType){
        super(name, description, cost);
        this.effect = Objects.requireNonNullElse("", effect);
        this.ammoType = ammoType;
    }

    public String getEffect() { return this.effect; }
    public AmmoType getAmmoType() { return this.ammoType; }

    public void update(String effect, AmmoType ammoType) {
        this.effect = Objects.requireNonNullElse(effect, "");
        this.ammoType = ammoType;
    }
}
