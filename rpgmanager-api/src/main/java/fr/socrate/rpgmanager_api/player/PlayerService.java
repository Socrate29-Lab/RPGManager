package fr.socrate.rpgmanager_api.player;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import fr.socrate.rpgmanager_api.player.dto.PlayerCreateRequest;
import fr.socrate.rpgmanager_api.player.dto.PlayerResponse;


import java.util.List;
import java.util.UUID;

@Service
public class PlayerService {
    
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;

    public PlayerService(PlayerRepository playerRepository, PasswordEncoder passwordEncoder) {
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    private PlayerResponse toResponse(Player player){
        return new PlayerResponse(player.getPlayerId(), player.getLogin(), player.getRole());
    }

    @Transactional(readOnly = true)
    public PlayerResponse findById(UUID id){
        return playerRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Joueur introuvable"));
    }

    @Transactional
    public PlayerResponse create(PlayerCreateRequest request) {
        if (playerRepository.existsByLogin(request.login())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Login déjà utilisé");
        }
        Player player = new Player(request.login(), passwordEncoder.encode(request.password()));
        return toResponse(playerRepository.save(player));
    }

    @Transactional(readOnly = true)
    public List<PlayerResponse> findAll() {
        return playerRepository.findAll().stream().map(this::toResponse).toList();
    }
}
