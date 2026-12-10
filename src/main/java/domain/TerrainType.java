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

    public ResourceType getResource() {
        switch (this) {
            case HILLS:
                return ResourceType.BRICK;
            default:
                return ResourceType.LUMBER;
        }
    }
}
