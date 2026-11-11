package fr.socrate.rpgmanager_api.item;

//Les différents slots où l'on peut équiper des items, avec le nombre d'items de chaque type qui peut être accueilli
public enum EquipmentSlot {
    ONE_HAND(Zone.HANDS, 1),
    TWO_HANDS(Zone.HANDS, 2),
    TORSO(Zone.TORSO, 1),
    ACCESSORY(Zone.ACCESSORIES, 1);

    public enum Zone {
        HANDS(2), TORSO(1), ACCESSORIES(3);

        private final int capacity;
        Zone(int capacity) { this.capacity = capacity; }
        public int getCapacity() { return capacity; }
    }

    private final Zone zone;
    private final int units;

    EquipmentSlot(Zone zone, int units) {
        this.zone = zone;
        this.units = units;
    }

    public Zone getZone() { return zone; }
    public int getUnits() { return units; }
}