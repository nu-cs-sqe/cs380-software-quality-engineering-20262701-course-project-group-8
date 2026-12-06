package domain;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CatanIntegrationTest {

    private static final int HEX_COUNT = 19;
    private static final int VERTEX_COUNT = 54;
    private static final int EDGE_COUNT = 72;
    private static final int LOW_TOKEN = 2;
    private static final int HIGH_TOKEN = 12;
    private static final int ROBBER_TOKEN = 7;

    // TC1, F1
    @Test
    public void f1_generatesTheBoard() {
        Board board = new Board(new Random(1));
        List<Hex> hexes = board.getHexes();

        assertEquals(HEX_COUNT, hexes.size());
        assertEquals(4, count(hexes, TerrainType.FORESTS));
        assertEquals(3, count(hexes, TerrainType.HILLS));
        assertEquals(3, count(hexes, TerrainType.MOUNTAINS));
        assertEquals(4, count(hexes, TerrainType.FIELDS));
        assertEquals(4, count(hexes, TerrainType.PASTURES));
        assertEquals(1, count(hexes, TerrainType.DESERTS));
        assertEquals(VERTEX_COUNT, board.getVertices().size());
        assertEquals(EDGE_COUNT, board.getEdges().size());
        assertTokensAndRobber(board, hexes);
    }

    // TC2, F2
    @Test
    public void f2_tracksPlayersPiecesAndPoints() {
        PlayerColor[] colors = PlayerColor.values();
        Player[] players = new Player[colors.length];
        for (int i = 0; i < colors.length; i++) {
            players[i] = new Player("P" + i, colors[i]);
            assertZero(players[i]);
        }
        assertUniqueColors(players);

        Player player = players[0];
        player.addResource(ResourceType.LUMBER, 1);
        player.addIntersection(vertex(0), Building.SETTLEMENT);
        player.addIntersection(vertex(2), Building.CITY);
        player.addRoad(new Edge(vertex(0), vertex(1)));
        player.addDevelopmentCard(new DevelopmentCard(DevelopmentCardType.KNIGHT, 0));
        player.addVictoryPoints(1);

        assertEquals(1, totalResources(player));
        assertEquals(1, player.getSettlementCount());
        assertEquals(1, player.getCityCount());
        assertEquals(1, player.getRoadCount());
        assertEquals(1, player.getDevelopmentCardCount());
        assertEquals(1, player.getVictoryPoints());
        for (int i = 1; i < players.length; i++) {
            assertZero(players[i]);
        }
    }

    private static void assertUniqueColors(Player[] players) {
        for (int i = 0; i < players.length; i++) {
            for (int j = i + 1; j < players.length; j++) {
                assertFalse(players[i].getColor().equals(players[j].getColor()));
            }
        }
    }

    private static void assertZero(Player player) {
        assertEquals(0, totalResources(player));
        assertEquals(0, player.getSettlementCount());
        assertEquals(0, player.getCityCount());
        assertEquals(0, player.getRoadCount());
        assertEquals(0, player.getDevelopmentCardCount());
        assertEquals(0, player.getVictoryPoints());
    }

    private static int totalResources(Player player) {
        int total = 0;
        for (ResourceType type : ResourceType.values()) {
            total += player.getResourceCount(type);
        }
        return total;
    }

    private static Vertex vertex(int n) {
        return new Vertex(
            new HexCoordinate(n, 0),
            new HexCoordinate(n, 1),
            new HexCoordinate(n + 1, 0));
    }

    private static int count(List<Hex> hexes, TerrainType terrain) {
        int total = 0;
        for (Hex hex : hexes) {
            if (hex.getTerrainType() == terrain) {
                total++;
            }
        }
        return total;
    }

    private static void assertTokensAndRobber(Board board, List<Hex> hexes) {
        Map<Integer, Integer> tokens = new HashMap<>();
        int robbers = 0;
        for (Hex hex : hexes) {
            if (hex.hasRobber()) {
                robbers++;
            }
            if (hex.getTerrainType() == TerrainType.DESERTS) {
                assertEquals(0, hex.getNumberDisc());
                assertTrue(hex.hasRobber());
            } else {
                assertFalse(hex.hasRobber());
                int number = hex.getNumberDisc();
                assertTrue(number >= LOW_TOKEN && number <= HIGH_TOKEN);
                assertTrue(number != ROBBER_TOKEN);
                tokens.merge(number, 1, Integer::sum);
            }
        }
        assertEquals(1, robbers);
        assertEquals(TerrainType.DESERTS, board.getRobberHex().getTerrainType());
        assertEquals(1, tokens.get(LOW_TOKEN));
        assertEquals(1, tokens.get(HIGH_TOKEN));
        for (int number = 3; number <= 11; number++) {
            if (number != ROBBER_TOKEN) {
                assertEquals(2, tokens.get(number));
            }
        }
    }
}
