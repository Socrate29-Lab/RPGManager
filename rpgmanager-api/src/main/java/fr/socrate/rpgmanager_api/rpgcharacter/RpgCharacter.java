package fr.socrate.rpgmanager_api.rpgcharacter;

import fr.socrate.rpgmanager_api.rpgcharacter.linktables.*;

import java.util.*;

import org.hibernate.Hibernate;

import fr.socrate.rpgmanager_api.item.Consumable;
import fr.socrate.rpgmanager_api.item.Equipment;
import fr.socrate.rpgmanager_api.item.EquipmentSlot;
import fr.socrate.rpgmanager_api.item.Item;
import fr.socrate.rpgmanager_api.player.Player;
import fr.socrate.rpgmanager_api.reference.TraitType;
import fr.socrate.rpgmanager_api.reference.entity.*;
import jakarta.persistence.*;

@Entity
@Table(name = "RpgCharacter")
public class RpgCharacter {
    
    @Id
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID characterID; 

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String height;

    @Column(nullable = false)
    private String profession;

    @Column(nullable = false)
    private int currentLife;

    @Column(nullable = false)
    private int exhaustMax;

    @Column(nullable = false)
    private int currentExhaust;

    @Column (nullable = false)
    private int xp;

    @Column (nullable = false)
    private int totalXp = 0;

    @Column(nullable = false)
    private int luck;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CharacterStatus status = CharacterStatus.CREATION;

    //Clé étrangère vers Player
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "playerID")
    private Player player;

    //Clé étrangère vers Renown
    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "renownID")
    private Renown renown;

    //Clé étrangère de CharCharacteristic
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CharCharacteristic> characteristics = new ArrayList<>();

    //Clé étrangère de CharSkill
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CharSkill> skills = new ArrayList<>();

    //Clé étrangère de CharTrait
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CharTrait> traits = new ArrayList<>();

    //Clé étrangère de CharTalent
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CharTalent> talents = new ArrayList<>();

    //Clé étrangère de CharInventory
    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CharInventory> inventory = new ArrayList<>();
    
    protected RpgCharacter() { }

    public RpgCharacter(Player player, String name) {
        this.player = player;
        this.name = name;
    }

    public RpgCharacter(Player player, Renown renown, String name, String height, String profession, int luck){
        this.player = player;
        this.renown = renown;
        this.name = name;
        this.height = height;
        this.profession = profession;
        this.exhaustMax = CharacterRules.DEFAULT_EXHAUST_MAX;
        this.currentExhaust = CharacterRules.DEFAULT_EXHAUST_MAX;
        this.luck = luck;
        this.xp = 0;
    }

    public void addCharacteristic(Characteristic characteristic, int score) {
        characteristics.add(new CharCharacteristic(this, characteristic, score));
    }

    //Getters
    public UUID getCharacterID() { return this.characterID; }
    public Player getPlayer() { return this.player; }
    public String getName() { return this.name; }
    public String getHeight() { return this.height; }
    public String getProfession() { return this.profession; }
    public int getCurrentLife() { return this.currentLife; }
    public int getExhaustMax() {return this.exhaustMax; }
    public int getCurrentExhaust() {return this.currentExhaust; }
    public Renown getRenown() { return this.renown; }
    public int getXp() { return this.xp; }
    public int getTotalXp() { return this.totalXp; }
    public int getLuck() { return this.luck; }
    public CharacterStatus getStatus() { return status; }
    public List<CharCharacteristic> getCharacteristics() { return this.characteristics; }
    public List<CharSkill> getSkills() { return List.copyOf(skills); }
    public List<CharTrait> getTraits() { return List.copyOf(traits); }
    public List<CharTalent> getTalents() { return List.copyOf(talents); }
    public List<CharInventory> getInventory() { return List.copyOf(inventory); }

    //Méthodes --> les avoir ici permet de garantir des règles directement avec l'entité
    public int getLifeMax() {
        return getEffectiveScore(CharacterRules.VIGUEUR_ID)*CharacterRules.LIFE_PER_VIGUEUR;
    }

    public int getCharacteristicScore(Long characID){
        return characteristics.stream()
                .filter(cc -> cc.getCharacteristic().getCharacID().equals(characID))
                .mapToInt(CharCharacteristic::getScore)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Caractéristique manquante : "+ characID));
    }

    public int getEffectiveScore(Long characID) {
        int bonus = traits.stream()
                .mapToInt(ct -> ct.getTrait().characteristicModifier(characID))
                .sum();
        int score = getCharacteristicScore(characID) + bonus;
        return Math.clamp(score, CharacterRules.CORRECTION_MIN, CharacterRules.CORRECTION_MAX);
        // clamp --> Limite la valeur entre CORRECTION_MIN et CORRECTION_MAX
    }

    public void restoreFullHealth() {
        this.currentLife = getLifeMax();
    }

    public void takeDamage(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Dégâts négatifs impossibles");
        this.currentLife = Math.max(0, currentLife - amount);
    }

    public void heal(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Soin négatif impossible");
        this.currentLife = Math.min(getLifeMax(), currentLife + amount);
    }

    public void useTalent(Long talentID, int level) {
        int mastered = getTalentLevel(talentID);
        if (mastered == 0) {
            throw new NoSuchElementException("Le personnage ne maîtrise pas ce talent");
        }
        if (level < 1 || level > mastered) {
            throw new IllegalArgumentException("Ce talent peut être utilisé du niveau 1 au niveau " + mastered);
        }

        int fromExhaust = Math.min(currentExhaust, level);   // ce que l'endurance peut payer
        int overflow = level - fromExhaust;                  // le reste est pris sur les PV
        currentExhaust -= fromExhaust;
        currentLife = Math.max(0, currentLife - overflow);
    }

    public void useLuck() {
        if (luck == 0) throw new IllegalStateException("Le personnage n'a plus de chance à dépenser");
        this.luck = 0;
    }

    public void restoreLuck() {
        this.luck = 1;
    }

    public void gainXp(int amount) {
        if (amount < 0) throw new IllegalArgumentException("XP négative");
        this.xp += amount;
        this.totalXp += amount;
    }

    private void spendXp(int cost) {
        requireActive();
        if (cost > this.xp) throw new IllegalStateException("Vous n'avez pas assez d'XP à dépenser");
        this.xp -= cost;
    }

    public void exhaust(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Epuisement négatif");
        this.currentExhaust = Math.max(0, currentExhaust - amount);
    }

    public void rest(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Repos négatif");
        this.currentExhaust = Math.min(exhaustMax, currentExhaust + amount);
    }

    public void restoreFullExhaust() {
        this.currentExhaust = getExhaustMax();
    }

    public void changeRenown(Renown renown) {
        this.renown = Objects.requireNonNull(renown);
    }

    public void updateIdentity(String name, String height, String profession){
        this.name = name;
        this.height = height;
        this.profession = profession;
    }

    public void increaseExhaustMax(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Augmentation invalide");
        this.exhaustMax += amount;
    }

    //Pour ajouter la liste de toutes les compétences à la feuille de personnage (elles ont un score de base, calculé sur les caractéristiques du personnage)
    public int computeSkillBase(Skill skill) {
        List<Long> baseIds = skill.getBaseCharacteristics().stream()
                .map(Characteristic::getCharacID)
                .toList();
        int sum = baseIds.stream().mapToInt(this::getEffectiveScore).sum();
        return Math.ceilDiv(sum, baseIds.size());
    }

    public int computeSkillTotal(Skill skill) {
        int traitBonus = traits.stream()
                .mapToInt(ct -> ct.getTrait().skillModifier(skill.getSkillID()))
                .sum();
        return Math.max(0, computeSkillBase(skill) + getInvestedPoints(skill) + traitBonus);
    }

    //Pour ajouter les points investis dans les compétences
    public int getInvestedPoints(Skill skill) {
        return skills.stream()
                .filter(cs -> cs.getSkill().getSkillID().equals(skill.getSkillID()))
                .mapToInt(CharSkill::getScore)
                .findFirst()
                .orElse(0);
    }

    //Améliorer ses caractéristiques APRES la création
    public void upgradeCharacteristic(Long characID) {
        requireActive();
        CharCharacteristic line = characteristics.stream()
                .filter(cc -> cc.getCharacteristic().getCharacID().equals(characID))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Caractéristique introuvable"));

        checkCanUpgrade(line.getScore());
        int targetRank = line.getScore() +1;
        spendXp(CharacterRules.characteristicXpToReach(targetRank));
        line.changeScore(targetRank);

        //Les PV max augmentent avec la Vigueur : le personnage gange aussi ces PV tout de suite
        if (characID.equals(CharacterRules.VIGUEUR_ID)) {
            currentLife += CharacterRules.LIFE_PER_VIGUEUR;
        }
    }

    //Corriger un score de caractéristique (pour le MJ, appliquer le malus d'un trait par exemple)
    public void correctCharacteristic(Long characID, int score) {
        if (score < CharacterRules.CORRECTION_MIN || score > CharacterRules.CORRECTION_MAX) {
            throw new IllegalArgumentException("Le score doit être compris entre " + CharacterRules.CORRECTION_MIN + " et " + CharacterRules.CORRECTION_MAX);
        }
        CharCharacteristic line = characteristics.stream()
                .filter(cc -> cc.getCharacteristic().getCharacID().equals(characID))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Caractéristique introuvable"));

        line.changeScore(score);
        clampCurrentValues(); //Pour baisser les pv actuels si les PV max deviennent inférieurs
    }

    public void setSkillRank(Skill skill, int rank, boolean enforceRules) {
        checkRank(rank);
        Optional<CharSkill> line = skills.stream()
                .filter(cs -> cs.getSkill().getSkillID().equals(skill.getSkillID()))
                .findFirst();
        int currentRank = line.map(CharSkill::getScore).orElse(0);

        if (enforceRules) {
            requireCreation();
            int remaining = getSkillPointsRemaining()
                    + CharacterRules.creationCost(currentRank) //Rend le coût de l'ancien rang
                    - CharacterRules.creationCost(rank); //Paie le coût du nouveau
            if (remaining < 0) {
                throw new IllegalStateException("Points de compétence insuffisants (il en manque " + (-remaining) + ")");
            }
        }
        if (rank == 0) {
            line.ifPresent(skills::remove); //La ligne "disparait" (elle sera quand même affichée à 0 sur la fiche de personnage)
        } else if (line.isPresent()) {
            line.get().changeScore(rank);
        } else {
            skills.add(new CharSkill(this, skill, rank));
        }
    }

    //Augmenter une compétence (après création)
    public void upgradeSkill(Skill skill) {
        requireActive();
        Optional<CharSkill> line = skills.stream()
                .filter(cs -> cs.getSkill().getSkillID().equals(skill.getSkillID()))
                .findFirst();
        int currentRank = line.map(CharSkill::getScore).orElse(0);

        checkCanUpgrade(currentRank);
        int targetRank = currentRank + 1;
        spendXp(CharacterRules.skillXpToReach(targetRank)); //Paye les points

        if (line.isPresent()) { //Monte le rang
            line.get().changeScore(targetRank);
        } else {
            skills.add(new CharSkill(this, skill, targetRank));
        }
    }

    //Vérifier si le personnage a déjà un trait (Qualité/Défaut)
    public boolean hasTrait(Trait trait) {
        return traits.stream().anyMatch(ct -> ct.getTrait().getTraitID().equals(trait.getTraitID()));
    }

    //Pour ajouter un trait
    public void addTrait(Trait trait, boolean enforceRules) {
        if (hasTrait(trait)) throw new IllegalStateException("Le personnage possède déjà ce trait");

        if (enforceRules) {
            requireCreation();
            boolean flaw = trait.getTraitType() == TraitType.FLAW;
            long sameType = traits.stream()
                    .filter(CharTrait::isAcquiredAtCreation)
                    .filter(ct -> ct.getTrait().getTraitType() == trait.getTraitType())
                    .count();
            if (flaw && sameType >= CharacterRules.MAX_FLAWS) {
                throw new IllegalStateException("Un personnage ne peut pas avoir plus de " + CharacterRules.MAX_FLAWS + " défauts");
            }
            if (!flaw && sameType >= CharacterRules.MAX_QUALITIES) {
                throw new IllegalStateException("Un personnage ne peut pas avoir plus de " + CharacterRules.MAX_QUALITIES + " qualités");
            }
        }

        CharTrait line = new CharTrait(this, trait, status == CharacterStatus.CREATION);
        traits.add(line);

        if (enforceRules && hasNegativeBudget()) {
            traits.remove(line);                       // on annule l'ajout
            throw new IllegalStateException("Points insuffisants pour prendre ce trait");
        }
        clampCurrentValues();
    }

    public boolean removeTrait(Long traitID, boolean enforceRules) {
        Optional<CharTrait> line = traits.stream()
                .filter(ct -> ct.getTrait().getTraitID().equals(traitID))
                .findFirst();
        if (line.isEmpty()) return false;
        if (enforceRules) requireCreation();

        traits.remove(line.get());

        if (enforceRules && hasNegativeBudget()) {
            traits.add(line.get());                    // on annule le retrait
            throw new IllegalStateException("Retirer ce trait rendrait un budget négatif : libérez d'abord des points");
        }
        clampCurrentValues();
        return true;
    }

    private boolean hasNegativeBudget() {
        return getSkillPointsRemaining() < 0 || getTalentPointsRemaining() < 0;
    }

    /** Après un changement de Vigueur effective, les PV ne doivent pas dépasser le nouveau maximum. */
    private void clampCurrentValues() {
        currentLife = Math.min(currentLife, getLifeMax());
    }

    //Pour ajouter un talent ou modifier son niveau
    public void setTalentLevel(Talent talent, int level, boolean enforceRules) {
        checkRank(level);
        Optional<CharTalent> line = talents.stream()
                .filter(ct -> ct.getTalent().getTalentID().equals(talent.getTalentID()))
                .findFirst();
        int currentLevel = line.map(CharTalent::getLevel).orElse(0);

        if (enforceRules) {
            requireCreation();
            int remaining = getTalentPointsRemaining()
                    + CharacterRules.creationCost(currentLevel)
                    - CharacterRules.creationCost(level);
            if (remaining < 0) {
                throw new IllegalStateException("Points de talent insuffisants (il en manque " + (-remaining) + ")");
            }
        }

        if (level == 0) {
            line.ifPresent(talents::remove);
        } else if (line.isPresent()) {
            line.get().changeLevel(level);
        } else {
            talents.add(new CharTalent(this, talent, level));
        }
    }

    public int getTalentLevel(Long talentID) {
        return talents.stream()
                .filter(ct -> ct.getTalent().getTalentID().equals(talentID))
                .mapToInt(CharTalent::getLevel)
                .findFirst()
                .orElse(0);
    }

    //Pour retirer un talent
    public void removeTalent(Long talentID) {
        talents.removeIf(ct -> ct.getTalent().getTalentID().equals(talentID));
    }

    //Modifier les talents une fois la création terminée
    public void upgradeTalent(Talent talent) {
        requireActive();
        Optional<CharTalent> line = talents.stream()
                .filter(ct -> ct.getTalent().getTalentID().equals(talent.getTalentID()))
                .findFirst();
        int currentLevel = line.map(CharTalent::getLevel).orElse(0);

        checkCanUpgrade(currentLevel);
        int targetLevel = currentLevel + 1;
        spendXp(CharacterRules.talentXpToReach(targetLevel));

        if (line.isPresent()) {
            line.get().changeLevel(targetLevel);
        } else {
            talents.add(new CharTalent(this, talent, targetLevel));
        }
    }

    //Valider la création du personnage
    public void finalizeCreation() {
        requireCreation();
        int skillPoints = getSkillPointsRemaining();
        int talentPoints = getTalentPointsRemaining();
        if (skillPoints != 0 || talentPoints != 0) {
            throw new IllegalStateException("Dépensez tous vos points (compétences : " + skillPoints
                                                + ", talents : " + talentPoints + ")");
        }
        this.status = CharacterStatus.ACTIVE;
    }

    private Optional<CharInventory> findInventoryLine(Long itemID) {
        return inventory.stream()
                .filter(ci -> ci.getItem().getItemID().equals(itemID))
                .findFirst();
    }

    public void addItem(Item item, int quantity) {
        findInventoryLine(item.getItemID())
                .ifPresentOrElse(
                    ci -> ci.addQuantity(quantity),
                    () -> inventory.add(new CharInventory(this, item, quantity)));
    }

    public boolean removeItem(Long itemID, int quantity) {
        Optional<CharInventory> line = findInventoryLine(itemID);
        if (line.isEmpty()) return false;

        CharInventory ci = line.get();
        ci.removeQuantity(quantity);
        if (ci.getQuantity() == 0) {
            inventory.remove(ci);
        }
        return true;
    }

    public void useConsumable(Long itemID) {
        CharInventory line = findInventoryLine(itemID)
                .orElseThrow(() -> new NoSuchElementException("Le personnage ne possède pas cet objet"));

        if (!(Hibernate.unproxy(line.getItem()) instanceof Consumable consumable)) {
            throw new IllegalArgumentException("Cet objet n'est pas un consommable");
        }

        line.useOne(consumable.getUses());

        if (line.getQuantity() == 0) {
            inventory.remove(line);
        }
    }

    public void equip(Long itemID, Long replaceItemID) {
        CharInventory line = findInventoryLine(itemID)
                .orElseThrow(()-> new NoSuchElementException("Le personnage ne possède pas cet objet"));

        if(!(Hibernate.unproxy(line.getItem()) instanceof Equipment equipment)) {
            throw new IllegalArgumentException("Cet objet ne peut pas être équipé");
        }
        if(!line.canEquipMore()) {
            throw new IllegalStateException("Tous les exemplaires sont déjà équipés");
        }

        EquipmentSlot slot = equipment.getSlot();
        makeRoom(slot, replaceItemID);
        line.equipOne();
    }

    public void unequip(Long itemId) {
        findInventoryLine(itemId)
                .orElseThrow(() -> new NoSuchElementException("Le personnage ne possède pas cet objet"))
                .unequipOne();
    }
    
    //Si un item est déjà équipé à l'emplacement où on veut en équiper un second
    private void makeRoom(EquipmentSlot slot, Long replaceItemID) {
    EquipmentSlot.Zone zone = slot.getZone();
    List<CharInventory> equippedInZone = equippedIn(zone);

        if (slot.getUnits() == zone.getCapacity()) {
            equippedInZone.forEach(CharInventory::unequipAll);
            return;
        }

        if (usedUnits(equippedInZone) + slot.getUnits() <= zone.getCapacity()) {
            return;
        }

        Optional<CharInventory> twoHanded = equippedInZone.stream()
                .filter(ci -> slotOf(ci).getUnits() == zone.getCapacity())
                .findFirst();
        if (twoHanded.isPresent()) {
            twoHanded.get().unequipAll();
            return;
        }

        if (equippedInZone.size() == 1) {
            equippedInZone.get(0).unequipOne();
            return;
        }

        // Plusieurs objets différents : il faut savoir lequel remplacer
        if (replaceItemID == null) {
            throw new IllegalStateException("Précisez l'objet à remplacer");
        }
        equippedInZone.stream()
                .filter(ci -> ci.getItem().getItemID().equals(replaceItemID))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("L'objet à remplacer n'est pas équipé dans cette zone"))
                .unequipOne();
    }

    //Pour savoir quels zones et slots sont déjà équippés
    private List<CharInventory> equippedIn(EquipmentSlot.Zone zone) {
        return inventory.stream()
                .filter(ci -> ci.getEquippedQuantity() > 0)
                .filter(ci -> slotOf(ci).getZone() == zone)
                .toList();
    }

    private int usedUnits(List<CharInventory> lines) {
        return lines.stream()
                .mapToInt(ci -> ci.getEquippedQuantity() * slotOf(ci).getUnits())
                .sum();
    }

    private EquipmentSlot slotOf(CharInventory ci) {
        return ((Equipment) Hibernate.unproxy(ci.getItem())).getSlot();
    }

    // ---- Calculs pour la création du perso ----
    public int getSkillPointsRemaining() {
        int budget = (getEffectiveScore(CharacterRules.INTELLIGENCE_ID) 
                + getEffectiveScore(CharacterRules.VOLONTE_ID)) * 3;
        
        for (CharTrait ct : traits) {
            if(!ct.isAcquiredAtCreation()) continue; //Exclue les traits donnés par le MJ après la création
            int cost = ct.getTrait().getCost();
            budget += ct.getTrait().getTraitType() == TraitType.FLAW ? cost : -cost;
        }

        int spent = skills.stream().mapToInt(cs -> CharacterRules.creationCost(cs.getScore())).sum();
        return budget - spent;
    }

    public int getTalentPointsRemaining() {
        int budget = CharacterRules.talentPointsForSoul(getEffectiveScore(CharacterRules.AME_ID));
        int spent = talents.stream().mapToInt(ct -> CharacterRules.creationCost(ct.getLevel())).sum();
        return budget - spent;
    }

    private void checkRank(int rank) {
        if (rank < 0 || rank > CharacterRules.MAX_RANK) {
            throw new IllegalArgumentException("Le rang doit être compris entre 0 et " + CharacterRules.MAX_RANK);
        }
    }

    private void checkCanUpgrade(int currentRank) {
    if (currentRank >= CharacterRules.MAX_RANK) {
        throw new IllegalStateException("Le rang maximum (" + CharacterRules.MAX_RANK + ") est déjà atteint");
    }
}

    //Vérifier le statut du personnage (Création ou non)
    private void requireCreation() {
        if (status != CharacterStatus.CREATION) {
            throw new IllegalStateException("La création du personnage est terminée");
        }
    }

    private void requireActive() {
        if (status != CharacterStatus.ACTIVE) {
            throw new IllegalStateException("La création du personnage n'est pas terminée");
        }
    }
}
