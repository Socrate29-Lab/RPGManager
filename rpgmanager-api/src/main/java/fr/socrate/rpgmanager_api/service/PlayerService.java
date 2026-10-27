package fr.socrate.rpgmanager_api.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import fr.socrate.rpgmanager_api.dto.PlayerCreateRequest;
import fr.socrate.rpgmanager_api.dto.PlayerResponse;
import fr.socrate.rpgmanager_api.entity.Player;
import fr.socrate.rpgmanager_api.repository.PlayerRepository;
import java.util.List;
import java.util.UUID;

@Service
public class PlayerService {
    
    private final PlayerRepository playerRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    private PlayerResponse toResponse(Player player){
        return new PlayerResponse(player.getPlayerId(), player.getLogin());
    }

    public List<PlayerResponse> findAll() {
        return playerRepository.findAll().stream().map(this::toResponse).toList();
    }

    public PlayerResponse findById(UUID id){
        return playerRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Joueur introuvable"));
    }

    public PlayerResponse create(PlayerCreateRequest request) {
        if (playerRepository.existsByLogin(request.login())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Login déjà utilisé");
        }
        Player player = new Player(request.login(), passwordEncoder.encode(request.password()));
        return toResponse(playerRepository.save(player));
    }
}
