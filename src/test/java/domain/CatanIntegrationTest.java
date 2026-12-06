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
