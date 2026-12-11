package domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.easymock.EasyMock.*;

import static domain.GameTestFixtures.completeSetupForTest;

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

    // TC39
    @Test
    public void completeSetup_allPlacementsFinished_changesPhaseToPlaying() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        List<Player> players = List.of(alice, bob, cara);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        List<Vertex> sites = List.of(
            vertex(0), vertex(2), vertex(4),
            vertex(6), vertex(8), vertex(10));

        List<Edge> roads = new ArrayList<>();

        for (int i = 0; i < sites.size(); i++) {
            roads.add(new Edge(sites.get(i), vertex(20 + i)));
        }

        expect(board.getVertices()).andStubReturn(sites);
        expect(board.getEdges()).andStubReturn(roads);

        expect(board.getAdjacentVertices(isA(Vertex.class)))
            .andStubReturn(List.of());

        expect(board.getHexesAt(isA(Vertex.class)))
            .andStubReturn(List.of());

        for (Player player : players) {
            stubSetupPlayer(player);
        }

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(players, board, bank);

        assertTrue(game.legalSetupRoads().isEmpty());

        IllegalArgumentException offBoard = assertThrows(
            IllegalArgumentException.class,
            () -> game.placeSettlement(vertex(99)));
        assertEquals(
            "Error: Vertex does not belong to this board",
            offBoard.getMessage());

        for (int i = 0; i < 6; i++) {
            game.placeSettlement(sites.get(i));
            game.placeRoad(roads.get(i));
        }

        assertTrue(game.isSetupFinished());

        game.completeSetup();

        assertFalse(game.isSetupFinished());

        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertSame(alice, game.getCurrentPlayer());

        verify(alice, bob, cara, board, bank);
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

    // TC115
    @Test
    public void placeSettlement_setupFinished_throwsAndLeavesStateUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        List<Player> players = List.of(alice, bob, cara);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        List<Vertex> sites = List.of(
            vertex(0), vertex(2), vertex(4),
            vertex(6), vertex(8), vertex(10),
            vertex(12));

        List<Edge> roads = new ArrayList<>();

        for (int i = 0; i < sites.size(); i++) {
            roads.add(new Edge(sites.get(i), vertex(20 + i)));
        }

        expect(board.getVertices()).andStubReturn(sites);
        expect(board.getEdges()).andStubReturn(roads);

        expect(board.getAdjacentVertices(isA(Vertex.class)))
            .andStubReturn(List.of());

        expect(board.getHexesAt(isA(Vertex.class)))
            .andStubReturn(List.of());

        for (Player player : players) {
            stubSetupPlayer(player);
        }

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(players, board, bank);

        for (int i = 0; i < 6; i++) {
            game.placeSettlement(sites.get(i));
            game.placeRoad(roads.get(i));
        }

        assertTrue(game.isSetupFinished());

        assertThrows(IllegalStateException.class,
            () -> game.placeSettlement(sites.get(6)));

        assertTrue(game.isSetupFinished());
        assertEquals(GamePhase.SETUP, game.getPhase());

        for (Player player : players) {
            assertEquals(2, player.getSettlementCount());
            assertEquals(2, player.getRoadCount());
            assertEquals(2, player.getVictoryPoints());
        }

        verify(alice, bob, cara, board, bank);
    }

    // TC116
    @Test
    public void completeSetup_placementsIncomplete_throwsAndLeavesPhaseUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        assertFalse(game.isSetupFinished());

        assertThrows(IllegalStateException.class,
            game::completeSetup);

        assertEquals(GamePhase.SETUP, game.getPhase());
        assertFalse(game.isSetupFinished());
        assertThrows(IllegalStateException.class, game::getCurrentPlayer);
        assertSame(alice, game.getSetupPlayer());

        verify(alice, bob, cara, board, bank);
    }

    // TC117
    @Test
    public void placeRoad_outsideSetup_throwsAndLeavesStateUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Edge road = new Edge(vertex(0), vertex(1));

        replay(alice, bob, cara, board, bank);

        Game game = new Game(
            List.of(alice, bob, cara), board, bank);

        assertThrows(IllegalStateException.class,
            () -> game.placeRoad(road));

        assertEquals(GamePhase.NOT_STARTED, game.getPhase());

        game.startGame();
        completeSetupForTest(game);

        assertThrows(IllegalStateException.class,
            () -> game.placeRoad(road));

        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertSame(alice, game.getCurrentPlayer());

        game.endGame(alice);

        assertThrows(IllegalStateException.class,
            () -> game.placeRoad(road));

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertSame(alice, game.getWinner());

        verify(alice, bob, cara, board, bank);
    }

    // TC118
    @Test
    public void legalSetupRoads_edgeAlreadyOccupied_excludesOccupiedEdge() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex site = vertex(0);

        Edge occupiedRoad = new Edge(site, vertex(1));
        Edge availableRoad = new Edge(site, vertex(2));

        expect(board.getVertices())
            .andStubReturn(List.of(site));

        expect(board.getAdjacentVertices(site))
            .andStubReturn(List.of());

        expect(board.getEdges())
            .andStubReturn(List.of(occupiedRoad, availableRoad));

        stubSetupPlayer(alice);
        stubSetupPlayer(cara);

        expect(bob.getSettlementLocations())
            .andStubReturn(List.of());

        expect(bob.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(bob);

        expect(bob.getRoadLocations())
            .andStubReturn(List.of(occupiedRoad));

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        game.placeSettlement(site);

        assertEquals(List.of(availableRoad), game.legalSetupRoads());

        verify(alice, bob, cara, board, bank);
    }

    // TC119
    @Test
    public void legalSetupSettlements_awaitingRoad_returnsEmptyList() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        List<Player> players = List.of(alice, bob, cara);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex first = vertex(0);
        Vertex second = vertex(4);
        Edge road = new Edge(first, vertex(1));

        expect(board.getVertices())
            .andStubReturn(List.of(first, second));

        expect(board.getAdjacentVertices(isA(Vertex.class)))
            .andStubReturn(List.of());

        expect(board.getEdges())
            .andStubReturn(List.of(road));

        for (Player player : players) {
            stubSetupPlayer(player);
        }

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(players, board, bank);

        assertEquals(List.of(first, second),
            game.legalSetupSettlements());

        game.placeSettlement(first);

        assertTrue(game.legalSetupSettlements().isEmpty());
        assertEquals(List.of(road), game.legalSetupRoads());

        game.placeRoad(road);

        assertSame(bob, game.getSetupPlayer());

        assertEquals(List.of(second),
            game.legalSetupSettlements());

        verify(alice, bob, cara, board, bank);
    }

    // TC120
    @Test
    public void legalSetupPlacements_setupFinished_returnsEmptyLists() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        List<Player> players = List.of(alice, bob, cara);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        List<Vertex> sites = List.of(
            vertex(0), vertex(2), vertex(4),
            vertex(6), vertex(8), vertex(10),
            vertex(12));

        List<Edge> roads = new ArrayList<>();

        for (int i = 0; i < sites.size(); i++) {
            roads.add(new Edge(sites.get(i), vertex(20 + i)));
        }

        expect(board.getVertices()).andStubReturn(sites);
        expect(board.getEdges()).andStubReturn(roads);

        expect(board.getAdjacentVertices(isA(Vertex.class)))
            .andStubReturn(List.of());

        expect(board.getHexesAt(isA(Vertex.class)))
            .andStubReturn(List.of());

        for (Player player : players) {
            stubSetupPlayer(player);
        }

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(players, board, bank);

        for (int i = 0; i < 6; i++) {
            game.placeSettlement(sites.get(i));
            game.placeRoad(roads.get(i));
        }

        assertTrue(game.isSetupFinished());

        assertTrue(game.legalSetupSettlements().isEmpty());
        assertTrue(game.legalSetupRoads().isEmpty());

        game.completeSetup();

        assertTrue(game.legalSetupSettlements().isEmpty());
        assertTrue(game.legalSetupRoads().isEmpty());

        verify(alice, bob, cara, board, bank);
    }

    // TC121
    @Test
    public void setup_fourPlayers_completesSetupAndEntersPlaying() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Player dan = new Player("Dan", PlayerColor.WHITE);

        List<Player> players = List.of(alice, bob, cara, dan);

        Game game = new Game(players, new Random(42));
        game.startGame();

        List<Player> expectedOrder = List.of(
            alice, bob, cara, dan,
            dan, cara, bob, alice);

        Map<Player, Vertex> secondSettlements = new HashMap<>();

        for (Player player : expectedOrder) {
            assertFalse(game.isSetupFinished());
            assertSame(player, game.getSetupPlayer());

            Vertex settlement = game.legalSetupSettlements().get(0);
            game.placeSettlement(settlement);

            if (player.getSettlementCount() == 2) {
                secondSettlements.put(player, settlement);
            }

            Edge road = game.legalSetupRoads().get(0);
            game.placeRoad(road);
        }

        assertTrue(game.isSetupFinished());

        for (Player player : players) {
            assertEquals(2, player.getSettlementCount());
            assertEquals(2, player.getRoadCount());
            assertEquals(0, player.getCityCount());
            assertEquals(2, player.getVictoryPoints());

            assertStartingResources(
                game, player, secondSettlements.get(player));
        }

        assertBankResources(game, players);

        game.completeSetup();

        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertSame(alice, game.getCurrentPlayer());
    }

    private static void assertStartingResources(
        Game game, Player player, Vertex second) {

        for (ResourceType type : ResourceType.values()) {
            int expected = 0;

            for (Hex hex : game.getBoard().getHexesAt(second)) {
                if (producesResource(hex, type)) {
                    expected++;
                }
            }

            assertEquals(expected, player.getResourceCount(type));
        }
    }

    private static boolean producesResource(Hex hex, ResourceType type) {
        TerrainType terrain = hex.getTerrainType();

        switch (type) {
            case LUMBER:
                return terrain == TerrainType.FORESTS;
            case BRICK:
                return terrain == TerrainType.HILLS;
            case ORE:
                return terrain == TerrainType.MOUNTAINS;
            case GRAIN:
                return terrain == TerrainType.FIELDS;
            case WOOL:
                return terrain == TerrainType.PASTURES;
            default:
                return false;
        }
    }

    private static void assertBankResources(Game game, List<Player> players) {
        for (ResourceType type : ResourceType.values()) {
            int total = game.getBank().getResourceCount(type);

            for (Player player : players) {
                total += player.getResourceCount(type);
            }

            assertEquals(Bank.RESOURCE_SUPPLY, total);
        }
    }

    private static void stubSetupPlayer(Player player) {
        List<Vertex> settlements = new ArrayList<>();
        List<Edge> roads = new ArrayList<>();
        int[] points = new int[1];

        expect(player.getSettlementLocations())
            .andStubReturn(settlements);

        expect(player.getRoadLocations())
            .andStubReturn(roads);

        expect(player.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(player);

        expect(player.getSettlementCount())
            .andStubAnswer(settlements::size);

        expect(player.getRoadCount())
            .andStubAnswer(roads::size);

        expect(player.getVictoryPoints())
            .andStubAnswer(() -> points[0]);

        player.addIntersection(
            isA(Vertex.class), eq(Building.SETTLEMENT));

        expectLastCall().andStubAnswer(() -> {
            settlements.add((Vertex) getCurrentArguments()[0]);
            return null;
        });

        player.addRoad(isA(Edge.class));

        expectLastCall().andStubAnswer(() -> {
            roads.add((Edge) getCurrentArguments()[0]);
            return null;
        });

        player.addVictoryPoints(anyInt());

        expectLastCall().andStubAnswer(() -> {
            points[0] += (Integer) getCurrentArguments()[0];
            return null;
        });
    }
}