package fr.socrate.rpgmanager_api.rpgcharacter;

public final class CharacterRules {

    private CharacterRules() { }

    // ---- ID des Caracteristiques de référence ----
    public static final long VIGUEUR_ID = 3L;
    public static final long VOLONTE_ID = 5L;
    public static final long INTELLIGENCE_ID = 6L;
    public static final long AME_ID = 8L;

    // ---- Création : points à répartir dans les caractéristiques ----
    public static final int CHARACTERISTIC_TOTAL = 24;
    public static final int CHARACTERISTIC_MIN = 1;
    public static final int MAX_RANK = 5; // <-- pour Carac, Comp et Talent

    // ---- Outrepassement des règles pour un MJ ----
    public static final int CORRECTION_MIN = 0;
    public static final int CORRECTION_MAX = MAX_RANK +1;

    // ---- Création : traits ----
    public static final int MAX_FLAWS = 3;
    public static final int MAX_QUALITIES = 2;

    // ---- Création coûts non cumulatifs (index = rang) ----
    private static final int[] CREATION_RANK_COST = {0, 1, 2, 4, 8, 16};

    // ---- Création : points de talents gagnés selon le score d'Âme ----
    private static final int[] TALENT_POINTS_BY_SOUL = {0, 2, 4, 8, 16, 24};

    // ---- Progression : coût en CP pour atteindre chaque rang (cumulatif) ----
    private static final int [] SKILL_XP_TO_REACH = {0, 8, 2, 4, 8, 16};
    private static final int[] TALENT_XP_TO_REACH = {0, 16, 8, 16, 32, 64};
    private static final int[] CHARACTERISTIC_XP_TO_REACH = {0, 0, 12, 24, 48, 96};

    // ---- Autres règles ----
    public static final int LIFE_PER_VIGUEUR = 3;
    public static final int DEFAULT_EXHAUST_MAX = 20;
    
    public static int creationCost(int rank) {
        return CREATION_RANK_COST[rank];
    }

    public static int talentPointsForSoul(int soul) {
        return TALENT_POINTS_BY_SOUL[Math.min(soul, MAX_RANK)];
    }

    public static int skillXpToReach(int rank) { return SKILL_XP_TO_REACH[rank]; }
    public static int talentXpToReach(int level) { return TALENT_XP_TO_REACH[level]; }
    public static int characteristicXpToReach(int rank) { return CHARACTERISTIC_XP_TO_REACH[rank]; }
}
