package fr.socrate.rpgmanager_api.admin;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import fr.socrate.rpgmanager_api.reference.dto.SkillRequest;
import fr.socrate.rpgmanager_api.reference.dto.SkillResponse;
import fr.socrate.rpgmanager_api.reference.service.SkillService;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/admin/skills")
public class AdminSkillController {

    private SkillService skillService;

    public AdminSkillController(SkillService skillService){
        this.skillService = skillService;
    }

    @PostMapping 
    @ResponseStatus(HttpStatus.CREATED)
    public SkillResponse create(@Valid @RequestBody SkillRequest request){
        return skillService.create(request);
    }

    @PutMapping("/{id}")
    public SkillResponse update(@PathVariable Long id, @Valid @RequestBody SkillRequest request){
        return skillService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        skillService.delete(id);
    }
}
