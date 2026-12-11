package domain;

import java.util.List;

final class RoadNetwork {

    private final List<Edge> roads;

    RoadNetwork(List<Edge> roads) {
        this.roads = List.copyOf(roads);
    }

    int longestLength() {
        return roads.size();
    }
}
