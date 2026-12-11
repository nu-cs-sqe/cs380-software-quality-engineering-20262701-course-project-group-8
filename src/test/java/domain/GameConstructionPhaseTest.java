package domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.easymock.EasyMock.*;

import static domain.GameTestFixtures.completeSetupForTest;

public class GameConstructionPhaseTest {

    private static Game startedGame(
        List<Player> players, Board board, Bank bank) {
        Game game = new Game(players, board, bank);
        game.startGame();
        return game;
    }

    private static Vertex vertex(int n) {
        return new Vertex(
            new HexCoordinate(n, 0),
            new HexCoordinate(n, 1),
            new HexCoordinate(n + 1, 0));
    }

        // TC102
    @Test
    public void buildCity_gameNotStarted_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 2);

        alice.addResource(ResourceType.ORE, 3);
        alice.addResource(ResourceType.GRAIN, 2);

        replay(board);

        Game game = new Game(
            List.of(alice, bob, cara), board, bank);

        assertEquals(GamePhase.NOT_STARTED, game.getPhase());

        assertThrows(IllegalStateException.class,
            () -> game.buildCity(site));

        assertEquals(GamePhase.NOT_STARTED, game.getPhase());

        assertEquals(1, alice.getSettlementCount());
        assertEquals(0, alice.getCityCount());
        assertEquals(1, alice.getVictoryPoints());

        assertTrue(alice.getSettlementLocations().contains(site));

        assertEquals(3, alice.getResourceCount(ResourceType.ORE));
        assertEquals(2, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.ORE));
        assertEquals(17, bank.getResourceCount(ResourceType.GRAIN));

        verify(board);
    }

    // TC103
    @Test
    public void buildCity_gameInSetup_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 2);

        alice.addResource(ResourceType.ORE, 3);
        alice.addResource(ResourceType.GRAIN, 2);

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        assertEquals(GamePhase.SETUP, game.getPhase());

        assertThrows(IllegalStateException.class,
            () -> game.buildCity(site));

        assertEquals(GamePhase.SETUP, game.getPhase());
        assertEquals(alice, game.getSetupPlayer());

        assertEquals(1, alice.getSettlementCount());
        assertEquals(0, alice.getCityCount());
        assertEquals(1, alice.getVictoryPoints());

        assertTrue(alice.getSettlementLocations().contains(site));

        assertEquals(3, alice.getResourceCount(ResourceType.ORE));
        assertEquals(2, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.ORE));
        assertEquals(17, bank.getResourceCount(ResourceType.GRAIN));

        verify(board);
    }

    // TC104
    @Test
    public void buildCity_gameFinished_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(10);

        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 2);

        alice.addResource(ResourceType.ORE, 3);
        alice.addResource(ResourceType.GRAIN, 2);

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);
        game.endGame(alice);

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(alice, game.getWinner());

        assertThrows(IllegalStateException.class,
            () -> game.buildCity(site));

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(alice, game.getWinner());

        assertEquals(1, alice.getSettlementCount());
        assertEquals(0, alice.getCityCount());
        assertEquals(10, alice.getVictoryPoints());

        assertTrue(alice.getSettlementLocations().contains(site));

        assertEquals(3, alice.getResourceCount(ResourceType.ORE));
        assertEquals(2, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.ORE));
        assertEquals(17, bank.getResourceCount(ResourceType.GRAIN));

        verify(board);
    }

    // TC105
    @Test
    public void buildSettlement_vertexOutsideBoard_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex start = vertex(0);
        Vertex target = vertex(1);

        alice.addRoad(new Edge(start, target));

        List<ResourceType> resources = List.of(
            ResourceType.BRICK,
            ResourceType.LUMBER,
            ResourceType.WOOL,
            ResourceType.GRAIN
        );

        for (ResourceType type : resources) {
            bank.giveResource(type, 1);
            alice.addResource(type, 1);
        }

        expect(board.getVertices())
            .andStubReturn(List.of(start));

        expect(board.getAdjacentVertices(start))
            .andStubReturn(List.of());

        expect(board.getAdjacentVertices(target))
            .andStubReturn(List.of());

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class,
            () -> game.buildSettlement(target));

        assertFalse(game.legalSettlements().contains(target));

        assertEquals(0, alice.getSettlementCount());
        assertEquals(0, alice.getVictoryPoints());
        assertEquals(1, alice.getRoadCount());

        for (ResourceType type : resources) {
            assertEquals(1, alice.getResourceCount(type));
            assertEquals(18, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC106
    @Test
    public void buildSettlement_gameNotStarted_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex start = vertex(0);
        Vertex target = vertex(1);

        alice.addRoad(new Edge(start, target));

        List<ResourceType> resources = List.of(
            ResourceType.BRICK,
            ResourceType.LUMBER,
            ResourceType.WOOL,
            ResourceType.GRAIN
        );

        for (ResourceType type : resources) {
            bank.giveResource(type, 1);
            alice.addResource(type, 1);
        }

        expect(board.getVertices())
            .andStubReturn(List.of(start, target));

        expect(board.getAdjacentVertices(start))
            .andStubReturn(List.of(target));

        expect(board.getAdjacentVertices(target))
            .andStubReturn(List.of(start));

        replay(board);

        Game game = new Game(
            List.of(alice, bob, cara), board, bank);

        assertEquals(GamePhase.NOT_STARTED, game.getPhase());

        assertThrows(IllegalStateException.class,
            () -> game.buildSettlement(target));

        assertEquals(GamePhase.NOT_STARTED, game.getPhase());

        assertEquals(0, alice.getSettlementCount());
        assertEquals(0, alice.getVictoryPoints());
        assertEquals(1, alice.getRoadCount());

        assertFalse(alice.getSettlementLocations().contains(target));

        for (ResourceType type : resources) {
            assertEquals(1, alice.getResourceCount(type));
            assertEquals(18, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC107
    @Test
    public void buildSettlement_gameInSetup_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex start = vertex(0);
        Vertex target = vertex(1);

        alice.addRoad(new Edge(start, target));

        List<ResourceType> resources = List.of(
            ResourceType.BRICK,
            ResourceType.LUMBER,
            ResourceType.WOOL,
            ResourceType.GRAIN
        );

        for (ResourceType type : resources) {
            bank.giveResource(type, 1);
            alice.addResource(type, 1);
        }

        expect(board.getVertices())
            .andStubReturn(List.of(start, target));

        expect(board.getAdjacentVertices(start))
            .andStubReturn(List.of(target));

        expect(board.getAdjacentVertices(target))
            .andStubReturn(List.of(start));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        assertEquals(GamePhase.SETUP, game.getPhase());

        assertThrows(IllegalStateException.class,
            () -> game.buildSettlement(target));

        assertEquals(GamePhase.SETUP, game.getPhase());
        assertEquals(alice, game.getSetupPlayer());

        assertEquals(0, alice.getSettlementCount());
        assertEquals(0, alice.getVictoryPoints());
        assertEquals(1, alice.getRoadCount());

        assertFalse(alice.getSettlementLocations().contains(target));

        for (ResourceType type : resources) {
            assertEquals(1, alice.getResourceCount(type));
            assertEquals(18, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC108
    @Test
    public void buildSettlement_gameFinished_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex start = vertex(0);
        Vertex target = vertex(1);

        alice.addRoad(new Edge(start, target));
        alice.addVictoryPoints(10);

        List<ResourceType> resources = List.of(
            ResourceType.BRICK,
            ResourceType.LUMBER,
            ResourceType.WOOL,
            ResourceType.GRAIN
        );

        for (ResourceType type : resources) {
            bank.giveResource(type, 1);
            alice.addResource(type, 1);
        }

        expect(board.getVertices())
            .andStubReturn(List.of(start, target));

        expect(board.getAdjacentVertices(start))
            .andStubReturn(List.of(target));

        expect(board.getAdjacentVertices(target))
            .andStubReturn(List.of(start));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertTrue(game.legalSettlements().contains(target));

        game.endGame(alice);

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(alice, game.getWinner());

        assertThrows(IllegalStateException.class,
            () -> game.buildSettlement(target));

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(alice, game.getWinner());

        assertEquals(0, alice.getSettlementCount());
        assertEquals(10, alice.getVictoryPoints());
        assertEquals(1, alice.getRoadCount());

        assertFalse(alice.getSettlementLocations().contains(target));

        for (ResourceType type : resources) {
            assertEquals(1, alice.getResourceCount(type));
            assertEquals(18, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC109
    @Test
    public void buildRoad_gameNotStarted_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Edge target = new Edge(site, vertex(1));

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);

        expect(board.getEdges())
            .andStubReturn(List.of(target));

        replay(board);

        Game game = new Game(
            List.of(alice, bob, cara), board, bank);

        assertEquals(GamePhase.NOT_STARTED, game.getPhase());

        assertThrows(IllegalStateException.class,
            () -> game.buildRoad(target));

        assertEquals(GamePhase.NOT_STARTED, game.getPhase());

        assertEquals(0, alice.getRoadCount());
        assertEquals(1, alice.getSettlementCount());
        assertEquals(1, alice.getVictoryPoints());

        assertFalse(alice.getRoadLocations().contains(target));

        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }

    // TC110
    @Test
    public void buildRoad_gameInSetup_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Edge target = new Edge(site, vertex(1));

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);

        expect(board.getEdges())
            .andStubReturn(List.of(target));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        assertEquals(GamePhase.SETUP, game.getPhase());

        assertThrows(IllegalStateException.class,
            () -> game.buildRoad(target));

        assertEquals(GamePhase.SETUP, game.getPhase());
        assertEquals(alice, game.getSetupPlayer());

        assertEquals(0, alice.getRoadCount());
        assertEquals(1, alice.getSettlementCount());
        assertEquals(1, alice.getVictoryPoints());

        assertFalse(alice.getRoadLocations().contains(target));

        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }

    // TC111
    @Test
    public void buildRoad_gameFinished_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Edge target = new Edge(site, vertex(1));

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(10);

        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);

        expect(board.getEdges())
            .andStubReturn(List.of(target));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertTrue(game.legalRoads().contains(target));

        game.endGame(alice);

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(alice, game.getWinner());

        assertThrows(IllegalStateException.class,
            () -> game.buildRoad(target));

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(alice, game.getWinner());

        assertEquals(0, alice.getRoadCount());
        assertEquals(1, alice.getSettlementCount());
        assertEquals(10, alice.getVictoryPoints());

        assertFalse(alice.getRoadLocations().contains(target));

        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }
}