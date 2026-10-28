package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import fr.socrate.rpgmanager_api.item.Item;
import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacter;
import jakarta.persistence.*;

@Entity 
@Table(name = "CharInventory")
public class CharInventory {
    
    @EmbeddedId
    @AttributeOverride (name = "refID", column = @Column(name = "itemID"))
    private CharacterLinkId id = new CharacterLinkId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId ("characterID")
    @JoinColumn (name = "characterID")
    private RpgCharacter character;

    @ManyToOne (fetch = FetchType.LAZY)
    @MapsId ("itemID")
    @JoinColumn (name = "itemID")
    private Item item;
}
