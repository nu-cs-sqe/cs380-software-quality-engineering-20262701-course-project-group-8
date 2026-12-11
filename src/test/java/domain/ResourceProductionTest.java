package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.mock;
import static org.easymock.EasyMock.replay;

public class ResourceProductionTest {

    private static final int ROLL = 6;

    private Player alice;
    private Player bob;
    private Player cara;
    private Board board;
    private Bank bank;
    private ResourceProduction production;

    @BeforeEach
    public void setUp() {
        alice = new Player("Alice", PlayerColor.RED);
        bob = new Player("Bob", PlayerColor.BLUE);
        cara = new Player("Cara", PlayerColor.ORANGE);
        board = mock(Board.class);
        bank = new Bank(new Random(0));
        production = new ResourceProduction(
            board, bank, List.of(alice, bob, cara));
    }

    // TC1
    @Test
    public void distribute_settlementOnRolledForest_paysOneLumber() {
        Vertex site = vertex(0);
        Hex forest = hex(TerrainType.FORESTS, ROLL);
        alice.addIntersection(site, Building.SETTLEMENT);

        expect(board.getHexesProducingResource(ROLL))
            .andReturn(List.of(forest));
        expect(board.getVerticesAt(forest)).andReturn(List.of(site));
        replay(board);

        production.distribute(ROLL);

        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));
    }

    // TC2
    @Test
    public void distribute_cityOnRolledForest_paysTwoLumber() {
        Vertex site = vertex(0);
        Hex forest = hex(TerrainType.FORESTS, ROLL);
        alice.addIntersection(site, Building.CITY);

        expect(board.getHexesProducingResource(ROLL))
            .andReturn(List.of(forest));
        expect(board.getVerticesAt(forest)).andReturn(List.of(site));
        replay(board);

        production.distribute(ROLL);

        assertEquals(2, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(17, bank.getResourceCount(ResourceType.LUMBER));
    }

    private static Hex hex(TerrainType type, int number) {
        return new Hex(type, number, new HexCoordinate(0, 0));
    }

    private static Vertex vertex(int n) {
        return new Vertex(
            new HexCoordinate(n, 0),
            new HexCoordinate(n, 1),
            new HexCoordinate(n + 1, 0));
    }
}
