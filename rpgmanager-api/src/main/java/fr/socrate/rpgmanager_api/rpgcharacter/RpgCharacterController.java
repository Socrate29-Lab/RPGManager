package fr.socrate.rpgmanager_api.rpgcharacter;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.*;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.*;
import fr.socrate.rpgmanager_api.auth.CurrentUser;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;


@RestController
@RequestMapping("/api")
public class RpgCharacterController {

    private final RpgCharacterService characterService;

    private CurrentUser currentUser(Jwt jwt) {
        return CurrentUser.from(jwt);
    }

    public RpgCharacterController(RpgCharacterService characterService) {
        this.characterService = characterService;
    }


    //Chemins GET
    @GetMapping("/me/characters")
    public List<RpgCharacterSummary> getMine(@AuthenticationPrincipal  Jwt jwt) {
        return characterService.findByPlayer(currentUser(jwt).playerID());
    }
    
    @GetMapping("/characters/{id}")
    public RpgCharacterDetail getDetail(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.findDetail(id, currentUser(jwt));
    }

    @GetMapping("/characters/{id}/upgrades")
    public List<UpgradeOption> getUpgrades(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.findUpgrades(id, currentUser(jwt));
    }

    //Chemins POST
    @PostMapping("/me/characters")
    @ResponseStatus(HttpStatus.CREATED)
    public RpgCharacterDetail create(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RpgCharacterCreateRequest request) {
    return characterService.create(currentUser(jwt).playerID(), request);
    }

    @PostMapping("/characters/{id}/finalize")
    public RpgCharacterDetail finalizeCreation(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.finalizeCreation(id, currentUser(jwt));
    }

    @PostMapping("/characters/{id}/skills/{skillId}/upgrade")
    public RpgCharacterDetail upgradeSkill(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long skillId) {
        return characterService.upgradeSkill(id, currentUser(jwt), skillId);
    }

    @PostMapping ("/characters/{id}/talents/{talentId}/upgrade")
    public RpgCharacterDetail upgradeTalent(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long talentId) {
        return characterService.upgradeTalent(id, currentUser(jwt), talentId);
    }

    @PostMapping("/characters/{id}/talents/{talentId}/use")
    public RpgCharacterDetail useTalent(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
                                        @PathVariable Long talentId,
                                        @Valid @RequestBody TalentUseRequest request) {
        return characterService.useTalent(id, currentUser(jwt), talentId, request.level());
    }

    @PostMapping ("/characters/{id}/characteristics/{characId}/upgrade")
    public RpgCharacterDetail upgradeCharacteristic(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long characId) {
        return characterService.upgradeCharacteristic(id, currentUser(jwt), characId);
    }

    @PostMapping("/characters/{id}/traits")
    public RpgCharacterDetail addTrait(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TraitAddRequest request) {
    return characterService.addTrait(id, currentUser(jwt), request);
    }

    @PostMapping ("/characters/{id}/inventory")
    public RpgCharacterDetail addItem(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ItemQuantityRequest request) {
        return characterService.addItem(id, currentUser(jwt), request);
    }

    @PostMapping("/characters/{id}/inventory/{itemId}/equip")
    public RpgCharacterDetail equip(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long itemId,
                                    @RequestBody(required = false) EquipRequest request) {
        Long replaceItemID = request != null ? request.replaceItemID() : null;
        return characterService.equip(id, currentUser(jwt), itemId, replaceItemID);
    }

    @PostMapping("/characters/{id}/inventory/{itemId}/unequip")
    public RpgCharacterDetail unequip(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long itemId) {
        return characterService.unequip(id, currentUser(jwt), itemId);
    }

    @PostMapping("/characters/{id}/damage")
    public RpgCharacterDetail takeDamage(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AmountRequest request) {
        return characterService.takeDamage(id, currentUser(jwt), request.amount());
    }

    @PostMapping("/characters/{id}/heal")
    public RpgCharacterDetail heal(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AmountRequest request) {
        return characterService.heal(id, currentUser(jwt), request.amount());
    }

    @PostMapping("/characters/{id}/exhaust")
    public RpgCharacterDetail exhaust(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AmountRequest request) {
        return characterService.exhaust(id, currentUser(jwt), request.amount());
    }

    @PostMapping("/characters/{id}/rest")
    public RpgCharacterDetail rest(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AmountRequest request) {
        return characterService.rest(id, currentUser(jwt), request.amount());
    }

    @PostMapping("/characters/{id}/luck/use")
    public RpgCharacterDetail useLuck(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.useLuck(id, currentUser(jwt));
    }

    @PostMapping("/characters/{id}/inventory/{itemId}/use")
    public RpgCharacterDetail useConsumable(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt ,@PathVariable Long itemId) {
        return characterService.useConsumable(id, currentUser(jwt), itemId);
    }

    //Chemins PUT
    @PutMapping("/characters/{id}/skills")
    public RpgCharacterDetail setSkillRank(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SkillRankRequest request) {
    return characterService.setSkillRank(id, currentUser(jwt), request);
    }

    @PutMapping("/characters/{id}/talents")
    public RpgCharacterDetail setTalentLevel(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TalentLevelRequest request) {
        return characterService.setTalentLevel(id, currentUser(jwt), request);
    }

    @PutMapping("/characters/{id}/renown")
    public RpgCharacterDetail changeRenown(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RenownChangeRequest request) {
        return characterService.changeRenown(id, currentUser(jwt), request.renownID());
    }

    @PutMapping("/characters/{id}/identity")
    public RpgCharacterDetail updateIdentity(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody IdentityUpdateRequest request) {
        return characterService.updateIdentity(id, currentUser(jwt), request);
    }

    @PutMapping("/characters/{id}/full-heal")
    public RpgCharacterDetail fullHeal(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.fullHeal(id, currentUser(jwt));
    }

    @PutMapping("/characters/{id}/full-rest")
    public RpgCharacterDetail fullRest(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.fullRest(id, currentUser(jwt));
    }

    @PutMapping("/characters/{id}/luck/restore")
    public RpgCharacterDetail restoreLucl(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return characterService.restoreLuck(id, currentUser(jwt));
    }

    //Chemins DELETE
    @DeleteMapping("/characters/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        characterService.delete(id, currentUser(jwt));
    }

    @DeleteMapping("/characters/{id}/traits/{traitID}")
    public RpgCharacterDetail removeTrait(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long traitID) {
    return characterService.removeTrait(id, currentUser(jwt), traitID);
    }

    @DeleteMapping("/characters/{id}/talents/{talentID}")
    public RpgCharacterDetail removeTalent(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long talentID) {
        return characterService.removeTalent(id, currentUser(jwt), talentID);
    }

    @DeleteMapping("/characters/{id}/inventory/{itemId}")
    public RpgCharacterDetail removeItem (@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt, @PathVariable Long itemId, @RequestParam(defaultValue = "1") int quantity) {
        return characterService.removeItem(id, currentUser(jwt), itemId, quantity);
    }
}



