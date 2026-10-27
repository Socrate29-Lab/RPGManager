package fr.socrate.rpgmanager_api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import fr.socrate.rpgmanager_api.dto.PlayerCreateRequest;
import fr.socrate.rpgmanager_api.dto.PlayerResponse;
import fr.socrate.rpgmanager_api.service.PlayerService;
import jakarta.validation.Valid;
import java.util.UUID;
import java.util.List;

@RestController 
@RequestMapping ("/api/players")
public class PlayerController {
    
    private final PlayerService playerService;

    public PlayerController(PlayerService playerservice) {
        this.playerService = playerservice;
    }

    @GetMapping 
    public List<PlayerResponse> getAll() {
        return playerService.findAll();
    }

    @GetMapping ("/{id}")
    public PlayerResponse getById(@PathVariable UUID id) {
        return playerService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerResponse create(@Valid @RequestBody PlayerCreateRequest request) {
        return playerService.create(request);
    }
}
