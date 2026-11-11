package fr.socrate.rpgmanager_api.rpgcharacter;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.*;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api")
public class RpgCharacterController {

    private final RpgCharacterService characterService;

    public RpgCharacterController(RpgCharacterService characterService) {
        this.characterService = characterService;
    }

    @GetMapping("/players/{playerId}/characters")
    public List<RpgCharacterSummary> getByPlayer(@PathVariable UUID playerId) {
        return characterService.findByPlayer(playerId);
    }

    @GetMapping("/characters/{id}")
    public RpgCharacterDetail getDetail(@PathVariable UUID id) {
        return characterService.findDetail(id);
    }

    @PostMapping("/players/{playerId}/characters")
    @ResponseStatus(HttpStatus.CREATED)
    public RpgCharacterDetail create(@PathVariable UUID playerId,
                                     @Valid @RequestBody RpgCharacterCreateRequest request) {
        return characterService.create(playerId, request);
    }

    @DeleteMapping("/characters/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        characterService.delete(id);
    }

    @PostMapping("/character/{id]/skills")
    public RpgCharacterDetail investInSkill(@PathVariable UUID id, @Valid @RequestBody SkillInvestRequest request) {
    return characterService.investInSkill(id, request);
    }
}


