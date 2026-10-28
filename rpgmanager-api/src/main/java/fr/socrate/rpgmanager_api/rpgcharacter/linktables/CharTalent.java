package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import fr.socrate.rpgmanager_api.reference.entities.Talent;
import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacter;
import jakarta.persistence.*;

@Entity 
@Table(name = "charTalent")
public class CharTalent {
    
    @EmbeddedId
    @AttributeOverride (name = "refID", column = @Column(name = "talentID"))
    private CharacterLinkId id = new CharacterLinkId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId ("characterID")
    @JoinColumn (name = "characterID")
    private RpgCharacter character;

    @ManyToOne (fetch = FetchType.LAZY)
    @MapsId ("refID")
    @JoinColumn (name = "talentID")
    private Talent talent;

    @Column(nullable = false)
    private int level;

    protected CharTalent() { }

    public CharTalent(RpgCharacter character, Talent talent, int level){
        this.character = character;
        this.talent = talent;
        this.level = level;
    }

    public int GetLevel() { return this.level; }
}
