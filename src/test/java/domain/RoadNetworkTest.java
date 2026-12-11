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

    // TC2
    @Test
    public void longestLength_oneRoad_returnsOne() {
        RoadNetwork network = new RoadNetwork(chain(0, 1));

        assertEquals(1, network.longestLength());
    }

    // TC3
    @Test
    public void longestLength_twoRoadsSharingVertex_returnsTwo() {
        RoadNetwork network = new RoadNetwork(chain(0, 1, 2));

        assertEquals(2, network.longestLength());
    }

    // TC4
    @Test
    public void longestLength_twoSeparateRoads_returnsOne() {
        List<Edge> roads = chain(0, 1);
        roads.addAll(chain(5, 6));
        RoadNetwork network = new RoadNetwork(roads);

        assertEquals(1, network.longestLength());
    }

    // TC5
    @Test
    public void longestLength_chainWithBranch_returnsThree() {
        List<Edge> roads = chain(0, 1, 2, 3);
        roads.addAll(chain(1, 9));
        RoadNetwork network = new RoadNetwork(roads);

        assertEquals(3, network.longestLength());
    }

    // TC6
    @Test
    public void longestLength_closedLoop_countsEachRoadOnce() {
        RoadNetwork network = new RoadNetwork(chain(0, 1, 2, 3, 4, 5, 0));

        assertEquals(6, network.longestLength());
    }

    // TC7
    @Test
    public void longestLength_loopWithTail_returnsSeven() {
        List<Edge> roads = chain(0, 1, 2, 3, 4, 5, 0);
        roads.addAll(chain(0, 9));
        RoadNetwork network = new RoadNetwork(roads);

        assertEquals(7, network.longestLength());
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
