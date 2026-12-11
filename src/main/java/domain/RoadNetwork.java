package domain;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

final class RoadNetwork {

    private final List<Edge> roads;
    private final Predicate<Vertex> blocked;

    RoadNetwork(List<Edge> roads, Predicate<Vertex> blocked) {
        this.roads = List.copyOf(roads);
        this.blocked = blocked;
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
                Vertex next = road.otherEnd(end);
                int rest = blocked.test(next) ? 0 : extendFrom(next, used);
                longest = Math.max(longest, 1 + rest);
                used.remove(road);
            }
        }
        return longest;
    }
}
