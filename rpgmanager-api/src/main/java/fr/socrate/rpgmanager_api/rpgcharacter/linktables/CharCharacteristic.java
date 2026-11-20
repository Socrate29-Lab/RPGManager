package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import fr.socrate.rpgmanager_api.reference.entity.Characteristic;
import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacter;
import jakarta.persistence.*;

@Entity
@Table(name = "charCharacteristic")
public class CharCharacteristic {
    
    @EmbeddedId
    @AttributeOverride (name = "refID", column =  @Column(name = "characID"))
    private CharacterLinkId id = new CharacterLinkId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId ("characterID")
    @JoinColumn(name = "characterID")
    private RpgCharacter character;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId ("refID")
    @JoinColumn (name = "characID")
    private Characteristic characteristic;

    @Column(nullable = false)
    private int score;

    protected CharCharacteristic() { }

    public CharCharacteristic(RpgCharacter character, Characteristic characteristic, int score) {
        this.character = character;
        this.characteristic = characteristic;
        this.score = score;
    }

    public Characteristic getCharacteristic() { return this.characteristic; }
    public int getScore() { return this.score; }
    public void changeScore(int score) {
        this.score = score;
    }
}
