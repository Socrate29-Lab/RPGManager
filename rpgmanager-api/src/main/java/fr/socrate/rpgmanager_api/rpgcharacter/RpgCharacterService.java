package fr.socrate.rpgmanager_api.rpgcharacter;

import fr.socrate.rpgmanager_api.item.*;
import fr.socrate.rpgmanager_api.player.Player;
import fr.socrate.rpgmanager_api.player.PlayerRepository;
import fr.socrate.rpgmanager_api.reference.entity.*;
import fr.socrate.rpgmanager_api.reference.repository.*;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RpgCharacterService {

    private final RpgCharacterRepository characterRepository;
    private final PlayerRepository playerRepository;
    private final RenownRepository renownRepository;
    private final CharacteristicRepository characteristicRepository;
    private final SkillRepository skillRepository;  
    private final TraitRepository traitRepository;
    private final TalentRepository talentRepository;
    private final ItemRepository itemRepository;

    public RpgCharacterService(RpgCharacterRepository characterRepository,
                               PlayerRepository playerRepository,
                               RenownRepository renownRepository,
                               CharacteristicRepository characteristicRepository,
                               SkillRepository skillRepository,
                               TraitRepository traitRepository,
                               TalentRepository talentRepository,
                               ItemRepository itemRepository){
        this.characterRepository = characterRepository;
        this.playerRepository = playerRepository;
        this.renownRepository = renownRepository;
        this.characteristicRepository = characteristicRepository;
        this.skillRepository = skillRepository;
        this.traitRepository = traitRepository;
        this.talentRepository = talentRepository;
        this.itemRepository = itemRepository;
    }
    
    // ------------- Lecture -----------
    //Liste des personnage d'un joueur --> Summary donne les infos pour afficher une card
    @Transactional (readOnly = true)
    public List<RpgCharacterSummary> findByPlayer(UUID playerID) {
        return characterRepository.findByPlayerPlayerID(playerID).stream()
                .map(this::toSummary)
                .toList();
    }

    //Lecture d'UN personnage --> Pour l'affichage de sa fiche complète
    @Transactional (readOnly = true)
    public RpgCharacterDetail findDetail(UUID characterID) {
        return toDetail(getCharacterOrThrow(characterID));
    }

    // ------------ Création -----------
    @Transactional 
    public RpgCharacterDetail create(UUID playerID, RpgCharacterCreateRequest request) {
        Player player = playerRepository.findById(playerID)
                .orElseThrow(() -> notFound("Joueur introuvable"));
        Renown renown = renownRepository.findById(request.renownID())
                .orElseThrow(() -> notFound("Renommée introuvable"));

        Map<Long, Characteristic> characteristics = loadCharacteristics(request);

        RpgCharacter character = new RpgCharacter(player, renown, request.name(),
                request.height(), request.profession(), request.luck());

        for(var input : request.characteristics()) {
            character.addCharacteristic(characteristics.get(input.characID()), input.score());
        }
        character.restoreFullHealth();
        return toDetail(characterRepository.save(character));
    }

    // ------------ Ajout de points dans les compétences à la création du perso -------------------- 
    @Transactional
    public RpgCharacterDetail investInSkill(UUID characterID, SkillInvestRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        Skill skill = skillRepository.findById(request.skillID())
                .orElseThrow(() -> notFound("Compétence introuvable"));

        character.investInSkill(skill, request.points());
        return toDetail(character);
    }

    // ------------ Ajout des traits au personnage à la création du perso ------------------
    @Transactional 
    public RpgCharacterDetail addTrait(UUID characterID, TraitAddRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        Trait trait = traitRepository.findById(request.traitID())
                .orElseThrow(() -> notFound("Trait introuvable"));

        if (character.hasTrait(trait)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le personnage possède déjà ce trait");
        }
        character.addTrait(trait);
        return toDetail(character);
    }

    // ----------- Ajout des talents du personnage -------------
    @Transactional 
    public RpgCharacterDetail setTalentLevel(UUID characterID, TalentLevelRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        Talent talent = talentRepository.findById(request.talentID())
                .orElseThrow(() -> notFound("Talent introuvable"));
        
        character.setTalentLevel(talent,request.level());
        return toDetail(character);
    }
    

    // ------------ Suppression du personnage (pour le moment supprime vraiment, voir pour mettre des Deleted=1) ---------- 
    @Transactional 
    public void delete(UUID characterID) {
        characterRepository.delete(getCharacterOrThrow(characterID));
    }

    // ----------- Suppression d'un trait ---------
    @Transactional
    public RpgCharacterDetail removeTrait(UUID characterID, Long traitID) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        character.removeTrait(traitID);
        return toDetail(character);
    }

    // ---------- Suppression d'un talent -----------
    @Transactional 
    public RpgCharacterDetail removeTalent(UUID characterID, Long talentID) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        character.removeTalent(talentID);
        return toDetail(character);
    }

    // ------------- Gestion de l'inventaire -----------
    @Transactional 
    public RpgCharacterDetail addItem(UUID characterID, ItemQuantityRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        Item item = itemRepository.findById(request.itemID())
                .orElseThrow(() -> notFound("Objet introuvable"));

        character.addItem(item, request.quantity());
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail removeItem(UUID characterID, Long itemID, int quantity) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        if(!character.removeItem(itemID, quantity)) {
            throw notFound("Le personnage ne possède pas cet objet");
        }
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail equip(UUID characterID, Long itemID, Long replaceItemID) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        character.equip(itemID, replaceItemID);
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail unequip(UUID characterID, Long itemID) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        character.unequip(itemID);
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail useConsumable(UUID id, Long itemID) {
        return modify(id, c -> c.useConsumable(itemID));
    }

    // ----------- Actions sur le personnage (dégâts, soins, fatigue, repos, xp, changement de renommée, etc) -------
    @Transactional
    public RpgCharacterDetail takeDamage(UUID id, int amount) {
        return modify(id, c -> c.takeDamage(amount));
    }

    @Transactional
    public RpgCharacterDetail heal(UUID id, int amount) {
        return modify(id, c -> c.heal(amount));
    }

    @Transactional 
    public RpgCharacterDetail fullHeal(UUID id) {
        return modify(id, c -> c.restoreFullHealth());
    }

    @Transactional
    public RpgCharacterDetail exhaust(UUID id, int amount) {
        return modify(id, c -> c.exhaust(amount));
    }

    @Transactional
    public RpgCharacterDetail rest(UUID id, int amount) {
        return modify(id, c -> c.rest(amount));
    }

    @Transactional 
    public RpgCharacterDetail fullRest(UUID id) {
        return modify(id, c -> c.restoreFullExhaust());
    }

    @Transactional
    public RpgCharacterDetail gainXp(UUID id, int amount) {
        return modify(id, c -> c.gainXp(amount));
    }

    @Transactional
    public RpgCharacterDetail changeRenown(UUID id, Long renownID) {
        Renown renown = renownRepository.findById(renownID)
                .orElseThrow(() -> notFound("Renommée introuvable"));
        return modify(id, c -> c.changeRenown(renown));
    }

    @Transactional
    public RpgCharacterDetail updateIdentity(UUID id, IdentityUpdateRequest request) {
        return modify(id, c -> c.updateIdentity(request.name(), request.height(), request.profession()));
    }

    // ------------- Méthodes internes ----------

    private RpgCharacter getCharacterOrThrow(UUID characterID) {
        return characterRepository.findById(characterID)
                .orElseThrow(() -> notFound("Personnage introuvable"));
    }

    private Map<Long, Characteristic> loadCharacteristics(RpgCharacterCreateRequest request) {
        Set<Long> ids = request.characteristics().stream()
                .map(RpgCharacterCreateRequest.CharacteristicInput::characID)
                .collect(Collectors.toSet());

        if(ids.size() != request.characteristics().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Caractéristique en double");
        }

        List<Characteristic> found = characteristicRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Caractéristique inconnue");
        }

        return found.stream().collect(Collectors.toMap(Characteristic::getCharacID, Function.identity()));
    }

    private RpgCharacterSummary toSummary(RpgCharacter c) {
        return new RpgCharacterSummary(c.getCharacterID(), c.getName(), c.getProfession(),
                c.getRenown().getName(), c.getCurrentLife(), c.getLifeMax());
    }

    private RpgCharacterDetail modify(UUID characterID, Consumer<RpgCharacter> action){
        RpgCharacter character = getCharacterOrThrow(characterID);
        action.accept(character);
        return toDetail(character);
    }

    private RpgCharacterDetail toDetail(RpgCharacter c) {
        List<CharacteristicScore> characteristics = c.getCharacteristics().stream()
                .map(cc -> new CharacteristicScore(
                        cc.getCharacteristic().getCharacID(),
                        cc.getCharacteristic().getName(),
                        cc.getScore()))
                .toList();

        List<SkillScore> skills = skillRepository.findAll().stream()
                .map(skill -> new SkillScore(
                        skill.getSkillID(),
                        skill.getName(),
                        c.getInvestedPoints(skill),
                        c.computeSkillTotal(skill)))
                .toList();

        List<TraitSummary> traits = c.getTraits().stream()
                    .map(ct -> new TraitSummary(
                            ct.getTrait().getTraitID(),
                            ct.getTrait().getName(),
                            ct.getTrait().getTraitType(),
                            ct.getTrait().getCost(),
                            ct.getTrait().getModulation()))
                    .toList();

        List<TalentLevel> talents = c.getTalents().stream()
                .map(ct -> new TalentLevel(
                        ct.getTalent().getTalentID(),
                        ct.getTalent().getName(),
                        ct.getLevel()))
                .toList();

        List<InventoryItem> inventory = c.getInventory().stream()
                    .map(ci -> new InventoryItem(
                            ci.getItem().getItemID(),
                            ci.getItem().getName(),
                            ItemType.of(ci.getItem()).name(),
                            ci.getQuantity(),
                            ci.getEquippedQuantity(),
                            ci.getRemainingUses()))
                    .toList();

        return new RpgCharacterDetail(c.getCharacterID(), c.getName(), c.getHeight(),
                c.getProfession(), c.getLifeMax(), c.getCurrentLife(),
                c.getExhaustMax(), c.getCurrentExhaust(), c.getXp(), c.getLuck(),
                c.getRenown().getRenownID(), c.getRenown().getName(),
                characteristics,
                skills,
                talents,
                traits,
                inventory
                );
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
