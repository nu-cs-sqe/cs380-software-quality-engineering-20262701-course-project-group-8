package domain;

public final class Harbor {

    private final Edge edge;
    private final HarborType type;

    public Harbor(Edge edge, HarborType type) {
        this.edge = edge;
        this.type = type;
    }

    public HarborType getType() {
        return type;
    }

    public Edge getEdge() {
        return edge;
    }
}
