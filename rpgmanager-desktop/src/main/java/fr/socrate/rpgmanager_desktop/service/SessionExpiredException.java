package fr.socrate.rpgmanager_desktop.service;

public class SessionExpiredException extends ApiException {
    public SessionExpiredException() {
        super (401, "Session expirée, veuillez vous reconnecter");
    }    
}
