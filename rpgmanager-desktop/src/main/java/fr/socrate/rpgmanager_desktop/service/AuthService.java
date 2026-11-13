package fr.socrate.rpgmanager_desktop.service;

import fr.socrate.rpgmanager_desktop.model.LoginRequest;
import fr.socrate.rpgmanager_desktop.model.LoginResponse;

public final class AuthService {
    
    private AuthService() { }

    public static void login(String login, String password) {
        LoginResponse response = ApiClient.post("/auth/login", new LoginRequest(login, password), LoginResponse.class);
        Session.open(response.token(), response.expiresAt());
    }
}
