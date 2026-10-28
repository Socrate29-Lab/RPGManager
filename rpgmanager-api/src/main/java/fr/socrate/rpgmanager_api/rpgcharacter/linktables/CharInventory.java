package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import fr.socrate.rpgmanager_api.item.Item;
import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacter;
import jakarta.persistence.*;

@Entity 
@Table(name = "charInventory")
public class CharInventory {
    
    @EmbeddedId
    @AttributeOverride (name = "refID", column = @Column(name = "itemID"))
    private CharacterLinkId id = new CharacterLinkId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId ("characterID")
    @JoinColumn (name = "characterID")
    private RpgCharacter character;

    @ManyToOne (fetch = FetchType.LAZY)
    @MapsId ("refID")
    @JoinColumn (name = "itemID")
    private Item item;

    @Column (nullable = false)
    private int quantity;

    @Column (nullable = false)
    private int equippedQuantity;

    protected CharInventory() { }

    public CharInventory(RpgCharacter character, Item item, int quantity, int equippedQuantity){
        this.character = character;
        this. item = item;
        this.quantity = quantity;
        this.equippedQuantity = equippedQuantity;
    }

    public int GetQuantity() { return this.quantity; }
    public int GetEquippedQuantity() { return this.equippedQuantity; }
}
