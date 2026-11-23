package fr.socrate.rpgmanager_api.admin;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import fr.socrate.rpgmanager_api.reference.dto.TalentRequest;
import fr.socrate.rpgmanager_api.reference.dto.TalentResponse;
import fr.socrate.rpgmanager_api.reference.service.TalentService;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/admin/talents")
public class AdminTalentController {
    
    private final TalentService talentService;

    public AdminTalentController(TalentService talentservice) {
        this.talentService = talentservice;
    }

    @PostMapping 
    @ResponseStatus(HttpStatus.CREATED)
    public TalentResponse create(@Valid @RequestBody TalentRequest request) {
        return talentService.create(request);
    }
    
    @PutMapping("/{id}")
    public TalentResponse update(@PathVariable Long id, @Valid @RequestBody  TalentRequest request) {
        return talentService.update(id, request);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        talentService.delete(id);
    }
}
