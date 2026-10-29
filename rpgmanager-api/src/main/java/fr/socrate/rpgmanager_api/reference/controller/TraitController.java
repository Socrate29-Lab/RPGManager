package fr.socrate.rpgmanager_api.reference.controller;

import fr.socrate.rpgmanager_api.reference.dto.TraitResponse;
import fr.socrate.rpgmanager_api.reference.service.TraitService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/traits")
public class TraitController {

    private final TraitService traitService;

    public TraitController(TraitService traitService) {
        this.traitService = traitService;
    }

    @GetMapping
    public List<TraitResponse> getAll() {
        return  traitService.findAll();
    }
    
    @GetMapping("/{id}")
    public TraitResponse getById(@PathVariable Long id){
        return traitService.findById(id);
    }
}
