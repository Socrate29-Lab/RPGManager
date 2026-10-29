package fr.socrate.rpgmanager_api.reference.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.socrate.rpgmanager_api.reference.entity.Talent;

public interface TalentRepository extends JpaRepository<Talent, Long>{ }
