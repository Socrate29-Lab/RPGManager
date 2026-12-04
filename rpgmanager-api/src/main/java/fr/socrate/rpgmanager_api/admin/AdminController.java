package fr.socrate.rpgmanager_api.admin;

import fr.socrate.rpgmanager_api.player.dto.PlayerResponse;
import fr.socrate.rpgmanager_api.auth.CurrentUser;
import fr.socrate.rpgmanager_api.player.PlayerService;
import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacterService;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.AmountRequest;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.CharacteristicScoreRequest;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.RpgCharacterDetail;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.RpgCharacterSummary;
import jakarta.validation.Valid;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController 
@RequestMapping("/api/admin")
public class AdminController {

    private final RpgCharacterService characterService;
    private final PlayerService playerService;

    public AdminController(RpgCharacterService characterService, PlayerService playerService){
        this.characterService = characterService;
        this.playerService = playerService;
    }
    
    @GetMapping("/characters")
    public List<RpgCharacterSummary> getAllCharacters() {
        return characterService.findAll();
    }

    @GetMapping ("/players")
    public List<PlayerResponse> getAllPlayers() {
        return playerService.findAll();
    }

    @PostMapping("/characters/{id}/xp")
    public RpgCharacterDetail gainXp(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
                                    @Valid @RequestBody AmountRequest request) {
        return characterService.gainXp(id, CurrentUser.from(jwt), request.amount());
    }

    @PutMapping("/characters/{id}/characteristics")
    public RpgCharacterDetail correctCharacteristic(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CharacteristicScoreRequest request) {
        return characterService.correctCharacteristic(id, CurrentUser.from(jwt), request);
    }

    @DeleteMapping("/players/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlayer(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        playerService.delete(id, CurrentUser.from(jwt));
    }
}
