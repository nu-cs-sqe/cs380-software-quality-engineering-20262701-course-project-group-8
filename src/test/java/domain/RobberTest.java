package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.easymock.EasyMock;

public class RobberTest {
    private Board board;
    private Bank bank;
    private Robber robber;
    private Hex desert;

    @BeforeEach
    public void setUp() {
        board = new Board(new Random(0));
        bank = new Bank(new Random(0));
        robber = new Robber(board, bank, new Random(0));
        desert = board.getRobberHex();
    }

    private Hex firstHexWithoutRobber() {
        for (Hex hex : board.getHexes()) {
            if (!hex.hasRobber()) {
                return hex;
            }
        }
        throw new IllegalStateException("No hex without the robber");
    }

    // TC1
    @Test
    public void movableHexes_robberOnDesert_returnsEveryOtherHexInBoardOrder() {
        List<Hex> expected = new ArrayList<>(board.getHexes());
        expected.remove(desert);

        assertEquals(expected, robber.movableHexes());
        assertEquals(18, robber.movableHexes().size());
    }

    // TC2
    @Test
    public void movableHexes_robberMovedOffDesert_listsDesertButNotNewHex() {
        Hex target = firstHexWithoutRobber();
        board.moveRobber(target);

        List<Hex> hexes = robber.movableHexes();

        assertEquals(18, hexes.size());
        assertTrue(hexes.contains(desert));
        assertFalse(hexes.contains(target));
    }

    // TC3
    @Test
    public void moveTo_anotherBoardHex_movesRobberThere() {
        Hex target = firstHexWithoutRobber();

        robber.moveTo(target);

        assertTrue(target.hasRobber());
        assertFalse(desert.hasRobber());
    }

    // TC4
    @Test
    public void moveTo_currentRobberHex_throwsAndRobberStays() {
        assertThrows(IllegalArgumentException.class, () -> robber.moveTo(desert));
        assertTrue(desert.hasRobber());
    }

    // TC5
    @Test
    public void moveTo_hexFromAnotherBoard_throwsAndRobberStays() {
        Hex outside = new Board(new Random(1)).getHexes().get(0);

        assertThrows(IllegalArgumentException.class, () -> robber.moveTo(outside));
        assertTrue(desert.hasRobber());
    }

    private Player playerA() {
        return new Player("A", PlayerColor.RED);
    }

    private Player playerB() {
        return new Player("B", PlayerColor.BLUE);
    }

    private Hex moveRobberOffDesert() {
        Hex target = firstHexWithoutRobber();
        board.moveRobber(target);
        return target;
    }

    // TC6
    @Test
    public void victims_noBuildingOnRobberHex_returnsEmptyList() {
        moveRobberOffDesert();
        Player a = playerA();
        Player b = playerB();
        b.addResource(ResourceType.WOOL, 1);

        assertEquals(List.of(), robber.victims(a, List.of(a, b)));
    }

    // TC7
    @Test
    public void victims_opponentSettlementOnRobberHexWithOneCard_returnsOpponent() {
        Hex target = moveRobberOffDesert();
        Player a = playerA();
        Player b = playerB();
        b.addIntersection(board.getVerticesAt(target).get(0), Building.SETTLEMENT);
        b.addResource(ResourceType.WOOL, 1);

        assertEquals(List.of(b), robber.victims(a, List.of(a, b)));
    }

    // TC8
    @Test
    public void victims_opponentCityOnRobberHexWithOneCard_returnsOpponent() {
        Hex target = moveRobberOffDesert();
        Player a = playerA();
        Player b = playerB();
        b.addIntersection(board.getVerticesAt(target).get(0), Building.CITY);
        b.addResource(ResourceType.WOOL, 1);

        assertEquals(List.of(b), robber.victims(a, List.of(a, b)));
    }

    // TC9
    @Test
    public void victims_opponentSettlementOnRobberHexWithNoCards_returnsEmptyList() {
        Hex target = moveRobberOffDesert();
        Player a = playerA();
        Player b = playerB();
        b.addIntersection(board.getVerticesAt(target).get(0), Building.SETTLEMENT);

        assertEquals(List.of(), robber.victims(a, List.of(a, b)));
    }

    // TC10
    @Test
    public void victims_thiefSettlementOnRobberHex_returnsEmptyList() {
        Hex target = moveRobberOffDesert();
        Player a = playerA();
        Player b = playerB();
        a.addIntersection(board.getVerticesAt(target).get(0), Building.SETTLEMENT);
        a.addResource(ResourceType.WOOL, 1);

        assertEquals(List.of(), robber.victims(a, List.of(a, b)));
    }

    // TC11
    @Test
    public void victims_opponentSettlementOnlyOnNeighborHex_returnsEmptyList() {
        Hex target = moveRobberOffDesert();
        Player a = playerA();
        Player b = playerB();
        Hex neighbor = board.getNeighbors(target).get(0);
        for (Vertex vertex : board.getVerticesAt(neighbor)) {
            if (!board.getVerticesAt(target).contains(vertex)) {
                b.addIntersection(vertex, Building.SETTLEMENT);
                break;
            }
        }
        b.addResource(ResourceType.WOOL, 1);

        assertEquals(1, b.getSettlementCount());
        assertEquals(List.of(), robber.victims(a, List.of(a, b)));
    }

    // TC12
    @Test
    public void victims_twoOpponentsOnRobberHex_returnsBothInListOrder() {
        Hex target = moveRobberOffDesert();
        Player a = playerA();
        Player b = playerB();
        Player c = new Player("C", PlayerColor.ORANGE);
        b.addIntersection(board.getVerticesAt(target).get(0), Building.SETTLEMENT);
        c.addIntersection(board.getVerticesAt(target).get(3), Building.SETTLEMENT);
        b.addResource(ResourceType.WOOL, 1);
        c.addResource(ResourceType.WOOL, 1);

        assertEquals(List.of(b, c), robber.victims(a, List.of(a, b, c)));
    }

    private Robber robberPicking(int total, int index) {
        Random random = EasyMock.createMock(Random.class);
        EasyMock.expect(random.nextInt(total)).andReturn(index);
        EasyMock.replay(random);
        return new Robber(board, bank, random);
    }

    // TC13
    @Test
    public void steal_victimHasOneWool_movesWoolToThief() {
        Player a = playerA();
        Player b = playerB();
        b.addResource(ResourceType.WOOL, 1);

        ResourceType stolen = robberPicking(1, 0).steal(a, b);

        assertEquals(ResourceType.WOOL, stolen);
        assertEquals(1, a.getResourceCount(ResourceType.WOOL));
        assertEquals(0, b.getResourceTotal());
    }

    // TC14
    @Test
    public void steal_indexZero_takesFirstResourceType() {
        Player a = playerA();
        Player b = playerB();
        b.addResource(ResourceType.BRICK, 1);
        b.addResource(ResourceType.WOOL, 1);

        ResourceType stolen = robberPicking(2, 0).steal(a, b);

        assertEquals(ResourceType.BRICK, stolen);
        assertEquals(1, a.getResourceCount(ResourceType.BRICK));
        assertEquals(0, b.getResourceCount(ResourceType.BRICK));
        assertEquals(1, b.getResourceCount(ResourceType.WOOL));
    }

    // TC15
    @Test
    public void steal_lastIndex_takesLastResourceType() {
        Player a = playerA();
        Player b = playerB();
        b.addResource(ResourceType.BRICK, 1);
        b.addResource(ResourceType.WOOL, 1);

        ResourceType stolen = robberPicking(2, 1).steal(a, b);

        assertEquals(ResourceType.WOOL, stolen);
        assertEquals(1, a.getResourceCount(ResourceType.WOOL));
        assertEquals(1, b.getResourceCount(ResourceType.BRICK));
        assertEquals(0, b.getResourceCount(ResourceType.WOOL));
    }

    // TC16
    @Test
    public void steal_victimHasNoCards_throwsAndHandsUnchanged() {
        Player a = playerA();
        Player b = playerB();

        assertThrows(IllegalStateException.class, () -> robber.steal(a, b));
        assertEquals(0, a.getResourceTotal());
        assertEquals(0, b.getResourceTotal());
    }

    // TC17
    @Test
    public void steal_victimIsThief_throwsAndHandUnchanged() {
        Player a = playerA();
        a.addResource(ResourceType.WOOL, 1);

        assertThrows(IllegalArgumentException.class, () -> robber.steal(a, a));
        assertEquals(1, a.getResourceCount(ResourceType.WOOL));
    }

    // TC18
    @Test
    public void discard_oneLumberFromBank_returnsLumberToBank() {
        Player a = playerA();
        bank.giveResource(ResourceType.LUMBER, 1);
        a.addResource(ResourceType.LUMBER, 1);

        robber.discard(a, ResourceType.LUMBER);

        assertEquals(0, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));
    }

    // TC19
    @Test
    public void discard_playerHasNoneOfType_throwsAndNothingChanges() {
        Player a = playerA();
        bank.giveResource(ResourceType.BRICK, 1);

        assertThrows(IllegalStateException.class,
            () -> robber.discard(a, ResourceType.BRICK));
        assertEquals(0, a.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
    }

    // TC20
    @Test
    public void discard_bankAlreadyFull_throwsAndPlayerKeepsCard() {
        Player a = playerA();
        a.addResource(ResourceType.LUMBER, 1);

        assertThrows(IllegalStateException.class,
            () -> robber.discard(a, ResourceType.LUMBER));
        assertEquals(1, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));
    }
}
