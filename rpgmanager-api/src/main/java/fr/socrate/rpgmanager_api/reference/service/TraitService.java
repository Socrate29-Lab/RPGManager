package fr.socrate.rpgmanager_api.reference.service;

import fr.socrate.rpgmanager_api.reference.dto.TraitRequest;
import fr.socrate.rpgmanager_api.reference.dto.TraitResponse;
import fr.socrate.rpgmanager_api.reference.entity.Trait;
import fr.socrate.rpgmanager_api.reference.repository.CharacteristicRepository;
import fr.socrate.rpgmanager_api.reference.repository.SkillRepository;
import fr.socrate.rpgmanager_api.reference.repository.TraitRepository;
import fr.socrate.rpgmanager_api.rpgcharacter.linktables.CharTraitRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service 
public class TraitService {

    private final TraitRepository traitRepository;
    private final CharTraitRepository charTraitRepository;
    private final CharacteristicRepository characteristicRepository;
    private final SkillRepository skillRepository;
    
    public TraitService(TraitRepository traitRepository, CharTraitRepository charTraitRepository,
            CharacteristicRepository characteristicRepository, SkillRepository skillRepository){
        this.traitRepository = traitRepository;
        this.charTraitRepository = charTraitRepository;
        this.characteristicRepository = characteristicRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    public List<TraitResponse> findAll() {
        return traitRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TraitResponse findById(Long id) {
        return traitRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Trait introuvable"));
    }

    private TraitResponse toResponse(Trait trait) {
    List<TraitResponse.ModifierView> characteristicModifiers = trait.getCharacteristicModifiers().stream()
            .map(m -> new TraitResponse.ModifierView(
                    m.getCharacteristic().getCharacID(),
                    m.getCharacteristic().getName(),
                    m.getModifier()))
            .toList();

    List<TraitResponse.ModifierView> skillModifiers = trait.getSkillModifiers().stream()
            .map(m -> new TraitResponse.ModifierView(
                    m.getSkill().getSkillID(),
                    m.getSkill().getName(),
                    m.getModifier()))
            .toList();

    return new TraitResponse(trait.getTraitID(), trait.getTraitType(), trait.getName(), trait.getModulation(),
            trait.getDescription(), trait.getCost(), characteristicModifiers, skillModifiers);
}

    @Transactional
    public TraitResponse create(TraitRequest request) {
        Trait trait = new Trait(request.traitType(), request.name(), request.modulation(), request.description(), request.cost());
        trait.replaceCharacteristicModifiers(toMap(request.characteristicModifiers(), characteristicRepository));
        trait.replaceSkillModifiers(toMap(request.skillModifiers(), skillRepository));
        return toResponse(traitRepository.save(trait));
    }

    @Transactional 
    public TraitResponse update(Long id, TraitRequest request) {
        Trait trait = traitRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Trait introuvable"));
        trait.update(request.traitType(), request.name(), request.modulation(), request.description(), request.cost());
        trait.replaceCharacteristicModifiers(toMap(request.characteristicModifiers(), characteristicRepository));
        trait.replaceSkillModifiers(toMap(request.skillModifiers(), skillRepository));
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

    private <E> Map<E, Integer> toMap(List<TraitRequest.ModifierInput> inputs, JpaRepository<E, Long> repository) {
        Map<E, Integer> result = new HashMap<>();
        for (TraitRequest.ModifierInput input : inputs) {
            if (input.value() == 0) continue;                  // un modificateur nul n'a pas d'effet
            E entity = repository.findById(input.refID())
                    .orElseThrow(() -> new IllegalArgumentException("Référence inconnue : " + input.refID()));
            result.merge(entity, input.value(), Integer::sum); // deux lignes sur la même cible s'additionnent
        }
        return result;
    }
}
