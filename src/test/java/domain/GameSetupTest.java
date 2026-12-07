package domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.easymock.EasyMock.*;

public class GameSetupTest {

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

    // TC112
    @Test
    public void placeSettlement_awaitingRoad_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex first = vertex(0);
        Vertex second = vertex(4);
        Edge road = new Edge(first, vertex(1));

        expect(board.getVertices())
            .andStubReturn(List.of(first, second));

        expect(board.getAdjacentVertices(first))
            .andStubReturn(List.of());

        expect(board.getAdjacentVertices(second))
            .andStubReturn(List.of());

        expect(board.getEdges())
            .andStubReturn(List.of(road));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        game.placeSettlement(first);

        assertEquals(1, alice.getSettlementCount());
        assertEquals(1, alice.getVictoryPoints());

        assertThrows(IllegalStateException.class,
            () -> game.placeSettlement(second));

        assertEquals(GamePhase.SETUP, game.getPhase());
        assertSame(alice, game.getSetupPlayer());

        assertEquals(1, alice.getSettlementCount());
        assertEquals(0, alice.getRoadCount());
        assertEquals(1, alice.getVictoryPoints());

        assertTrue(alice.getSettlementLocations().contains(first));
        assertFalse(alice.getSettlementLocations().contains(second));

        assertEquals(List.of(road), game.legalSetupRoads());

        for (ResourceType type : ResourceType.values()) {
            assertEquals(0, alice.getResourceCount(type));
            assertEquals(19, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC113
    @Test
    public void placeRoad_edgeOutsideBoard_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Edge legalRoad = new Edge(site, vertex(1));
        Edge illegalRoad = new Edge(site, vertex(2));

        expect(board.getVertices())
            .andStubReturn(List.of(site));

        expect(board.getAdjacentVertices(site))
            .andStubReturn(List.of());

        expect(board.getEdges())
            .andStubReturn(List.of(legalRoad));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        game.placeSettlement(site);

        assertEquals(List.of(legalRoad), game.legalSetupRoads());

        assertThrows(IllegalArgumentException.class,
            () -> game.placeRoad(illegalRoad));

        assertEquals(GamePhase.SETUP, game.getPhase());
        assertSame(alice, game.getSetupPlayer());

        assertEquals(1, alice.getSettlementCount());
        assertEquals(0, alice.getRoadCount());
        assertEquals(1, alice.getVictoryPoints());

        assertFalse(alice.getRoadLocations().contains(illegalRoad));
        assertEquals(List.of(legalRoad), game.legalSetupRoads());

        for (ResourceType type : ResourceType.values()) {
            assertEquals(0, alice.getResourceCount(type));
            assertEquals(19, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC114
    @Test
    public void placeRoad_edgeAlreadyOccupied_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Edge occupiedRoad = new Edge(site, vertex(1));

        bob.addRoad(occupiedRoad);

        expect(board.getVertices())
            .andStubReturn(List.of(site));

        expect(board.getAdjacentVertices(site))
            .andStubReturn(List.of());

        expect(board.getEdges())
            .andStubReturn(List.of(occupiedRoad));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        game.placeSettlement(site);

        assertThrows(IllegalArgumentException.class,
            () -> game.placeRoad(occupiedRoad));

        assertEquals(GamePhase.SETUP, game.getPhase());
        assertSame(alice, game.getSetupPlayer());

        assertEquals(1, alice.getSettlementCount());
        assertEquals(1, alice.getVictoryPoints());
        assertEquals(0, alice.getRoadCount());

        assertEquals(1, bob.getRoadCount());
        assertEquals(List.of(occupiedRoad), bob.getRoadLocations());

        verify(board);
    }
}