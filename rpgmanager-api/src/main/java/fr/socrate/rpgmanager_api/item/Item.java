package fr.socrate.rpgmanager_api.item;

import jakarta.persistence.*;

@Entity 
@Table(name = "Item")
public class Item {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long itemID;

    @Column (nullable = false, unique = true)
    private String name;

    @Column (nullable = false)
    private String description;

    @Column (nullable = false)
    private int cost;
}
