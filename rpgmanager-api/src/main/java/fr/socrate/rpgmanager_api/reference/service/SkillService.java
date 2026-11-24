package fr.socrate.rpgmanager_api.reference.service;

import fr.socrate.rpgmanager_api.reference.dto.CharacteristicRef;
import fr.socrate.rpgmanager_api.reference.dto.SkillRequest;
import fr.socrate.rpgmanager_api.reference.dto.SkillResponse;
import fr.socrate.rpgmanager_api.reference.entity.Characteristic;
import fr.socrate.rpgmanager_api.reference.entity.Skill;
import fr.socrate.rpgmanager_api.reference.repository.CharacteristicRepository;
import fr.socrate.rpgmanager_api.reference.repository.SkillRepository;
import fr.socrate.rpgmanager_api.rpgcharacter.linktables.CharSkillRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final CharSkillRepository charSkillRepository;
    private final CharacteristicRepository characteristicRepository;

    public SkillService(SkillRepository skillRepository, CharSkillRepository charSkillRepository, CharacteristicRepository characteristicRepository) {
        this.skillRepository = skillRepository;
        this.charSkillRepository = charSkillRepository;
        this.characteristicRepository = characteristicRepository;
    }

    @Transactional (readOnly = true)
    public List<SkillResponse> findAll() {
        return skillRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional 
    public SkillResponse create(SkillRequest request) {
        Skill skill = new Skill(request.name(), request.description(), loadCharacteristics(request));
        return toResponse(skillRepository.save(skill));
    }

    @Transactional 
    public SkillResponse update(Long id, SkillRequest request) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Compétence introuvable"));
        skill.update(request.name(), request.description(), loadCharacteristics(request));
        return toResponse(skill);
    }

    @Transactional
    public void delete(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Compétence introuvable"));
        if (charSkillRepository.existsBySkillSkillID(id)) {
            throw new IllegalStateException("Cette compétence est utilisée par au moins un personnage");
        }
        skillRepository.delete(skill);
    }

    private Set<Characteristic> loadCharacteristics(SkillRequest request) {
        List<Characteristic> found = characteristicRepository.findAllById(request.baseCharacteristicIDs());
        if (found.size() != request.baseCharacteristicIDs().size()) {
            throw new IllegalArgumentException("Caractéristique inconnue");
        }
        return new HashSet<>(found);
    }

    public SkillResponse findById(Long id) {
        return skillRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compétence introuvable"));
    }

    private SkillResponse toResponse(Skill skill) {
        List<CharacteristicRef> bases = skill.getBaseCharacteristics().stream()
                .map(c -> new CharacteristicRef(c.getCharacID(), c.getName()))
                .toList();
        return new SkillResponse(skill.getSkillID(), skill.getName(), skill.getDescription(), bases);
    }
}