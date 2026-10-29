package fr.socrate.rpgmanager_api.reference.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.socrate.rpgmanager_api.reference.entity.Characteristic;

public interface CharacteristicRepository extends JpaRepository<Characteristic, Long> { }
