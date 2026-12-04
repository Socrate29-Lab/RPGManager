package fr.socrate.rpgmanager_api.player;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlayerRepository extends JpaRepository<Player, UUID> {
    Optional<Player> findByLogin(String login);
    boolean existsByLogin(String login);
    long countByRole(Role role);
}