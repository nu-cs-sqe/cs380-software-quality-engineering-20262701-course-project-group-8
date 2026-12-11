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
            case FORESTS:
                return ResourceType.LUMBER;
            case HILLS:
                return ResourceType.BRICK;
            case MOUNTAINS:
                return ResourceType.ORE;
            case FIELDS:
                return ResourceType.GRAIN;
            case PASTURES:
                return ResourceType.WOOL;
            default:
                throw new IllegalStateException(
                    "Error: Desert produces no resource");
        }
    }
}
