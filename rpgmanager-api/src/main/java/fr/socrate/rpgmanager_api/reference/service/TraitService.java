package fr.socrate.rpgmanager_api.reference.service;

import fr.socrate.rpgmanager_api.reference.dto.TraitRequest;
import fr.socrate.rpgmanager_api.reference.dto.TraitResponse;
import fr.socrate.rpgmanager_api.reference.entity.Trait;
import fr.socrate.rpgmanager_api.reference.repository.TraitRepository;
import fr.socrate.rpgmanager_api.rpgcharacter.linktables.CharTraitRepository;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.NoSuchElementException;

@Service 
public class TraitService {

    private final TraitRepository traitRepository;
    private final CharTraitRepository charTraitRepository;
    
    public TraitService(TraitRepository traitRepository, CharTraitRepository charTraitRepository){
        this.traitRepository = traitRepository;
        this.charTraitRepository = charTraitRepository;
    }

    public List<TraitResponse> findAll() {
        return traitRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TraitResponse findById(Long id) {
        return traitRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Trait introuvable"));
    }

    private TraitResponse toResponse(Trait trait){
        return new TraitResponse(trait.getTraitID(), trait.getTraitType(), trait.getName(), trait.getModulation(), trait.getDescription(), trait.getCost());
    }

    @Transactional
    public TraitResponse create(TraitRequest request) {
        Trait trait = new Trait(request.traitType(), request.name(), request.modulation(), request.description(), request.cost());
        return toResponse(traitRepository.save(trait));
    }

    @Transactional 
    public TraitResponse update(Long id, TraitRequest request) {
        Trait trait = traitRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Trait introuvable"));
        trait.update(request.traitType(), request.name(), request.modulation(), request.description(), request.cost());
        return toResponse(trait);
    }

    @Transactional 
    public void delete(Long id) {
        Trait trait = traitRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Trait introuvable"));
        if (charTraitRepository.existsByTraitTraitID(id)) {
            throw new IllegalStateException("Ce trait est utilisé par au moins un personnage");
        }
        traitRepository.delete(trait);
    }
}
