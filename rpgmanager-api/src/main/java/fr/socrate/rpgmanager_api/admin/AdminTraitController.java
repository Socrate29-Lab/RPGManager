package fr.socrate.rpgmanager_api.admin;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;

import fr.socrate.rpgmanager_api.reference.dto.TraitRequest;
import fr.socrate.rpgmanager_api.reference.dto.TraitResponse;
import fr.socrate.rpgmanager_api.reference.service.TraitService;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/admin/traits")
public class AdminTraitController {

    private final TraitService traitService;

    public AdminTraitController(TraitService traitService) {
        this.traitService = traitService;
    }
    
    @PostMapping 
    @ResponseStatus(HttpStatus.CREATED)
    public TraitResponse create(@Valid @RequestBody TraitRequest request) {
        return traitService.create(request);
    }

    @PutMapping("/{id}")
    public TraitResponse update(@PathVariable Long id, @Valid @RequestBody TraitRequest request) {
        return traitService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete (@PathVariable Long id) {
        traitService.delete(id);
    }
}
