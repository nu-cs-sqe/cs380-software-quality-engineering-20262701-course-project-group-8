package domain;

public enum TerrainType {
    FORESTS,
    HILLS,
    MOUNTAINS,
    FIELDS,
    PASTURES,
    DESERTS;

    public boolean producesResource() {
        return this != DESERTS;
    }
}
