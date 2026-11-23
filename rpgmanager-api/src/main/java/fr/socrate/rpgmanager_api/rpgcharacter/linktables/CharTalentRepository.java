package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CharTalentRepository extends JpaRepository<CharTalent, CharacterLinkId> {
    boolean existsByTalentTalentID(Long talentID);
}
