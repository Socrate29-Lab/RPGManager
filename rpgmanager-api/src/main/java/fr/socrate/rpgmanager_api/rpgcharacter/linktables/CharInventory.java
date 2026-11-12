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

    @Column (nullable = false)
    private int remainingUses = 0;

    protected CharInventory() { }

    public CharInventory(RpgCharacter character, Item item, int quantity){
        this.character = character;
        this. item = item;
        this.quantity = quantity;
    }

    public Item getItem() { return item; }
    public int getQuantity() { return this.quantity; }
    public int getEquippedQuantity() { return this.equippedQuantity; }
    public boolean canEquipMore() { return equippedQuantity < quantity; }
    public int getRemainingUses() { return remainingUses; }

    //Méthodes
    public void addQuantity(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Quantité invalide");
        this.quantity += amount;
    }

    public void removeQuantity(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Quantité invalide");
        this.quantity = Math.max(0, quantity - amount);
        this.equippedQuantity = Math.min(equippedQuantity, quantity); //pour ne pas garder équipé un objet supprimé
    }
    
    public void equipOne() {
        if (!canEquipMore()) throw new IllegalStateException("Tous les exemplaires sont déjà équipés");
        equippedQuantity ++;
    }

    public void unequipOne() {
        if (equippedQuantity > 0) equippedQuantity --;
    }

    public void unequipAll() {
        equippedQuantity = 0;
    }

    public void useOne(int usesPerUnit) {
        if (quantity == 0) throw new IllegalStateException("Plus aucun exemplaire disponible");
        if (remainingUses == 0) {
            remainingUses = usesPerUnit;
        }
        remainingUses --;

        if (remainingUses == 0) {
            quantity --;
        }
    }
}
