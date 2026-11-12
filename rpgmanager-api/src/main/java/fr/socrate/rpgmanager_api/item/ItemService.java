package fr.socrate.rpgmanager_api.item;

import fr.socrate.rpgmanager_api.item.dto.ItemResponse;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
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

    private ItemResponse toResponse(Item item) {
        return switch (Hibernate.unproxy(item)) {
            case Weapon w -> new ItemResponse.Weapon(
                    w.getItemID(), w.getName(), w.getDescription(), w.getCost(),
                    w.getSlot(), w.getDamage(), w.getDamageType(), w.getWeaponRange(),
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
                    a.getEffect(), a.getAmmoType().getName());
            case Item i -> new ItemResponse.Misc(
                    i.getItemID(), i.getName(), i.getDescription(), i.getCost());
            default -> throw new IllegalStateException("Type d'objet inattendu");
        };
    }
}