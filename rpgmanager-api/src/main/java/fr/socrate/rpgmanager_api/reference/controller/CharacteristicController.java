package fr.socrate.rpgmanager_api.reference.controller;

import fr.socrate.rpgmanager_api.reference.dto.CharacteristicResponse;
import fr.socrate.rpgmanager_api.reference.service.CharacteristicService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController 
@RequestMapping("/api/characteristics")
public class CharacteristicController {
    
    private final CharacteristicService characteristicService;

    public CharacteristicController(CharacteristicService characteristicService) {
        this.characteristicService = characteristicService;
    }

    @GetMapping 
    public List<CharacteristicResponse> getAll() {
        return characteristicService.findAll();
    }
    
    @GetMapping("/{id}")
    public CharacteristicResponse getById(@PathVariable Long id){
        return characteristicService.findById(id);
    }

}
