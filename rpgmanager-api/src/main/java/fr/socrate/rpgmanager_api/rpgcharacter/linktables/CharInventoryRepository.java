package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CharInventoryRepository extends JpaRepository<CharInventory, CharacterLinkId> {
    boolean existsByItemItemID(Long itemID);
}
