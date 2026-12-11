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

    // TC6
    @Test
    public void distribute_cityAndSettlementOnRolledForest_paysBoth() {
        Vertex citySite = vertex(0);
        Vertex settlementSite = vertex(2);
        Hex forest = hex(TerrainType.FORESTS, ROLL);
        alice.addIntersection(citySite, Building.CITY);
        bob.addIntersection(settlementSite, Building.SETTLEMENT);

        expect(board.getHexesProducingResource(ROLL))
            .andReturn(List.of(forest));
        expect(board.getVerticesAt(forest))
            .andReturn(List.of(citySite, settlementSite));
        replay(board);

        production.distribute(ROLL);

        assertEquals(2, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, bob.getResourceCount(ResourceType.LUMBER));
        assertEquals(16, bank.getResourceCount(ResourceType.LUMBER));
    }

    // TC7
    @Test
    public void distribute_twoClaimantsAndShortBank_paysNobody() {
        Vertex citySite = vertex(0);
        Vertex settlementSite = vertex(2);
        Hex forest = hex(TerrainType.FORESTS, ROLL);
        alice.addIntersection(citySite, Building.CITY);
        bob.addIntersection(settlementSite, Building.SETTLEMENT);
        bank.giveResource(ResourceType.LUMBER, 17);

        expect(board.getHexesProducingResource(ROLL))
            .andReturn(List.of(forest));
        expect(board.getVerticesAt(forest))
            .andReturn(List.of(citySite, settlementSite));
        replay(board);

        production.distribute(ROLL);

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bob.getResourceCount(ResourceType.LUMBER));
        assertEquals(2, bank.getResourceCount(ResourceType.LUMBER));
    }

    // TC8
    @Test
    public void distribute_singleClaimantAndShortBank_paysRemainingStock() {
        Vertex site = vertex(0);
        Hex forest = hex(TerrainType.FORESTS, ROLL);
        alice.addIntersection(site, Building.CITY);
        bank.giveResource(ResourceType.LUMBER, 18);

        expect(board.getHexesProducingResource(ROLL))
            .andReturn(List.of(forest));
        expect(board.getVerticesAt(forest)).andReturn(List.of(site));
        replay(board);

        production.distribute(ROLL);

        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bank.getResourceCount(ResourceType.LUMBER));
    }

    // TC9
    @Test
    public void distribute_singleClaimantAndEmptyBank_paysNothing() {
        Vertex site = vertex(0);
        Hex forest = hex(TerrainType.FORESTS, ROLL);
        alice.addIntersection(site, Building.SETTLEMENT);
        bank.giveResource(ResourceType.LUMBER, 19);

        expect(board.getHexesProducingResource(ROLL))
            .andReturn(List.of(forest));
        expect(board.getVerticesAt(forest)).andReturn(List.of(site));
        replay(board);

        production.distribute(ROLL);

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bank.getResourceCount(ResourceType.LUMBER));
    }

    // TC10
    @Test
    public void distribute_shortLumberButEnoughBrick_paysOnlyBrick() {
        Vertex citySite = vertex(0);
        Vertex settlementSite = vertex(2);
        Vertex brickSite = vertex(4);
        Hex forest = new Hex(TerrainType.FORESTS, ROLL,
            new HexCoordinate(0, 0));
        Hex hills = new Hex(TerrainType.HILLS, ROLL,
            new HexCoordinate(1, 0));
        alice.addIntersection(citySite, Building.CITY);
        bob.addIntersection(settlementSite, Building.SETTLEMENT);
        bob.addIntersection(brickSite, Building.SETTLEMENT);
        bank.giveResource(ResourceType.LUMBER, 17);

        expect(board.getHexesProducingResource(ROLL))
            .andReturn(List.of(forest, hills));
        expect(board.getVerticesAt(forest))
            .andReturn(List.of(citySite, settlementSite));
        expect(board.getVerticesAt(hills)).andReturn(List.of(brickSite));
        replay(board);

        production.distribute(ROLL);

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bob.getResourceCount(ResourceType.LUMBER));
        assertEquals(2, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
    }

    // TC11
    @Test
    public void grantStartingResources_threeProductiveHexes_grantsOneOfEach() {
        Vertex site = vertex(0);
        expect(board.getHexesAt(site)).andReturn(List.of(
            hex(TerrainType.FORESTS, ROLL),
            hex(TerrainType.HILLS, ROLL),
            hex(TerrainType.MOUNTAINS, ROLL)));
        replay(board);

        production.grantStartingResources(alice, site);

        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.ORE));
        assertEquals(3, alice.getResourceTotal());
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.ORE));
    }

    // TC12
    @Test
    public void grantStartingResources_desertAndTwoProductiveHexes_skipsDesert() {
        Vertex site = vertex(0);
        expect(board.getHexesAt(site)).andReturn(List.of(
            hex(TerrainType.DESERTS, 0),
            hex(TerrainType.FIELDS, ROLL),
            hex(TerrainType.PASTURES, ROLL)));
        replay(board);

        production.grantStartingResources(alice, site);

        assertEquals(1, alice.getResourceCount(ResourceType.GRAIN));
        assertEquals(1, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(2, alice.getResourceTotal());
        assertEquals(18, bank.getResourceCount(ResourceType.GRAIN));
        assertEquals(18, bank.getResourceCount(ResourceType.WOOL));
    }

    // TC3
    @Test
    public void distribute_settlementOnUnrolledHex_paysNothing() {
        Board realBoard = new Board(new Random(0));
        Vertex site = isolatedSite(realBoard, productiveHex(realBoard));
        alice.addIntersection(site, Building.SETTLEMENT);

        new ResourceProduction(realBoard, bank, List.of(alice, bob, cara))
            .distribute(unrolledNumber(realBoard, site));

        assertEquals(0, alice.getResourceTotal());
        assertBankFull();
    }

    // TC4
    @Test
    public void distribute_rollSeven_paysNothing() {
        Board realBoard = new Board(new Random(0));
        Vertex site = isolatedSite(realBoard, productiveHex(realBoard));
        alice.addIntersection(site, Building.SETTLEMENT);

        new ResourceProduction(realBoard, bank, List.of(alice, bob, cara))
            .distribute(7);

        assertEquals(0, alice.getResourceTotal());
        assertBankFull();
    }

    // TC5
    @Test
    public void distribute_robberOnRolledHex_paysNothing() {
        Board realBoard = new Board(new Random(0));
        Hex blocked = productiveHex(realBoard);
        Vertex site = isolatedSite(realBoard, blocked);
        alice.addIntersection(site, Building.CITY);
        realBoard.moveRobber(blocked);

        new ResourceProduction(realBoard, bank, List.of(alice, bob, cara))
            .distribute(blocked.getNumberDisc());

        assertEquals(0, alice.getResourceTotal());
        assertBankFull();
    }

    private static Hex productiveHex(Board realBoard) {
        for (Hex tile : realBoard.getHexes()) {
            if (tile.getTerrainType().producesResource()) {
                return tile;
            }
        }
        throw new IllegalStateException("No productive hex");
    }

    private static Vertex isolatedSite(Board realBoard, Hex target) {
        for (Vertex site : realBoard.getVerticesAt(target)) {
            if (onlyHexWithItsNumber(realBoard, site, target)) {
                return site;
            }
        }
        throw new IllegalStateException("No isolated site");
    }

    private static boolean onlyHexWithItsNumber(
            Board realBoard, Vertex site, Hex target) {
        for (Hex tile : realBoard.getHexesAt(site)) {
            if (tile != target
                    && tile.getNumberDisc() == target.getNumberDisc()) {
                return false;
            }
        }
        return true;
    }

    private static int unrolledNumber(Board realBoard, Vertex site) {
        for (int roll = 2; roll <= 12; roll++) {
            if (roll != 7 && !touchesNumber(realBoard, site, roll)) {
                return roll;
            }
        }
        throw new IllegalStateException("Every number touches the site");
    }

    private static boolean touchesNumber(
            Board realBoard, Vertex site, int roll) {
        for (Hex tile : realBoard.getHexesAt(site)) {
            if (tile.getNumberDisc() == roll) {
                return true;
            }
        }
        return false;
    }

    private void assertBankFull() {
        for (ResourceType type : ResourceType.values()) {
            assertEquals(Bank.RESOURCE_SUPPLY, bank.getResourceCount(type));
        }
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
