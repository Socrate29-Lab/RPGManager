package fr.socrate.rpgmanager_api.rpgcharacter.linktables;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class CharacterLinkId implements Serializable {

    private UUID characterID;
    private Long refID;

    protected CharacterLinkId() { }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CharacterLinkId other)) return false;
        return Objects.equals(characterID, other.characterID)
            && Objects.equals(refID, other.refID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(characterID, refID);
    }
}

//Méthode encapsulée pour les différents liens personnage/skill ou personnage/carac, etc