package fr.socrate.rpgmanager_api.item;

import fr.socrate.rpgmanager_api.item.dto.ItemRequest;
import fr.socrate.rpgmanager_api.item.dto.ItemResponse;
import fr.socrate.rpgmanager_api.rpgcharacter.linktables.CharInventoryRepository;

import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final AmmoTypeRepository ammoTypeRepository;
    private final CharInventoryRepository charInventoryRepository;

    public ItemService(ItemRepository itemRepository, AmmoTypeRepository ammoTypeRepository, CharInventoryRepository charInventoryRepository) {
        this.itemRepository = itemRepository;
        this.ammoTypeRepository = ammoTypeRepository;
        this.charInventoryRepository = charInventoryRepository;
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> findAll(ItemType type) {
        return itemRepository.findAll().stream()
                .filter(item -> type == null || ItemType.of(item) == type)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse findById(Long id) {
        return itemRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Objet introuvable"));
    }

    @Transactional 
    public ItemResponse create(ItemRequest request) {
        Item item = switch (request) {
                case ItemRequest.Weapon w -> new Weapon(w.name(), w.description(), w.cost(), checkWeaponSlot(w.slot()),
                        w.damage(), w.damageType(), w.weaponRange(), findAmmoType(w.ammoTypeID()));
                case ItemRequest.Armor a -> new Armor(a.name(), a.description(), a.cost(), a.protection());
                case ItemRequest.Accessory a -> new Accessory(a.name(), a.description(), a.cost(), a.effect());
                case ItemRequest.Consumable c -> new Consumable(c.name(), c.description(), c.cost(), c.effect(), c.uses());
                case ItemRequest.Ammunition a -> new Ammunition(a.name(), a.description(), a.cost(), a.effect(),
                        findAmmoType(a.ammoTypeID()));
                case ItemRequest.Misc m -> new Item(m.name(), m.description(), m.cost());
        };
        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse update(Long id, ItemRequest request) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Objet introuvable"));
        Object real = Hibernate.unproxy(item);

        switch (request) {
            case ItemRequest.Weapon w when real instanceof Weapon weapon ->
                    weapon.update(checkWeaponSlot(w.slot()), w.damage(), w.damageType(), w.weaponRange(),
                    findAmmoType(w.ammoTypeID()));
            case ItemRequest.Armor a when real instanceof Armor armor -> armor.update(a.protection());
            case ItemRequest.Accessory a when real instanceof Accessory acc -> acc.update(a.effect());
            case ItemRequest.Consumable c when real instanceof Consumable cons -> cons.update(c.effect(), c.uses());
            case ItemRequest.Ammunition a when real instanceof Ammunition ammo ->
                    ammo.update(a.effect(), findAmmoType(a.ammoTypeID()));
            case ItemRequest.Misc m when ItemType.of(item) == ItemType.MISC -> { }
            default -> throw new IllegalArgumentException("Impossible de changer la catégorie d'un objet");
        }

        item.updateBase(request.name(), request.description(), request.cost());
        return toResponse(item);
    }

    @Transactional 
    public void delete(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Objet introuvable"));
        if (charInventoryRepository.existsByItemItemID(id)) {
                throw new IllegalStateException("Cet objet est présent dans l'inventaire d'au moins un personnage");
        }
        itemRepository.delete(item);
    }

    private EquipmentSlot checkWeaponSlot(EquipmentSlot slot) {
        if (slot != EquipmentSlot.ONE_HAND && slot != EquipmentSlot.TWO_HANDS) {
                throw new IllegalArgumentException("Une arme se tient à une ou deux mains");
        }
        return slot;
    }

    private AmmoType findAmmoType(Long ammoTypeID) {
        if (ammoTypeID == null) return null; //Pour les armes sans munitions
        return ammoTypeRepository.findById(ammoTypeID)
                .orElseThrow(() -> new NoSuchElementException("Type de munition introuvable"));
    }

    private ItemResponse toResponse(Item item) {
        return switch (Hibernate.unproxy(item)) {
            case Weapon w -> new ItemResponse.Weapon(
                    w.getItemID(), w.getName(), w.getDescription(), w.getCost(),
                    w.getSlot(), w.getDamage(), w.getDamageType(), w.getWeaponRange(),
                    w.getAmmoType().map(AmmoType::getAmmoTypeID).orElse(null),
                    w.getAmmoType().map(AmmoType::getName).orElse(null));
            case Armor a -> new ItemResponse.Armor(
                    a.getItemID(), a.getName(), a.getDescription(), a.getCost(),
                    a.getSlot(), a.getProtection());
            case Accessory a -> new ItemResponse.Accessory(
                    a.getItemID(), a.getName(), a.getDescription(), a.getCost(),
                    a.getSlot(), a.getEffect());
            case Consumable c -> new ItemResponse.Consumable(
                    c.getItemID(), c.getName(), c.getDescription(), c.getCost(),
                    c.getEffect(), c.getUses());
            case Ammunition a -> new ItemResponse.Ammunition(
                    a.getItemID(), a.getName(), a.getDescription(), a.getCost(),
                    a.getEffect(),a.getAmmoType().getAmmoTypeID(), a.getAmmoType().getName());
            case Item i -> new ItemResponse.Misc(
                    i.getItemID(), i.getName(), i.getDescription(), i.getCost());
            default -> throw new IllegalStateException("Type d'objet inattendu");
        };
    }
}