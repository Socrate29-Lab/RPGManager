package fr.socrate.rpgmanager_desktop.service;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import fr.socrate.rpgmanager_desktop.SceneManager;
import javafx.application.Platform;

public class ApiClient {
    
    private static final String BASE_URL = "http://localhost:8080";

    private static final HttpClient http = HttpClient.newHttpClient();
    private static final JsonMapper json = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES) //Permet de ne pas planter si on ajoute un champ inconnu du client lourd dans l'API
            .build();

    private ApiClient() { }

    //Quand la requête renvoie une objet seul
    public static <T> T get(String path, Class<T> responseType) {
        return send(builder(path).GET().build(), responseType);
    }
    //Quand la requête renvoie une liste d'objets 
    public static <T> T get(String path, TypeReference<T> responseType) {
        String body = execute(builder(path).GET().build());
        return json.readValue(body, responseType);
    }
    
    //Requête générique pour POST -- avec corps
    public static <T> T post(String path, Object requestBody, Class <T> responseType) {
        HttpRequest request = builder(path)
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(requestBody)))
                .build();
        return send(request, responseType);
    }

    //Requête générique pour POST -- sans corps (notamment pour la chance)
    public static <T> T post(String path, Class<T> responseType) {
        return send(builder(path).POST(HttpRequest.BodyPublishers.noBody()).build(), responseType);
    }

    //Requête générique pour PUT --> Corps facultatif pour certaines fonctions comme FullHeal par exemple
    public static <T> T put(String path, Object requestBody, Class<T> responseType) {
        HttpRequest.BodyPublisher body = requestBody == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(requestBody));
        return send(builder(path).PUT(body).build(), responseType);
    }

    //Requête générique pour DELETE
    public static <T> T delete(String path, Class<T> responseType) {
        return send(builder(path).DELETE().build(), responseType);
    }

    //Le builder de la requête : Récupère URL de base + chemin, vérifie que le token de session est valide
    private static HttpRequest.Builder builder(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .header("Content-Type", "application/json");
        if (Session.token() != null) {
            builder.header("Authorization", "Bearer " + Session.token());
        }
        return builder;
    }

    //Utilise execute, convertit la réponse en objet Java
    private static <T> T send(HttpRequest request, Class<T> responseType) {
        String body = execute(request);
        return body.isEmpty() ? null : json.readValue(body, responseType);
    }

    //Sert à envoyer la requête, lit le Json reçu si réponse
    private static String execute(HttpRequest request) {
        //Session ouverte mais expirée : inutile d'envoyer la requête 
        if (Session.token() != null && !Session.isActive()) {
            handleExpiredSession();
        }
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 401 && Session.token() != null) {
                handleExpiredSession(); // Quand le serveur a refusé le token
            }
            if (response.statusCode() >= 400) {
                throw new ApiException(response.statusCode(), extractMessage(response));
            }
            return response.body();
        } catch (IOException e) {
            throw new ApiException(0, "Impossible de joindre le serveur");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "Requête interrompue");
        }
    }

    private static void handleExpiredSession() {
        Session.expire();
        Platform.runLater(SceneManager::backToLogin);
        throw new SessionExpiredException();
    }

    //Pour lire les messages d'erreur de l'API tels quels 
    private static String extractMessage(HttpResponse<String> response) {
        try {
            JsonNode node = json.readTree(response.body());
            if (node.hasNonNull("detail")) return node.get("detail").asString();
        }catch (Exception ignored) { }
        if(response.statusCode() == 401) return "Session expirée, veuillez vous reconnecter";
        return "Erreur " + response.statusCode();
    }
}