package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import fr.socrate.rpgmanager_api.reference.entity.Trait;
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

    @Column(nullable = false)
    private boolean acquiredAtCreation = true;

    protected CharTrait() { }

    public CharTrait(RpgCharacter character, Trait trait, boolean acquiredAtCreation){
        this.character = character;
        this.trait = trait;
        this.acquiredAtCreation = acquiredAtCreation;
    }

    public RpgCharacter getCharacter() { return character; }
    public Trait getTrait() { return trait; }
    public boolean isAcquiredAtCreation() { return acquiredAtCreation; }
}
