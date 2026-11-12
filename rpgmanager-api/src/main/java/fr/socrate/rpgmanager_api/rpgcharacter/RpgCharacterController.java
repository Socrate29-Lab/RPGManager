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

    @PostMapping("/characters/{id}/damage")
    public RpgCharacterDetail takeDamage(@PathVariable UUID id, @Valid @RequestBody AmountRequest request) {
        return characterService.takeDamage(id, request.amount());
    }

    @PostMapping("/characters/{id}/heal")
    public RpgCharacterDetail heal(@PathVariable UUID id, @Valid @RequestBody AmountRequest request) {
        return characterService.heal(id, request.amount());
    }

    @PostMapping("/characters/{id}/exhaust")
    public RpgCharacterDetail exhaust(@PathVariable UUID id, @Valid @RequestBody AmountRequest request) {
        return characterService.exhaust(id, request.amount());
    }

    @PostMapping("/characters/{id}/rest")
    public RpgCharacterDetail rest(@PathVariable UUID id, @Valid @RequestBody AmountRequest request) {
        return characterService.rest(id, request.amount());
    }

    @PostMapping("/characters/{id}/xp")
    public RpgCharacterDetail gainXp(@PathVariable UUID id, @Valid @RequestBody AmountRequest request) {
        return characterService.gainXp(id, request.amount());
    }

    @PostMapping("/characters/{id}/inventory/{itemId}/use")
    public RpgCharacterDetail useConsumable(@PathVariable UUID id, @PathVariable Long itemId) {
        return characterService.useConsumable(id, itemId);
    }

    //Chemins PUT
    @PutMapping("/character/{id}/talents")
    public RpgCharacterDetail setTalentLevel(@PathVariable UUID id, @Valid @RequestBody TalentLevelRequest request) {
        return characterService.setTalentLevel(id, request);
    }

    @PutMapping("/characters/{id}/renown")
    public RpgCharacterDetail changeRenown(@PathVariable UUID id, @Valid @RequestBody RenownChangeRequest request) {
        return characterService.changeRenown(id, request.renownID());
    }

    @PutMapping("/characters/{id}/identity")
    public RpgCharacterDetail updateIdentity(@PathVariable UUID id, @Valid @RequestBody IdentityUpdateRequest request) {
        return characterService.updateIdentity(id, request);
    }

    @PutMapping("/characters/{id}/full-heal")
    public RpgCharacterDetail fullHeal(@PathVariable UUID id) {
        return characterService.fullHeal(id);
    }

    @PutMapping("/characters/{id}/full-rest")
    public RpgCharacterDetail fullRest(@PathVariable UUID id) {
        return characterService.fullRest(id);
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



