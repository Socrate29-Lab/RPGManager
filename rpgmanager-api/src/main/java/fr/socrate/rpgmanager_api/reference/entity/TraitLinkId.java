package fr.socrate.rpgmanager_api.reference.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Embeddable;

@Embeddable
public class TraitLinkId implements Serializable {

    private Long traitID;
    private Long refID;

    protected TraitLinkId() { }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TraitLinkId other)) return false;
        return Objects.equals(traitID, other.traitID) && Objects.equals(refID, other.refID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(traitID, refID);
    }
}
