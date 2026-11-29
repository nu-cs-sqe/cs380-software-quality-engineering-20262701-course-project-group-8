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
}
