package domain;

public enum HarborType {
    GENERAL(null),
    LUMBER(ResourceType.LUMBER),
    BRICK(ResourceType.BRICK),
    ORE(ResourceType.ORE),
    GRAIN(ResourceType.GRAIN),
    WOOL(ResourceType.WOOL);

    private final ResourceType resource;

    HarborType(ResourceType resource) {
        this.resource = resource;
    }

    public boolean matches(ResourceType offer) {
        return resource != null && resource == offer;
    }
}
