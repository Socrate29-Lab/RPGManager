package fr.socrate.rpgmanager_api.admin;

import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacterService;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.RpgCharacterSummary;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController 
@RequestMapping("/api/admin")
public class AdminController {

    private final RpgCharacterService characterService;

    public AdminController(RpgCharacterService characterService){
        this.characterService = characterService;
    }
    
    @GetMapping("/characters")
    public List<RpgCharacterSummary> getAllCharacters() {
        return characterService.findAll();
    }
}
