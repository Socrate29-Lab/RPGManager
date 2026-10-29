package fr.socrate.rpgmanager_api.reference.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.socrate.rpgmanager_api.reference.entity.Trait;

public interface TraitRepository extends JpaRepository <Trait, Long> { }