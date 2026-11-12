package fr.socrate.rpgmanager_api.item;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import fr.socrate.rpgmanager_api.item.dto.ItemResponse;;

@RestController 
@RequestMapping("/api/items")
public class ItemController {
    
    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemResponse> getAll(@RequestParam (required = false) ItemType type) {
        return itemService.findAll(type);
    }

    @GetMapping("/{id}")
    public  ItemResponse getById(@PathVariable Long id) {
        return itemService.findById(id);
    }
}
