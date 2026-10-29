package fr.socrate.rpgmanager_api.reference.service;

import fr.socrate.rpgmanager_api.reference.dto.TalentResponse;
import fr.socrate.rpgmanager_api.reference.entity.Talent;
import fr.socrate.rpgmanager_api.reference.repository.TalentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class TalentService {
    
    private final TalentRepository talentRepository;

    public TalentService(TalentRepository talentRepository){
        this.talentRepository = talentRepository;
    }

    public List<TalentResponse> findAll() {
        return talentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TalentResponse findById(Long id) {
        return talentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Talent introuvable"));
    }

    private TalentResponse toResponse(Talent talent) {
        return new TalentResponse(talent.getTalentID(), talent.getName(), talent.getDescription());
    } 
}
