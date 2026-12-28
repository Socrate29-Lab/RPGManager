package fr.socrate.rpgmanager_api.rpgcharacter;

import fr.socrate.rpgmanager_api.auth.CurrentUser;
import fr.socrate.rpgmanager_api.item.*;
import fr.socrate.rpgmanager_api.player.Player;
import fr.socrate.rpgmanager_api.player.PlayerRepository;
import fr.socrate.rpgmanager_api.reference.entity.*;
import fr.socrate.rpgmanager_api.reference.repository.*;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.*;
import fr.socrate.rpgmanager_api.rpgcharacter.linktables.CharCharacteristic;

import org.hibernate.Hibernate;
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
    public RpgCharacterDetail findDetail(UUID characterID, CurrentUser user) {
        return toDetail(getCharacterOrThrow(characterID, user));
    }

    @Transactional(readOnly = true)
    public List<RpgCharacterSummary> findAll() {
        return characterRepository.findAll().stream().map(this::toSummary).toList();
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

    @Transactional 
    public RpgCharacterDetail finalizeCreation(UUID id, CurrentUser user) {
        return modify(id, user, RpgCharacter::finalizeCreation);
    }

    // ------------ Ajout de points dans les compétences à la création du perso -------------------- 
    @Transactional
    public RpgCharacterDetail setSkillRank(UUID id, CurrentUser user, SkillRankRequest request) {
        Skill skill = skillRepository.findById(request.skillID())
                .orElseThrow(() -> notFound("Compétence introuvable"));
                return modify(id, user, c -> c.setSkillRank(skill, request.rank(), !user.admin()));
    }

    @Transactional 
    public RpgCharacterDetail correctCharacteristic(UUID id, CurrentUser user, CharacteristicScoreRequest request) {
        return modify(id, user, c -> c.correctCharacteristic(request.characID(), request.score()));
    }
    
    // ------------ Gestion des traits du personnage  ------------------
    @Transactional 
    public RpgCharacterDetail addTrait(UUID id, CurrentUser user, TraitAddRequest request) {
        Trait trait = traitRepository.findById(request.traitID())
                .orElseThrow(() -> notFound("Trait introuvable"));
        return modify(id, user, c -> c.addTrait(trait, !user.admin()));
    }

    @Transactional
    public RpgCharacterDetail removeTrait(UUID id, CurrentUser user, Long traitID) {
        return modify(id, user, c-> {
            if (!c.removeTrait(traitID, !user.admin())) {
                throw notFound("Le personnage ne possède pas ce trait");
            }
        });
    }

    // ----------- Gestion des talents du personnage -------------
    @Transactional 
    public RpgCharacterDetail setTalentLevel(UUID id, CurrentUser user, TalentLevelRequest request) {
        Talent talent = talentRepository.findById(request.talentID())
                .orElseThrow(() -> notFound("Talent introuvable"));
        return modify(id, user, c -> c.setTalentLevel(talent, request.level(), !user.admin()));
    }

    @Transactional 
    public RpgCharacterDetail removeTalent(UUID id, CurrentUser user, Long talentID) {
        return modify(id, user, c -> {
            Talent talent = talentRepository.findById(talentID)
                    .orElseThrow(() -> notFound("Talent introuvable"));
            c.setTalentLevel(talent, 0, !user.admin());
        });
    }
    

    // ------------ Suppression du personnage (pour le moment supprime vraiment, voir pour mettre des Deleted=1) ---------- 
    @Transactional 
    public void delete(UUID characterID, CurrentUser user) {
        characterRepository.delete(getCharacterOrThrow(characterID, user));
    }

    // ------------- Gestion de l'inventaire -----------
    @Transactional 
    public RpgCharacterDetail addItem(UUID characterID, CurrentUser user, ItemQuantityRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID, user);
        Item item = itemRepository.findById(request.itemID())
                .orElseThrow(() -> notFound("Objet introuvable"));

        character.addItem(item, request.quantity());
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail removeItem(UUID characterID, CurrentUser user, Long itemID, int quantity) {
        RpgCharacter character = getCharacterOrThrow(characterID, user);
        if(!character.removeItem(itemID, quantity)) {
            throw notFound("Le personnage ne possède pas cet objet");
        }
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail equip(UUID characterID, CurrentUser user, Long itemID, Long replaceItemID) {
        RpgCharacter character = getCharacterOrThrow(characterID, user);
        character.equip(itemID, replaceItemID);
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail unequip(UUID characterID, CurrentUser user, Long itemID) {
        RpgCharacter character = getCharacterOrThrow(characterID, user);
        character.unequip(itemID);
        return toDetail(character);
    }

    @Transactional
    public RpgCharacterDetail useConsumable(UUID id, CurrentUser user, Long itemID) {
        return modify(id, user, c -> c.useConsumable(itemID));
    }

    // ----------- Actions sur le personnage (dégâts, soins, fatigue, repos, xp, changement de renommée, etc) -------
    @Transactional
    public RpgCharacterDetail takeDamage(UUID id, CurrentUser user, int amount) {
        return modify(id, user, c -> c.takeDamage(amount));
    }

    @Transactional
    public RpgCharacterDetail heal(UUID id, CurrentUser user, int amount) {
        return modify(id, user, c -> c.heal(amount));
    }

    @Transactional 
    public RpgCharacterDetail fullHeal(UUID id, CurrentUser user) {
        return modify(id, user, c -> c.restoreFullHealth());
    }

    @Transactional
    public RpgCharacterDetail exhaust(UUID id, CurrentUser user, int amount) {
        return modify(id, user, c -> c.exhaust(amount));
    }

    @Transactional
    public RpgCharacterDetail rest(UUID id, CurrentUser user, int amount) {
        return modify(id, user, c -> c.rest(amount));
    }

    @Transactional 
    public RpgCharacterDetail fullRest(UUID id, CurrentUser user) {
        return modify(id, user, c -> c.restoreFullExhaust());
    }

    @Transactional
    public RpgCharacterDetail useTalent(UUID id, CurrentUser user, Long talentID, int level) {
        return modify(id, user, c -> c.useTalent(talentID, level));
    }

    @Transactional 
    public RpgCharacterDetail useLuck(UUID id, CurrentUser user) {
        return modify(id, user, RpgCharacter::useLuck);
    }
    
    @Transactional 
    public RpgCharacterDetail restoreLuck(UUID id, CurrentUser user) {
        return modify(id, user, RpgCharacter::restoreLuck);
    }

    @Transactional
    public RpgCharacterDetail gainXp(UUID id, CurrentUser user, int amount) {
        return modify(id, user, c -> c.gainXp(amount));
    }

    @Transactional
    public RpgCharacterDetail changeRenown(UUID id, CurrentUser user, Long renownID) {
        Renown renown = renownRepository.findById(renownID)
                .orElseThrow(() -> notFound("Renommée introuvable"));
        return modify(id, user, c -> c.changeRenown(renown));
    }

    @Transactional
    public RpgCharacterDetail updateIdentity(UUID id, CurrentUser user, IdentityUpdateRequest request) {
        return modify(id, user, c -> c.updateIdentity(request.name(), request.height(), request.profession()));
    }

    // ------------- Evolution du personnage (dépense d'XP)
    @Transactional 
    public RpgCharacterDetail upgradeSkill(UUID id, CurrentUser user, Long skillID) {
        Skill skill = skillRepository.findById(skillID)
                .orElseThrow(() -> notFound("Compétence introuvable"));
        return modify(id, user, c -> c.upgradeSkill(skill));
    }

    @Transactional 
    public RpgCharacterDetail upgradeTalent(UUID id, CurrentUser user, Long talentID) {
        Talent talent = talentRepository.findById(talentID)
                .orElseThrow(() -> notFound("Talent introuvable"));
        return modify(id, user, c -> c.upgradeTalent(talent));
    }

    @Transactional 
    public RpgCharacterDetail upgradeCharacteristic(UUID id, CurrentUser user, Long characID) {
        return modify(id, user, c -> c.upgradeCharacteristic(characID));
    }

    @Transactional(readOnly = true)
    public List<UpgradeOption> findUpgrades(UUID id, CurrentUser user) {
        RpgCharacter c = getCharacterOrThrow(id, user);
        if (c.getStatus() != CharacterStatus.ACTIVE) return List.of();

        List<UpgradeOption> options = new ArrayList<>();

        for (CharCharacteristic cc : c.getCharacteristics()) {
            int rank = cc.getScore();
            if (rank < CharacterRules.MAX_RANK) {
                options.add(new UpgradeOption("CHARACTERISTIC", cc.getCharacteristic().getCharacID(),
                    cc.getCharacteristic().getName(), rank, rank +1,
                    CharacterRules.characteristicXpToReach(rank + 1)));
            }
        }

        for (Skill skill : skillRepository.findAll()) {
            int rank = c.getInvestedPoints(skill);
            if (rank < CharacterRules.MAX_RANK) {
                options.add(new UpgradeOption("SKILL", skill.getSkillID(), skill.getName(),
                    rank, rank +1, CharacterRules.skillXpToReach(rank + 1)));
            }
        }

        for (Talent talent : talentRepository.findAll()) {
            int level = c.getTalentLevel(talent.getTalentID());
            if (level < CharacterRules.MAX_RANK) {
                options.add(new UpgradeOption("TALENT", talent.getTalentID(), talent.getName(),
                    level, level + 1, CharacterRules.talentXpToReach(level + 1)));
            }
        }

        return options.stream()
                .filter(o -> o.cost() <= c.getXp()) //affiche seulement les upgrades dans le buget en points d'xp
                .sorted(Comparator.comparing(UpgradeOption::kind).thenComparing(UpgradeOption::name))
                .toList();
    }

    // ------------- Méthodes internes ----------

    private RpgCharacter getCharacterOrThrow(UUID characterID, CurrentUser user) {
        Optional<RpgCharacter> character = user.admin()
                ? characterRepository.findById(characterID)
                : characterRepository.findByCharacterIDAndPlayerPlayerID(characterID, user.playerID());
        return character.orElseThrow(() -> notFound("Personnage introuvable"));
    }

    private Map<Long, Characteristic> loadCharacteristics(RpgCharacterCreateRequest request) {
        Set<Long> ids = request.characteristics().stream()
                .map(RpgCharacterCreateRequest.CharacteristicInput::characID)
                .collect(Collectors.toSet());

        if(ids.size() != request.characteristics().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Caractéristique en double");
        }
        int total = request.characteristics().stream()
                .mapToInt(RpgCharacterCreateRequest.CharacteristicInput::score)
                .sum();
        if(total != CharacterRules.CHARACTERISTIC_TOTAL) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Les caractéristiques doivent totaliser " + CharacterRules.CHARACTERISTIC_TOTAL + " points (actuellement" + total + ")");
        }

        List<Characteristic> found = characteristicRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Caractéristique inconnue");
        }

        return found.stream().collect(Collectors.toMap(Characteristic::getCharacID, Function.identity()));
    }

    private RpgCharacterSummary toSummary(RpgCharacter c) {
        return new RpgCharacterSummary(c.getPlayer().getLogin(), c.getCharacterID(), c.getName(), c.getProfession(),
                c.getRenown().getName(), c.getCurrentLife(), c.getLifeMax());
    }

    private RpgCharacterDetail modify(UUID characterID, CurrentUser user, Consumer<RpgCharacter> action){
        RpgCharacter character = getCharacterOrThrow(characterID, user);
        action.accept(character);
        return toDetail(character);
    }

    private RpgCharacterDetail toDetail(RpgCharacter c) {
        List<CharacteristicScore> characteristics = c.getCharacteristics().stream()
                .map(cc -> new CharacteristicScore(
                        cc.getCharacteristic().getCharacID(),
                        cc.getCharacteristic().getName(),
                        cc.getScore(),
                        c.getEffectiveScore(cc.getCharacteristic().getCharacID())))
                .toList();

        List<SkillScore> skills = skillRepository.findAll().stream()
                .map(skill -> new SkillScore(
                        skill.getSkillID(),
                        skill.getName(),
                        c.getInvestedPoints(skill),
                        c.computeSkillTotal(skill),
                        c.computeSkillBase(skill)))
                .toList();

        List<TraitSummary> traits = c.getTraits().stream()
                    .map(ct -> new TraitSummary(
                            ct.getTrait().getTraitID(),
                            ct.getTrait().getName(),
                            ct.getTrait().getTraitType(),
                            ct.getTrait().getCost(),
                            ct.getTrait().getModulation(),
                            ct.getTrait().getDescription()))
                    .toList();

        List<TalentLevel> talents = c.getTalents().stream()
                .map(ct -> new TalentLevel(
                        ct.getTalent().getTalentID(),
                        ct.getTalent().getName(),
                        ct.getLevel(),
                        ct.getTalent().getDescription()))
                .toList();

        List<InventoryItem> inventory = c.getInventory().stream()
        .map(ci -> {
            int usesPerUnit = Hibernate.unproxy(ci.getItem()) instanceof Consumable cons ? cons.getUses() : 0;
            int remaining = (usesPerUnit > 0 && ci.getRemainingUses() == 0) ? usesPerUnit : ci.getRemainingUses();
            return new InventoryItem(
                    ci.getItem().getItemID(),
                    ci.getItem().getName(),
                    ItemType.of(ci.getItem()).name(),
                    ci.getQuantity(),
                    ci.getEquippedQuantity(),
                    remaining,
                    usesPerUnit);
        })
        .toList();

        return new RpgCharacterDetail(c.getCharacterID(), c.getName(), c.getHeight(),
                c.getProfession(), c.getLifeMax(), c.getCurrentLife(),
                c.getExhaustMax(), c.getCurrentExhaust(), c.getXp(), c.getTotalXp(), c.getLuck(),
                c.getRenown().getRenownID(), c.getRenown().getName(), c.getStatus(), c.getSkillPointsRemaining(), c.getTalentPointsRemaining(),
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
