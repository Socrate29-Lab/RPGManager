package fr.socrate.rpgmanager_api.reference.service;

import fr.socrate.rpgmanager_api.reference.dto.CharacteristicResponse;
import fr.socrate.rpgmanager_api.reference.entity.Characteristic;
import fr.socrate.rpgmanager_api.reference.repository.CharacteristicRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service 
public class CharacteristicService {
    
    private final CharacteristicRepository characteristicRepository;

    public CharacteristicService (CharacteristicRepository characteristicRepository){
        this.characteristicRepository = characteristicRepository;
    }

    public List<CharacteristicResponse> findAll(){
        return characteristicRepository.findAll().stream().map(this::toResponse).toList();
    }

    public CharacteristicResponse findById(Long id) {
        return characteristicRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Caractéristique introuvable"));
    }

    private CharacteristicResponse toResponse(Characteristic characteristic) {
        return new CharacteristicResponse(characteristic.getCharacID(), characteristic.getName(), characteristic.getDescription());
    }
}
