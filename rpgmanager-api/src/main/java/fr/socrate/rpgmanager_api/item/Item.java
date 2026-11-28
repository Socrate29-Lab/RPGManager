package fr.socrate.rpgmanager_api.item;

import java.util.Objects;

import jakarta.persistence.*;

@Entity 
@Table(name = "Item")
@Inheritance (strategy = InheritanceType.JOINED)
public class Item {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long itemID;

    @Column (nullable = false, unique = true)
    private String name;

    @Column (nullable = false)
    private String description = "";

    @Column (nullable = false)
    private int cost;

    protected Item() { }

    public Item(String name, String description, int cost){
        this.name = name;
        this.description = Objects.requireNonNullElse(description, "");
        this.cost = cost;
    }

    public Long getItemID() { return this.itemID; }
    public String getName() { return this.name; }
    public String getDescription() { return this.description; }
    public int getCost() { return this.cost; }

    public void updateBase(String name, String description, int cost) {
        this.name = name;
        this.description = Objects.requireNonNullElse(description, "");
        this.cost = cost;
    }
}
