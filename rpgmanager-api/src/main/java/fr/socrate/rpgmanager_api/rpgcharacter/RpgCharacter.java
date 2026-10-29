package fr.socrate.rpgmanager_api.rpgcharacter;

import fr.socrate.rpgmanager_api.rpgcharacter.linktables.CharCharacteristic;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import fr.socrate.rpgmanager_api.player.Player;
import fr.socrate.rpgmanager_api.reference.entity.Characteristic;
import fr.socrate.rpgmanager_api.reference.entity.Renown;
import jakarta.persistence.*;

@Entity
@Table(name = "RpgCharacter")
public class RpgCharacter {
    
    @Id
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID characterID; 

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String height;

    @Column(nullable = false)
    private String profession;

    @Column(nullable = false)
    private int lifeMax;

    @Column(nullable = false)
    private int currentLife;

    @Column(nullable = false)
    private int exhaustMax;

    @Column(nullable = false)
    private int currentExhaust;

    @Column (nullable = false)
    private int xp;

    @Column(nullable = false)
    private int luck;

    //Clé étrangère vers Player
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "playerID")
    private Player player;

    //Clé étrangère vers Renown
    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "renownID")
    private Renown renown;

    //Clé étrangère de CharCharacteristic
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CharCharacteristic> characteristics = new ArrayList<>();

    protected RpgCharacter() { }

    public RpgCharacter(Player player, String name) {
        this.player = player;
        this.name = name;
    }

    public void addCharacteristic(Characteristic characteristic, int score) {
        characteristics.add(new CharCharacteristic(this, characteristic, score));
    }

    //Getters
    public UUID getCharacterID() { return this.characterID; }
    public String getName() { return this.name; }
    public String getHeight() { return this.height; }
    public String getProfession() { return this.profession; }
    public int getLifeMax() { return this.lifeMax; }
    public int getCurrentLife() { return this.currentLife; }
    public int getExhaustMax() {return this.exhaustMax; }
    public int getCurrentExhaust() {return this.currentExhaust; }
    public int getXp() { return this.xp; }
    public int getLuck() { return this.luck; }

    //Setters
}
