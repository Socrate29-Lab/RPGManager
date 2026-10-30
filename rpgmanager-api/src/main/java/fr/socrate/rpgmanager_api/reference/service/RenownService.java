package fr.socrate.rpgmanager_api.reference.service;

import fr.socrate.rpgmanager_api.reference.dto.RenownResponse;
import fr.socrate.rpgmanager_api.reference.entity.Renown;
import fr.socrate.rpgmanager_api.reference.repository.RenownRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service 
public class RenownService {
    
    private final RenownRepository renownRepository;

    public RenownService (RenownRepository renownRepository){
        this.renownRepository = renownRepository;
    }

    public List<RenownResponse> findAll() {
        return renownRepository.findAll().stream().map(this::toResponse).toList();
    }

    public RenownResponse findById(Long id) {
        return renownRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Renommée introuvable"));
    }

    private RenownResponse toResponse(Renown renown){
        return new RenownResponse(renown.getRenownID(), renown.getName(), renown.getDescription());
    }
}
