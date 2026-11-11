package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import fr.socrate.rpgmanager_api.reference.entity.Talent;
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

    public Talent getTalent() { return talent; }
    public int getLevel() { return this.level; }

    public void changeLevel(int level) {
        if (level <= 0) throw new IllegalArgumentException("Niveau invalide");
        this.level = level;
    }
}
