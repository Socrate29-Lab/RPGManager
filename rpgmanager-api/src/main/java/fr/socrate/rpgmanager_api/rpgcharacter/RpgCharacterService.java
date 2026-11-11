package fr.socrate.rpgmanager_api.rpgcharacter;

import fr.socrate.rpgmanager_api.player.Player;
import fr.socrate.rpgmanager_api.player.PlayerRepository;
import fr.socrate.rpgmanager_api.reference.entity.Characteristic;
import fr.socrate.rpgmanager_api.reference.entity.Renown;
import fr.socrate.rpgmanager_api.reference.entity.Skill;
import fr.socrate.rpgmanager_api.reference.repository.CharacteristicRepository;
import fr.socrate.rpgmanager_api.reference.repository.RenownRepository;
import fr.socrate.rpgmanager_api.reference.repository.SkillRepository;
import fr.socrate.rpgmanager_api.rpgcharacter.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RpgCharacterService {

    private final RpgCharacterRepository characterRepository;
    private final PlayerRepository playerRepository;
    private final RenownRepository renownRepository;
    private final CharacteristicRepository characteristicRepository;
    private final SkillRepository skillRepository;  

    public RpgCharacterService(RpgCharacterRepository characterRepository,
                               PlayerRepository playerRepository,
                               RenownRepository renownRepository,
                               CharacteristicRepository characteristicRepository,
                               SkillRepository skillRepository){
        this.characterRepository = characterRepository;
        this.playerRepository = playerRepository;
        this.renownRepository = renownRepository;
        this.characteristicRepository = characteristicRepository;
        this.skillRepository = skillRepository;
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

    @Transactional
    public RpgCharacterDetail investInSkill(UUID characterID, SkillInvestRequest request) {
        RpgCharacter character = getCharacterOrThrow(characterID);
        Skill skill = skillRepository.findById(request.skillID())
                .orElseThrow(() -> notFound("Compétence introuvable"));

        character.investInSkill(skill, request.points());
        return toDetail(character);
    }

    // ------------ Suppression (pour le moment supprime vraiment, voir pour mettre des Deleted=1) ---------- 
    @Transactional 
    public void delete(UUID characterID) {
        characterRepository.delete(getCharacterOrThrow(characterID));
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

    private RpgCharacterDetail toDetail(RpgCharacter c) {
        List<CharacteristicScore> characteristics = c.getCharacteristics().stream()
                .map(cc -> new CharacteristicScore(
                        cc.getCharacteristic().getCharacID(),
                        cc.getCharacteristic().getName(),
                        cc.getScore()))
                .toList();

        List<SkillScore> skills = c.getSkills().stream()
                .map(cs -> new SkillScore(
                        cs.getSkill().getSkillID(),
                        cs.getSkill().getName(),
                        cs.getScore(),
                        c.computeSkillTotal(cs)))
                .toList();

        return new RpgCharacterDetail(c.getCharacterID(), c.getName(), c.getHeight(),
                c.getProfession(), c.getLifeMax(), c.getCurrentLife(),
                c.getExhaustMax(), c.getCurrentExhaust(), c.getXp(), c.getLuck(),
                c.getRenown().getRenownID(), c.getRenown().getName(),
                characteristics,
                skills,
                List.of(), List.of());   //talents, traits : plus tard
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
