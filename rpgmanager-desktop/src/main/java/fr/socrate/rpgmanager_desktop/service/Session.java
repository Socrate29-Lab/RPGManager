package fr.socrate.rpgmanager_desktop.service;

import java.time.Instant;

public final class Session {
    
    private static String token;
    private static Instant expiresAt;
    private static boolean expired = false;

    private Session() { }

    //Reception du JWT
    public static void open(String newToken, Instant newExpiresAt) {
        token = newToken;
        expiresAt = newExpiresAt;
    }

    //Efface le JWT à la fermeture
    public static void close() {
        token = null;
        expiresAt = null;
    }

    public static String token() { return token; }

    //Compare les dates d'expiration à la date actuelle
    public static boolean isActive() {
        return token != null && Instant.now().isBefore(expiresAt);
    }

    public static void expire() {
        close();
        expired = true;
    }

    /** Renvoie true une seule fois après une expiration, puis remet l'indicateur à zéro. */
    public static boolean consumeExpired() {
        boolean result = expired;
        expired = false;
        return result;
    }
}
