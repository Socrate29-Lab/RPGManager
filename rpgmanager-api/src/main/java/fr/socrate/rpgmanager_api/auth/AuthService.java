package fr.socrate.rpgmanager_api.auth;

import fr.socrate.rpgmanager_api.auth.dto.LoginRequest;
import fr.socrate.rpgmanager_api.auth.dto.LoginResponse;
import fr.socrate.rpgmanager_api.player.Player;
import fr.socrate.rpgmanager_api.player.PlayerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long expirationHours;

    public AuthService(PlayerRepository playerRepository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
        @Value("${app.jwt.expiration-hours}") long expirationHours) {
            this.playerRepository = playerRepository;
            this.passwordEncoder = passwordEncoder;
            this.jwtEncoder = jwtEncoder;
            this.expirationHours = expirationHours;
        }

    public LoginResponse login(LoginRequest request) {
        Player player = playerRepository.findByLogin(request.login())
                .filter(p -> passwordEncoder.matches(request.password(), p.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides"));

        Instant now = Instant.now();
        Instant expiresAt = now.plus(expirationHours, ChronoUnit.HOURS);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("rpgmanager-api")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(player.getPlayerId().toString())
                .claim("login", player.getLogin())
                .claim("role", player.getRole().name())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new LoginResponse(token, expiresAt);
    }
}
