package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import fr.socrate.rpgmanager_api.reference.entity.Skill;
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

    public Skill getSkill() { return this.skill; }
    public int getScore() { return this.score; }

    public void addPoints(int points) {
        if (points <= 0) throw new IllegalArgumentException("Nombre de points invalide");
        this.score += points;
    }
}
