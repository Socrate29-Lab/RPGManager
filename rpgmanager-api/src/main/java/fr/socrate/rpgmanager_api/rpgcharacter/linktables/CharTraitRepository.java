package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CharTraitRepository extends JpaRepository<CharTrait, CharacterLinkId> {
    boolean existsByTraitTraitID(Long traitID);
}
