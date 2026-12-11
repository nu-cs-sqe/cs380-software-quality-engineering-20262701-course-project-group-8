package domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RoadNetworkTest {

    // TC1
    @Test
    public void longestLength_noRoads_returnsZero() {
        RoadNetwork network = new RoadNetwork(List.of());

        assertEquals(0, network.longestLength());
    }

    private static List<Edge> chain(int... vertices) {
        List<Edge> roads = new ArrayList<>();
        for (int i = 1; i < vertices.length; i++) {
            roads.add(new Edge(vertex(vertices[i - 1]), vertex(vertices[i])));
        }
        return roads;
    }

    private static Vertex vertex(int n) {
        return new Vertex(
            new HexCoordinate(n, 0),
            new HexCoordinate(n, 1),
            new HexCoordinate(n + 1, 0));
    }
}
