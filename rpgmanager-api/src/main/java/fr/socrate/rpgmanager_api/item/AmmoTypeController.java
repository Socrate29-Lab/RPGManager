package fr.socrate.rpgmanager_api.item;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.socrate.rpgmanager_api.item.dto.AmmoTypeResponse;

@RestController 
@RequestMapping("/api/ammo-types")
public class AmmoTypeController {
    
    private final AmmoTypeRepository ammoTypeRepository;

    public AmmoTypeController(AmmoTypeRepository ammoTypeRepository) {
        this.ammoTypeRepository = ammoTypeRepository;
    }

    @GetMapping 
    public List<AmmoTypeResponse> getAll() {
        return ammoTypeRepository.findAll().stream()
                .map(a -> new AmmoTypeResponse(a.getAmmoTypeID(), a.getName()))
                .toList();
    }
}
