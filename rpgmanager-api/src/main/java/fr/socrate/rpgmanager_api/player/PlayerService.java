package fr.socrate.rpgmanager_api.player;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import fr.socrate.rpgmanager_api.auth.CurrentUser;
import fr.socrate.rpgmanager_api.player.dto.PlayerCreateRequest;
import fr.socrate.rpgmanager_api.player.dto.PlayerResponse;
import fr.socrate.rpgmanager_api.rpgcharacter.RpgCharacterRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class PlayerService {
    
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final RpgCharacterRepository characterRepository;

    public PlayerService(PlayerRepository playerRepository, PasswordEncoder passwordEncoder, RpgCharacterRepository characterRepository) {
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
        this.characterRepository = characterRepository;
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

    @Transactional 
    public void delete(UUID id, CurrentUser user) {
        if (id.equals(user.playerID())) {
            throw new IllegalStateException("Vous ne pouvez pas supprimer votre propre compte");
        }
        Player player = playerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Joueur introuvable"));
        if (player.getRole() == Role.ADMIN && playerRepository.countByRole(Role.ADMIN) <= 1) {
            throw new IllegalStateException("Impossible de supprimer le dernier maître du jeu");
        }

        characterRepository.deleteAll(characterRepository.findByPlayerPlayerID(id));
        playerRepository.delete(player);
    }
}
