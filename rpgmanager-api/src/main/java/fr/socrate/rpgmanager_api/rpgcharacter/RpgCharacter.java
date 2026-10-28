package fr.socrate.rpgmanager_api.rpgcharacter;

import fr.socrate.rpgmanager_api.reference.Characteristic;
import fr.socrate.rpgmanager_api.rpgcharacter.linktables.CharCharacteristic;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import fr.socrate.rpgmanager_api.player.Player;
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
    private int lifeMax;

    @Column(nullable = false)
    private int currentLife;

    @Column(nullable = false)
    private int exhaustMax;

    @Column(nullable = false)
    private int currentExhaust;

    @Column(nullable = false)
    private int luck;

    @Column(nullable = false)
    private String profession;

    //Clé étrangère vers Player
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "playerID")
    private Player player;

    //Clé étrangère de CharCharacteristic
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CharCharacteristic> characteristics = new ArrayList<>();

    protected RpgCharacter(Player player, String name) {
        this.player = player;
        this.name = name;
    }

    public void addCharacteristics(Characteristic characteristic, int score) {
        characteristics.add(new CharCharacteristic(this, characteristic, score));
    }

    //Ajouter getters/setters utiles
}
