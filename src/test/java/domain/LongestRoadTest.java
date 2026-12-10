package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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

    // TC151
    @Test
    public void buildRoad_fifthRoadInChain_endsGameWithCurrentPlayerAsWinner() {
        List<Vertex> path = boardPath(5);
        startPlaying();
        addBoardChain(path.subList(0, 5));
        payForRoad();

        game.buildRoad(new Edge(path.get(4), path.get(5)));

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(alice, game.getWinner());
        assertEquals(5, alice.getRoadCount());
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
    }

    // TC152
    @Test
    public void buildRoad_fourthRoadInChain_keepsGamePlaying() {
        List<Vertex> path = boardPath(4);
        startPlaying();
        addBoardChain(path.subList(0, 4));
        payForRoad();

        game.buildRoad(new Edge(path.get(3), path.get(4)));

        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertNull(game.getWinner());
        assertEquals(4, alice.getRoadCount());
    }

    // TC153
    @Test
    public void buildRoad_fiveRoadsInSeparateChains_keepsGamePlaying() {
        List<Vertex> path = boardPath(6);
        startPlaying();
        addBoardChain(path.subList(0, 3));
        addBoardChain(path.subList(4, 7));
        payForRoad();

        game.buildRoad(new Edge(path.get(2), path.get(3)));

        assertEquals(5, alice.getRoadCount());
        assertEquals(3, game.longestRoadLength(alice));
        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertNull(game.getWinner());
    }

    private void startPlaying() {
        game.startGame();
        GameTestFixtures.completeSetupForTest(game);
    }

    private void payForRoad() {
        for (ResourceType type : List.of(ResourceType.BRICK, ResourceType.LUMBER)) {
            game.getBank().giveResource(type, 1);
            alice.addResource(type, 1);
        }
    }

    private void addBoardChain(List<Vertex> path) {
        for (int i = 1; i < path.size(); i++) {
            alice.addRoad(new Edge(path.get(i - 1), path.get(i)));
        }
    }

    private List<Vertex> boardPath(int roads) {
        Board board = game.getBoard();
        for (Vertex start : board.getVertices()) {
            List<Vertex> path = new ArrayList<>(List.of(start));
            if (extendPath(board, path, roads + 1)) {
                return path;
            }
        }
        throw new AssertionError("Board has no simple path of " + roads + " roads");
    }

    private static boolean extendPath(Board board, List<Vertex> path, int size) {
        if (path.size() == size) {
            return true;
        }
        for (Vertex next : board.getAdjacentVertices(path.get(path.size() - 1))) {
            if (!path.contains(next)) {
                path.add(next);
                if (extendPath(board, path, size)) {
                    return true;
                }
                path.remove(path.size() - 1);
            }
        }
        return false;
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
