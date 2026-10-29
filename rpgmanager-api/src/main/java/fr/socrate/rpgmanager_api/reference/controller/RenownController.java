package fr.socrate.rpgmanager_api.reference.controller;

import fr.socrate.rpgmanager_api.reference.dto.RenownResponse;
import fr.socrate.rpgmanager_api.reference.service.RenownService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/renowns")
public class RenownController {
    
    private final RenownService renownService;

    public RenownController(RenownService renownService){
        this.renownService = renownService;
    }

    @GetMapping
    public List<RenownResponse> getAll(){
        return renownService.findAll();
    }

    @GetMapping("/{id}")
    public RenownResponse getById(@PathVariable Long id) {
        return renownService.findById(id);
    }
}
