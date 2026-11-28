package fr.socrate.rpgmanager_api.admin;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import fr.socrate.rpgmanager_api.item.ItemService;
import fr.socrate.rpgmanager_api.item.dto.ItemRequest;
import fr.socrate.rpgmanager_api.item.dto.ItemResponse;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/admin/items")
public class AdminItemController {
    
    private final ItemService itemService;

    public AdminItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping 
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse create(@Valid @RequestBody ItemRequest request) {
        return itemService.create(request);
    }

    @PutMapping("/{id}")
    public ItemResponse update(@PathVariable Long id, @Valid @RequestBody ItemRequest request){
        return itemService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        itemService.delete(id);
    }
}
