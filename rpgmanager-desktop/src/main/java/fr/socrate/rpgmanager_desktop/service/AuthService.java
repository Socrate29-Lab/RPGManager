package fr.socrate.rpgmanager_desktop.service;

import fr.socrate.rpgmanager_desktop.model.LoginRequest;
import fr.socrate.rpgmanager_desktop.model.LoginResponse;
import fr.socrate.rpgmanager_desktop.model.PlayerSummary;

public final class AuthService {
    
    private AuthService() { }

    public static void login(String login, String password) {
        LoginResponse response = ApiClient.post("/auth/login", new LoginRequest(login, password), LoginResponse.class);
        Session.open(response.token(), response.expiresAt());

        PlayerSummary me = ApiClient.get("/api/players/me", PlayerSummary.class);
        if (!"ADMIN".equals(me.role())) {
            Session.close();
            throw new ApiException(403, "Accès réservé aux maîtres du jeu");
        }
    }
}
