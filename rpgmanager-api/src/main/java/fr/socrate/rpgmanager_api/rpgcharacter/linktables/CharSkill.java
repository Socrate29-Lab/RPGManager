package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import fr.socrate.rpgmanager_api.reference.entities.Skill;
import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacter;
import jakarta.persistence.*;

@Entity
@Table(name = "charSkill")
public class CharSkill {
    
    @EmbeddedId
    @AttributeOverride (name = "refID", column = @Column(name = "skillID"))
    private CharacterLinkId id = new CharacterLinkId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId ("characterID")
    @JoinColumn (name = "characterID")
    private RpgCharacter character;

    @ManyToOne (fetch = FetchType.LAZY)
    @MapsId ("refID")
    @JoinColumn (name = "skillID")
    private Skill skill;

    @Column(nullable = false)
    private int score;

    protected CharSkill() { }

    public CharSkill(RpgCharacter character, Skill skill, int score){
        this.character = character;
        this.skill = skill;
        this.score = score;
    }

    public int GetScore() { return this.score; }

}
