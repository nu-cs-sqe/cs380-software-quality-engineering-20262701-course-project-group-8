package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class LongestRoadTest {

    private Player alice;
    private Game game;

    @BeforeEach
    public void setUp() {
        alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        game = new Game(List.of(alice, bob, cara));
    }

    // TC140
    @Test
    public void longestRoadLength_noRoads_returnsZero() {
        assertEquals(0, game.longestRoadLength(alice));
    }

    // TC141
    @Test
    public void longestRoadLength_oneRoad_returnsOne() {
        alice.addRoad(new Edge(vertex(0), vertex(1)));

        assertEquals(1, game.longestRoadLength(alice));
    }

    // TC142
    @Test
    public void longestRoadLength_twoConnectedRoads_returnsTwo() {
        alice.addRoad(new Edge(vertex(0), vertex(1)));
        alice.addRoad(new Edge(vertex(1), vertex(2)));

        assertEquals(2, game.longestRoadLength(alice));
    }

    // TC143
    @Test
    public void longestRoadLength_twoSeparateRoads_returnsOne() {
        alice.addRoad(new Edge(vertex(0), vertex(1)));
        alice.addRoad(new Edge(vertex(2), vertex(3)));

        assertEquals(1, game.longestRoadLength(alice));
    }

    // TC144
    @Test
    public void longestRoadLength_fourRoadChain_returnsFour() {
        addChain(alice, 0, 1, 2, 3, 4);

        assertEquals(4, game.longestRoadLength(alice));
    }

    // TC145
    @Test
    public void longestRoadLength_fiveRoadChain_returnsFive() {
        addChain(alice, 0, 1, 2, 3, 4, 5);

        assertEquals(5, game.longestRoadLength(alice));
    }

    // TC146
    @Test
    public void longestRoadLength_chainWithBranch_returnsThree() {
        addChain(alice, 0, 1, 2, 3);
        addChain(alice, 1, 9);

        assertEquals(3, game.longestRoadLength(alice));
    }

    // TC147
    @Test
    public void longestRoadLength_closedLoop_countsEachRoadOnce() {
        addChain(alice, 0, 1, 2, 3, 4, 5, 0);

        assertEquals(6, game.longestRoadLength(alice));
    }

    // TC148
    @Test
    public void longestRoadLength_loopWithTail_returnsSeven() {
        addChain(alice, 0, 1, 2, 3, 4, 5, 0);
        addChain(alice, 0, 9);

        assertEquals(7, game.longestRoadLength(alice));
    }

    // TC149
    @Test
    public void longestRoadLength_ownSettlementInsideChain_returnsFour() {
        addChain(alice, 0, 1, 2, 3, 4);
        alice.addIntersection(vertex(2), Building.SETTLEMENT);

        assertEquals(4, game.longestRoadLength(alice));
    }

    // TC150
    @Test
    public void longestRoadLength_playerNotInGame_throwsIllegalArgumentException() {
        Player outsider = new Player("Dan", PlayerColor.WHITE);

        assertThrows(IllegalArgumentException.class,
            () -> game.longestRoadLength(outsider));
    }

    private static void addChain(Player player, int... vertices) {
        for (int i = 1; i < vertices.length; i++) {
            player.addRoad(new Edge(vertex(vertices[i - 1]), vertex(vertices[i])));
        }
    }

    private static Vertex vertex(int n) {
        return new Vertex(
            new HexCoordinate(n, 0),
            new HexCoordinate(n, 1),
            new HexCoordinate(n + 1, 0));
    }
}
