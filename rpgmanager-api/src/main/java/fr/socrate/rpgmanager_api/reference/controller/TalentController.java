package fr.socrate.rpgmanager_api.reference.controller;

import fr.socrate.rpgmanager_api.reference.dto.TalentResponse;
import fr.socrate.rpgmanager_api.reference.service.TalentService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/talents")
public class TalentController {
    
    private final TalentService talentService;

    public TalentController(TalentService talentService){
        this.talentService = talentService;
    }

    @GetMapping 
    public List<TalentResponse> getAll() {
        return talentService.findAll();
    }

    @GetMapping("/{id}")
    public TalentResponse getById(@PathVariable Long id) {
        return talentService.findById(id);
    }
}
