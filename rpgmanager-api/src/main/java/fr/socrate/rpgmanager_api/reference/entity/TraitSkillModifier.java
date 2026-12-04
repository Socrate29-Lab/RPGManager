package fr.socrate.rpgmanager_api.reference.entity;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name ="traitCharacteristicModifier")
public class TraitSkillModifier {
    
    @EmbeddedId 
    @AttributeOverride(name = "refID", column = @Column(name = "characID"))
    private TraitLinkId id = new TraitLinkId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("traitID")
    @JoinColumn(name = "traitID")
    private Trait trait;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("refID")
    @JoinColumn(name = "characID")
    private Skill skill;

    @Column(nullable = false)
    private int modifier;

    protected TraitSkillModifier() { }

    public TraitSkillModifier(Trait trait, Skill skill, int modifier) {
        this.trait = trait;
        this.skill = skill;
        this.modifier = modifier;
    }
    
    public Skill getSkill() { return skill; }
    public int getModifier() { return modifier; }
    public void changeModifier(int modifier) { this.modifier = modifier; }
}
