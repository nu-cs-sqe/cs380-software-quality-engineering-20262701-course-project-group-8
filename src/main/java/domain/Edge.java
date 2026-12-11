package domain;

import java.util.List;
import java.util.Objects;

public final class Edge {

    private static final String NULL_VERTEX_MESSAGE = "Error: Vertex cannot be null";

    private final Vertex first;
    private final Vertex second;

    public Edge(Vertex first, Vertex second) {
        Objects.requireNonNull(first, NULL_VERTEX_MESSAGE);
        Objects.requireNonNull(second, NULL_VERTEX_MESSAGE);
        if (first.equals(second)) {
            throw new IllegalArgumentException("Error: Edge endpoints must be distinct");
        }

        if (first.compareTo(second) < 0) {
            this.first = first;
            this.second = second;
        } else {
            this.first = second;
            this.second = first;
        }
    }

    public List<Vertex> getEndpoints() {
        return List.of(first, second);
    }

    public boolean touches(Vertex vertex) {
        return first.equals(vertex) || second.equals(vertex);
    }

    public Vertex otherEnd(Vertex vertex) {
        if (!touches(vertex)) {
            throw new IllegalArgumentException("Error: Vertex is not an endpoint of this edge");
        }
        return first.equals(vertex) ? second : first;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Edge)) {
            return false;
        }
        Edge other = (Edge) obj;
        return first.equals(other.first) && second.equals(other.second);
    }

    @Override
    public int hashCode() {
        return Objects.hash(first, second);
    }
}
