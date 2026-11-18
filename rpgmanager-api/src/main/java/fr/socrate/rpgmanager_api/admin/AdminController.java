package fr.socrate.rpgmanager_api.admin;

import fr.socrate.rpgmanager_api.player.dto.PlayerResponse;
import fr.socrate.rpgmanager_api.player.PlayerService;
import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacterService;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.RpgCharacterSummary;
import org.springframework.web.bind.annotation.*;
import java.util.List;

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
}
