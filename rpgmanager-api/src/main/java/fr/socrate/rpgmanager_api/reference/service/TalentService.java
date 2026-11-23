package fr.socrate.rpgmanager_api.reference.service;

import fr.socrate.rpgmanager_api.reference.dto.TalentRequest;
import fr.socrate.rpgmanager_api.reference.dto.TalentResponse;
import fr.socrate.rpgmanager_api.reference.entity.Talent;
import fr.socrate.rpgmanager_api.reference.repository.TalentRepository;
import fr.socrate.rpgmanager_api.rpgcharacter.linktables.CharTalentRepository;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TalentService {
    
    private final TalentRepository talentRepository;
    private final CharTalentRepository charTalentRepository;

    public TalentService(TalentRepository talentRepository, CharTalentRepository charTalentRepository){
        this.talentRepository = talentRepository;
        this.charTalentRepository = charTalentRepository;
    }

    public List<TalentResponse> findAll() {
        return talentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TalentResponse findById(Long id) {
        return talentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Talent introuvable"));
    }

    private TalentResponse toResponse(Talent talent) {
        return new TalentResponse(talent.getTalentID(), talent.getName(), talent.getDescription());
    } 

    @Transactional 
    public TalentResponse create(TalentRequest request) {
        Talent talent = new Talent(request.name(), request.description());
        return toResponse(talentRepository.save(talent));
    }

    @Transactional 
    public TalentResponse update(Long id, TalentRequest request) {
        Talent talent = talentRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Talent introuvable"));
        talent.update(request.name(), request.description());
        return toResponse(talent);
    }

    @Transactional 
    public void delete(Long id) {
        Talent talent = talentRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Talent introuvable"));
        if (charTalentRepository.existsByTalentTalentID(id)) {
            throw new IllegalStateException("Ce talent est utilisé par au moins un personnage");
        }
        talentRepository.delete(talent);
    }
}
