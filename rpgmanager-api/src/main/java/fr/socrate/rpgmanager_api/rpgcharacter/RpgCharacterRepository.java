package fr.socrate.rpgmanager_api.rpgcharacter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RpgCharacterRepository extends JpaRepository <RpgCharacter, UUID> {
    List<RpgCharacter> findByPlayerPlayerID(UUID playerID);

    Optional<RpgCharacter> findByCharacterIDAndPlayerPlayerID(UUID characterID, UUID playerID);
 }
