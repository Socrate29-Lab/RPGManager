package fr.socrate.rpgmanager_api.player;

import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "Player")
public class Player {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID playerID;

    @Column (nullable = false, unique = true)
    private String login;

    @Column (nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.PLAYER;

    protected Player() {}

    public Player(String login, String password){
        this.login = login;
        this.password = password;
    }

    public UUID getPlayerId() { return this.playerID; }
    public String getLogin() { return this.login; }
    public String getPassword() { return this.password; }
    public Role getRole() { return this.role; }
    public void setLogin(String login) { this.login = login; }
    public void setPassword(String password) { this.password = password; }
}
