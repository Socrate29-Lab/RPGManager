package fr.socrate.rpgmanager_api.player;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import fr.socrate.rpgmanager_api.player.dto.PlayerCreateRequest;
import fr.socrate.rpgmanager_api.player.dto.PlayerResponse;
import jakarta.validation.Valid;
import java.util.UUID;

@RestController 
@RequestMapping ("/api/players")
public class PlayerController {
    
    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/me")
    public PlayerResponse getMe(@AuthenticationPrincipal Jwt jwt) {
        return playerService.findById(UUID.fromString(jwt.getSubject()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerResponse create(@Valid @RequestBody PlayerCreateRequest request) {
        return playerService.create(request);
    }
}
