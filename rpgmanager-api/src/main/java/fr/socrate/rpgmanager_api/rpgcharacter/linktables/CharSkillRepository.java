package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CharSkillRepository extends JpaRepository<CharSkill, CharacterLinkId> {
    boolean existsBySkillSkillID(Long skillID);
}