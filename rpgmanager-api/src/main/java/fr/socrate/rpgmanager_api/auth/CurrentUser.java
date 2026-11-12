package fr.socrate.rpgmanager_api.auth;

import org.springframework.security.oauth2.jwt.Jwt;
import java.util.UUID;

public record CurrentUser (UUID playerID, boolean admin) {
    public static CurrentUser from(Jwt jwt) {
        return new CurrentUser(
            UUID.fromString(jwt.getSubject()),
            "ADMIN".equals(jwt.getClaimAsString("role")));
    }
}
