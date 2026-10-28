package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import fr.socrate.rpgmanager_api.reference.entities.Trait;
import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacter;
import jakarta.persistence.*;

@Entity 
@Table(name = "charTrait")
public class CharTrait {

    @EmbeddedId
    @AttributeOverride (name = "refID", column = @Column(name = "traitID"))
    private CharacterLinkId id = new CharacterLinkId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId ("characterID")
    @JoinColumn (name = "characterID")
    private RpgCharacter character;

    @ManyToOne (fetch = FetchType.LAZY)
    @MapsId ("refID")
    @JoinColumn (name = "traitID")
    private Trait trait;

    protected CharTrait() { }

    public CharTrait(RpgCharacter character, Trait trait){
        this.character = character;
        this.trait = trait;
    }

    public RpgCharacter getCharacter() { return character; }
    public Trait getTrait() { return trait; }
}
