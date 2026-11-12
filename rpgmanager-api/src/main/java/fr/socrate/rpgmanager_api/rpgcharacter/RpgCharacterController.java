package fr.socrate.rpgmanager_api.rpgcharacter;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.*;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.*;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;


@RestController
@RequestMapping("/api")
public class RpgCharacterController {

    private final RpgCharacterService characterService;

    private UUID currentPlayer(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    public RpgCharacterController(RpgCharacterService characterService) {
        this.characterService = characterService;
    }


    //Chemins GET
    @GetMapping("/me/characters")
    public List<RpgCharacterSummary> getMine(@AuthenticationPrincipal  Jwt jwt) {
        return characterService.findByPlayer(currentPlayer(jwt));
    }
    
    @GetMapping("/characters/{id}")
    public RpgCharacterDetail getDetail(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.findDetail(id, currentPlayer(jwt));
    }

    //Chemins POST
    @PostMapping("/me/characters")
    @ResponseStatus(HttpStatus.CREATED)
    public RpgCharacterDetail create(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RpgCharacterCreateRequest request) {
    return characterService.create(currentPlayer(jwt), request);
}

    @PostMapping("/characters/{id}/skills")
    public RpgCharacterDetail investInSkill(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SkillInvestRequest request) {
    return characterService.investInSkill(id, currentPlayer(jwt), request);
    }

    @PostMapping("/characters/{id}/traits")
    public RpgCharacterDetail addTrait(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TraitAddRequest request) {
    return characterService.addTrait(id, currentPlayer(jwt), request);
    }

    @PostMapping ("/characters/{id}/inventory")
    public RpgCharacterDetail addItem(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ItemQuantityRequest request) {
        return characterService.addItem(id, currentPlayer(jwt), request);
    }

    @PostMapping("/characters/{id}/inventory/{itemId}/equip")
    public RpgCharacterDetail equip(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long itemId,
                                    @RequestBody(required = false) EquipRequest request) {
        Long replaceItemID = request != null ? request.replaceItemID() : null;
        return characterService.equip(id, currentPlayer(jwt), itemId, replaceItemID);
    }

    @PostMapping("/characters/{id}/inventory/{itemId}/unequip")
    public RpgCharacterDetail unequip(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long itemId) {
        return characterService.unequip(id, currentPlayer(jwt), itemId);
    }

    @PostMapping("/characters/{id}/damage")
    public RpgCharacterDetail takeDamage(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AmountRequest request) {
        return characterService.takeDamage(id, currentPlayer(jwt), request.amount());
    }

    @PostMapping("/characters/{id}/heal")
    public RpgCharacterDetail heal(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AmountRequest request) {
        return characterService.heal(id, currentPlayer(jwt), request.amount());
    }

    @PostMapping("/characters/{id}/exhaust")
    public RpgCharacterDetail exhaust(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AmountRequest request) {
        return characterService.exhaust(id, currentPlayer(jwt), request.amount());
    }

    @PostMapping("/characters/{id}/rest")
    public RpgCharacterDetail rest(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AmountRequest request) {
        return characterService.rest(id, currentPlayer(jwt), request.amount());
    }

    @PostMapping("/characters/{id}/xp")
    public RpgCharacterDetail gainXp(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AmountRequest request) {
        return characterService.gainXp(id, currentPlayer(jwt), request.amount());
    }

    @PostMapping("/characters/{id}/inventory/{itemId}/use")
    public RpgCharacterDetail useConsumable(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt ,@PathVariable Long itemId) {
        return characterService.useConsumable(id, currentPlayer(jwt), itemId);
    }

    //Chemins PUT
    @PutMapping("/characters/{id}/talents")
    public RpgCharacterDetail setTalentLevel(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TalentLevelRequest request) {
        return characterService.setTalentLevel(id, currentPlayer(jwt), request);
    }

    @PutMapping("/characters/{id}/renown")
    public RpgCharacterDetail changeRenown(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RenownChangeRequest request) {
        return characterService.changeRenown(id, currentPlayer(jwt), request.renownID());
    }

    @PutMapping("/characters/{id}/identity")
    public RpgCharacterDetail updateIdentity(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody IdentityUpdateRequest request) {
        return characterService.updateIdentity(id, currentPlayer(jwt), request);
    }

    @PutMapping("/characters/{id}/full-heal")
    public RpgCharacterDetail fullHeal(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.fullHeal(id, currentPlayer(jwt));
    }

    @PutMapping("/characters/{id}/full-rest")
    public RpgCharacterDetail fullRest(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.fullRest(id, currentPlayer(jwt));
}

    //Chemins DELETE
    @DeleteMapping("/characters/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        characterService.delete(id, currentPlayer(jwt));
    }

    @DeleteMapping("/characters/{id}/traits/{traitID}")
    public RpgCharacterDetail removeTrait(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long traitID) {
    return characterService.removeTrait(id, currentPlayer(jwt), traitID);
    }

    @DeleteMapping("/characters/{id}/talents/{talentID}")
    public RpgCharacterDetail removeTalent(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long talentID) {
        return characterService.removeTalent(id, currentPlayer(jwt), talentID);
    }

    @DeleteMapping("/characters/{id}/inventory/{itemId}")
    public RpgCharacterDetail removeItem (@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long itemId, @RequestParam(defaultValue = "1") int quantity) {
        return characterService.removeItem(id, currentPlayer(jwt), itemId, quantity);
    }
}



