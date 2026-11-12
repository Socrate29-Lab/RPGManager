package fr.socrate.rpgmanager_api.item;

import jakarta.persistence.*;

@Entity 
@Table(name = "AmmoType")
public class AmmoType {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ammoTypeID;

    @Column(nullable = false)
    private String name;

    protected AmmoType() { }

    public AmmoType(String name) {
        this.name = name;
    }

    public Long getAmmoTypeID() { return this.ammoTypeID; }
    public String getName() { return this.name; }
}
