package fr.socrate.rpgmanager_api.reference.controller;

import fr.socrate.rpgmanager_api.reference.dto.SkillResponse;
import fr.socrate.rpgmanager_api.reference.service.SkillService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public List<SkillResponse> getAll() {
        return skillService.findAll();
    }

    @GetMapping("/{id}")
    public SkillResponse getById(@PathVariable Long id) {
        return skillService.findById(id);
    }
}