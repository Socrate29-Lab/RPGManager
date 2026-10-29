package fr.socrate.rpgmanager_api.reference.service;

import fr.socrate.rpgmanager_api.reference.dto.TraitResponse;
import fr.socrate.rpgmanager_api.reference.entity.Trait;
import fr.socrate.rpgmanager_api.reference.repository.TraitRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service 
public class TraitService {

    private final TraitRepository traitRepository;
    
    public TraitService(TraitRepository traitRepository){
        this.traitRepository = traitRepository;
    }

    public List<TraitResponse> findAll() {
        return traitRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TraitResponse findById(Long id) {
        return traitRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trait introuvable"));
    }

    private TraitResponse toResponse(Trait trait){
        return new TraitResponse(trait.getTraitID(), trait.getTraitType(), trait.getName(), trait.getModulation(), trait.getDescription(), trait.getCost());
    }
}
