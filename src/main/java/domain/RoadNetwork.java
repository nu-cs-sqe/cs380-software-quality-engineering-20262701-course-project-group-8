package domain;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class RoadNetwork {

    private final List<Edge> roads;

    RoadNetwork(List<Edge> roads) {
        this.roads = List.copyOf(roads);
    }

    int longestLength() {
        int longest = 0;
        for (Edge road : roads) {
            for (Vertex start : road.getEndpoints()) {
                longest = Math.max(longest, extendFrom(start, new HashSet<>()));
            }
        }
        return longest;
    }

    private int extendFrom(Vertex end, Set<Edge> used) {
        int longest = 0;
        for (Edge road : roads) {
            if (!used.contains(road) && road.touches(end)) {
                used.add(road);
                longest = Math.max(longest, 1 + extendFrom(road.otherEnd(end), used));
                used.remove(road);
            }
        }
        return longest;
    }
}
