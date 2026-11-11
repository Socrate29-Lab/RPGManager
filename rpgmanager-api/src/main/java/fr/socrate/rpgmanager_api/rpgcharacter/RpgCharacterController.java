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


    //Chemins GET
    @GetMapping("/players/{playerId}/characters")
    public List<RpgCharacterSummary> getByPlayer(@PathVariable UUID playerId) {
        return characterService.findByPlayer(playerId);
    }

    @GetMapping("/characters/{id}")
    public RpgCharacterDetail getDetail(@PathVariable UUID id) {
        return characterService.findDetail(id);
    }

    //Chemins POST
    @PostMapping("/players/{playerId}/characters")
    @ResponseStatus(HttpStatus.CREATED)
    public RpgCharacterDetail create(@PathVariable UUID playerId,
                                     @Valid @RequestBody RpgCharacterCreateRequest request) {
        return characterService.create(playerId, request);
    }

    @PostMapping("/character/{id}/skills")
    public RpgCharacterDetail investInSkill(@PathVariable UUID id, @Valid @RequestBody SkillInvestRequest request) {
    return characterService.investInSkill(id, request);
    }

    @PostMapping("/characters/{id}/traits")
    public RpgCharacterDetail addTrait(@PathVariable UUID id, @Valid @RequestBody TraitAddRequest request) {
    return characterService.addTrait(id, request);
    }

    @PostMapping ("/characters/{id}/inventory")
    public RpgCharacterDetail addItem(@PathVariable UUID id, @Valid @RequestBody ItemQuantityRequest request) {
        return characterService.addItem(id, request);
    }

    @PostMapping("/characters/{id}/inventory/{itemId}/equip")
    public RpgCharacterDetail equip(@PathVariable UUID id, @PathVariable Long itemId,
                                    @RequestBody(required = false) EquipRequest request) {
        Long replaceItemID = request != null ? request.replaceItemID() : null;
        return characterService.equip(id, itemId, replaceItemID);
    }

    @PostMapping("/characters/{id}/inventory/{itemId}/unequip")
    public RpgCharacterDetail unequip(@PathVariable UUID id, @PathVariable Long itemId) {
        return characterService.unequip(id, itemId);
    }

    //Chemins PUT
    @PutMapping("/character/{id}/talents")
    public RpgCharacterDetail setTalentLevel(@PathVariable UUID id, @Valid @RequestBody TalentLevelRequest request) {
        return characterService.setTalentLevel(id, request);
    }

    //Chemins DELETE
    @DeleteMapping("/characters/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        characterService.delete(id);
    }

    @DeleteMapping("/characters/{id}/traits/{traitID}")
    public RpgCharacterDetail removeTrait(@PathVariable UUID id, @PathVariable Long traitID) {
    return characterService.removeTrait(id, traitID);
    }

    @DeleteMapping("/characters/{id}/talents/{talentID}")
    public RpgCharacterDetail removeTalent(@PathVariable UUID id, @PathVariable Long talentID) {
        return characterService.removeTalent(id, talentID);
    }

    @DeleteMapping("/characters/{id}/inventory/{itemId}")
    public RpgCharacterDetail removeItem (@PathVariable UUID id, @PathVariable Long itemId, @RequestParam(defaultValue = "1") int quantity) {
        return characterService.removeItem(id, itemId, quantity);
    }
}



