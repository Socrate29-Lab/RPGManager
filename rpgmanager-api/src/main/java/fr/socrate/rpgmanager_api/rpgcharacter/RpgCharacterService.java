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
    public RpgCharacterDetail findDetail(UUID characterID, UUID playerID) {
        return toDetail(getCharacterOrThrow(characterID, playerID));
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
    public RpgCharacterDetail investInSkill(UUID characterID, UUID playerID, SkillInvestRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
        Skill skill = skillRepository.findById(request.skillID())
                .orElseThrow(() -> notFound("Compétence introuvable"));

        character.investInSkill(skill, request.points());
        return toDetail(character);
    }

    // ------------ Ajout des traits au personnage à la création du perso ------------------
    @Transactional 
    public RpgCharacterDetail addTrait(UUID characterID, UUID playerID, TraitAddRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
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
    public RpgCharacterDetail setTalentLevel(UUID characterID, UUID playerID, TalentLevelRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
        Talent talent = talentRepository.findById(request.talentID())
                .orElseThrow(() -> notFound("Talent introuvable"));
        
        character.setTalentLevel(talent,request.level());
        return toDetail(character);
    }
    

    // ------------ Suppression du personnage (pour le moment supprime vraiment, voir pour mettre des Deleted=1) ---------- 
    @Transactional 
    public void delete(UUID characterID, UUID playerID) {
        characterRepository.delete(getCharacterOrThrow(characterID, playerID));
    }

    // ----------- Suppression d'un trait ---------
    @Transactional
    public RpgCharacterDetail removeTrait(UUID characterID, UUID playerID, Long traitID) {
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
        character.removeTrait(traitID);
        return toDetail(character);
    }

    // ---------- Suppression d'un talent -----------
    @Transactional 
    public RpgCharacterDetail removeTalent(UUID characterID, UUID playerID, Long talentID) {
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
        character.removeTalent(talentID);
        return toDetail(character);
    }

    // ------------- Gestion de l'inventaire -----------
    @Transactional 
    public RpgCharacterDetail addItem(UUID characterID, UUID playerID, ItemQuantityRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
        Item item = itemRepository.findById(request.itemID())
                .orElseThrow(() -> notFound("Objet introuvable"));

        character.addItem(item, request.quantity());
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail removeItem(UUID characterID, UUID playerID, Long itemID, int quantity) {
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
        if(!character.removeItem(itemID, quantity)) {
            throw notFound("Le personnage ne possède pas cet objet");
        }
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail equip(UUID characterID, UUID playerID, Long itemID, Long replaceItemID) {
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
        character.equip(itemID, replaceItemID);
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail unequip(UUID characterID, UUID playerID, Long itemID) {
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
        character.unequip(itemID);
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail useConsumable(UUID id, UUID playerID, Long itemID) {
        return modify(id, playerID, c -> c.useConsumable(itemID));
    }

    // ----------- Actions sur le personnage (dégâts, soins, fatigue, repos, xp, changement de renommée, etc) -------
    @Transactional
    public RpgCharacterDetail takeDamage(UUID id, UUID playerID, int amount) {
        return modify(id, playerID, c -> c.takeDamage(amount));
    }

    @Transactional
    public RpgCharacterDetail heal(UUID id, UUID playerID, int amount) {
        return modify(id, playerID, c -> c.heal(amount));
    }

    @Transactional 
    public RpgCharacterDetail fullHeal(UUID id, UUID playerID) {
        return modify(id, playerID, c -> c.restoreFullHealth());
    }

    @Transactional
    public RpgCharacterDetail exhaust(UUID id, UUID playerID, int amount) {
        return modify(id, playerID, c -> c.exhaust(amount));
    }

    @Transactional
    public RpgCharacterDetail rest(UUID id, UUID playerID, int amount) {
        return modify(id, playerID, c -> c.rest(amount));
    }

    @Transactional 
    public RpgCharacterDetail fullRest(UUID id, UUID playerID) {
        return modify(id, playerID, c -> c.restoreFullExhaust());
    }

    @Transactional
    public RpgCharacterDetail gainXp(UUID id, UUID playerID, int amount) {
        return modify(id, playerID, c -> c.gainXp(amount));
    }

    @Transactional
    public RpgCharacterDetail changeRenown(UUID id, UUID playerID, Long renownID) {
        Renown renown = renownRepository.findById(renownID)
                .orElseThrow(() -> notFound("Renommée introuvable"));
        return modify(id, playerID, c -> c.changeRenown(renown));
    }

    @Transactional
    public RpgCharacterDetail updateIdentity(UUID id, UUID playerID, IdentityUpdateRequest request) {
        return modify(id, playerID, c -> c.updateIdentity(request.name(), request.height(), request.profession()));
    }

    // ------------- Méthodes internes ----------

    private RpgCharacter getCharacterOrThrow(UUID characterID, UUID playerID) {
        return characterRepository.findByCharacterIDAndPlayerPlayerID(characterID, playerID)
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

    private RpgCharacterDetail modify(UUID characterID, UUID playerID, Consumer<RpgCharacter> action){
        RpgCharacter character = getCharacterOrThrow(characterID, playerID);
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
