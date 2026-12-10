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

public class GameTest {

    // Helper method to create mock Player objects
    private List<Player> createPlayers(int count) {
        List<Player> players = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            players.add(mock(Player.class));
        }

        return players;
    }

    private Game createGame(int count) {
        return new Game(createPlayers(count));
    }

    private Game createPlayingGame(List<Player> players) {
        Game game = new Game(players);
        game.startGame();
        completeSetupForTest(game);
        return game;
    }

    // TC1
    @Test
    public void constructor_nullPlayers_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new Game(null));
    }

    // TC2
    @Test
    public void constructor_onePlayer_throwsIllegalArgumentException() {
        List<Player> players = createPlayers(1);

        assertThrows(IllegalArgumentException.class,
                () -> new Game(players));
    }

    // TC3
    @Test
    public void constructor_twoPlayers_createsGame() {
        List<Player> players = createPlayers(3);

        Game game = new Game(players);

        assertNotNull(game);
    }

    // TC4
    @Test
    public void constructor_threePlayers_createsGame() {
        List<Player> players = createPlayers(3);

        Game game = new Game(players);

        assertNotNull(game);
    }

    // TC5
    @Test
    public void constructor_fourPlayers_createsGame() {
        List<Player> players = createPlayers(4);

        Game game = new Game(players);

        assertNotNull(game);
    }

    // TC6
    @Test
    public void constructor_fivePlayers_throwsIllegalArgumentException() {
        List<Player> players = createPlayers(5);

        assertThrows(IllegalArgumentException.class,
                () -> new Game(players));
    }

    // TC7
    @Test
    public void startGame_notStarted_changesPhaseToSetup() {
        Game game = createGame(3);

        game.startGame();

        assertEquals(GamePhase.SETUP, game.getPhase());
    }

    // TC8
    @Test
    public void startGame_assignsFirstPlayerAsCurrentPlayer() {
        List<Player> players = createPlayers(3);
        Game game = new Game(players);

        game.startGame();
        completeSetupForTest(game);
        assertSame(players.get(0), game.getCurrentPlayer());
    }

    // TC9
    @Test
    public void startGame_alreadyInSetup_throwsIllegalStateException() {
        Game game = createGame(3);
        game.startGame();

        assertThrows(IllegalStateException.class,
                game::startGame);
    }

    // TC10
    @Test
    public void startGame_alreadyPlaying_throwsIllegalStateException() {
        Game game = createPlayingGame(createPlayers(3));

        assertThrows(IllegalStateException.class,
                game::startGame);
    }

    // TC11
    @Test
    public void startGame_alreadyFinished_throwsIllegalStateException() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);
        game.endGame(players.get(0));

        assertThrows(IllegalStateException.class,
                game::startGame);
    }

    // TC12
    @Test
    public void getPhase_newGame_returnsNotStarted() {
        Game game = createGame(3);

        assertEquals(GamePhase.NOT_STARTED, game.getPhase());
    }

    // TC13
    @Test
    public void getPhase_afterStartGame_returnsSetup() {
        Game game = createGame(3);
        game.startGame();

        assertEquals(GamePhase.SETUP, game.getPhase());
    }

    // TC14
    @Test
    public void getPhase_afterCompletingSetup_returnsPlaying() {
        Game game = createGame(3);
        game.startGame();

        completeSetupForTest(game);

        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    // TC15
    @Test
    public void getPhase_afterEndingGame_returnsFinished() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);

        game.endGame(players.get(0));

        assertEquals(GamePhase.FINISHED, game.getPhase());
    }

    // TC16
    @Test
    public void getCurrentPlayer_gameNotStarted_returnsNull() {
        Game game = createGame(3);

        assertNull(game.getCurrentPlayer());
    }

    // TC17
    @Test
    public void getCurrentPlayer_gameStarted_returnsFirstPlayer() {
        List<Player> players = createPlayers(3);
        Game game = new Game(players);

        game.startGame();
        completeSetupForTest(game);
        assertSame(players.get(0), game.getCurrentPlayer());
    }

    // TC18
    @Test
    public void getCurrentPlayer_firstPlayersTurn_returnsFirstPlayer() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);
    
        assertSame(players.get(0), game.getCurrentPlayer());
    }

    // TC19
    @Test
    public void getCurrentPlayer_lastPlayersTurn_returnsLastPlayer() {
        List<Player> players = createPlayers(4);
        Game game = createPlayingGame(players);

        game.advanceTurn();
        game.advanceTurn();
        game.advanceTurn();

        assertSame(players.get(3), game.getCurrentPlayer());
    }

    // TC20
    @Test
    public void advanceTurn_gameNotStarted_throwsIllegalStateException() {
        Game game = createGame(3);

        assertThrows(IllegalStateException.class,
                game::advanceTurn);
    }

    // TC21
    @Test
    public void advanceTurn_gameInSetup_throwsIllegalStateException() {
        Game game = createGame(3);
        game.startGame();

        assertThrows(IllegalStateException.class,
                game::advanceTurn);
    }

    // TC22
    @Test
    public void advanceTurn_twoPlayers_firstPlayerAdvancesToSecond() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);

        game.advanceTurn();

        assertSame(players.get(1), game.getCurrentPlayer());
    }

    // TC23
    @Test
    public void advanceTurn_threePlayers_lastPlayerWrapsToFirst() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);

        game.advanceTurn();
        game.advanceTurn();

        assertSame(players.get(2), game.getCurrentPlayer());

        game.advanceTurn();

        assertSame(players.get(0), game.getCurrentPlayer());
    }

    // TC24
    @Test
    public void advanceTurn_threePlayers_firstPlayerAdvancesToSecond() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);

        game.advanceTurn();

        assertSame(players.get(1), game.getCurrentPlayer());
    }

    // TC25
    @Test
    public void advanceTurn_fourPlayers_secondPlayerAdvancesToThird() {
        List<Player> players = createPlayers(4);
        Game game = createPlayingGame(players);

        game.advanceTurn();
        game.advanceTurn();

        assertSame(players.get(2), game.getCurrentPlayer());
    }

    // TC26
    @Test
    public void advanceTurn_fourPlayers_lastPlayerWrapsToFirst() {
        List<Player> players = createPlayers(4);
        Game game = createPlayingGame(players);

        game.advanceTurn();
        game.advanceTurn();
        game.advanceTurn();
        game.advanceTurn();

        assertSame(players.get(0), game.getCurrentPlayer());
    }

    // TC27
    @Test
    public void advanceTurn_gameFinished_throwsIllegalStateException() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);
        game.endGame(players.get(0));

        assertThrows(IllegalStateException.class,
                game::advanceTurn);
    }

    // TC28
    @Test
    public void endGame_nullWinner_throwsNullPointerException() {
        Game game = createPlayingGame(createPlayers(3));

        assertThrows(NullPointerException.class,
                () -> game.endGame(null));
    }

    // TC29
    @Test
    public void endGame_validWinner_changesPhaseAndRecordsWinner() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);

        game.endGame(players.get(0));

        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertSame(players.get(0), game.getWinner());
    }

    // TC30
    @Test
    public void endGame_externalWinner_throwsIllegalArgumentException() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);
        Player externalPlayer = mock(Player.class);

        assertThrows(IllegalArgumentException.class,
                () -> game.endGame(externalPlayer));
    }

    // TC31
    @Test
    public void endGame_gameNotStarted_throwsIllegalStateException() {
        List<Player> players = createPlayers(3);
        Game game = new Game(players);

        assertThrows(IllegalStateException.class,
                () -> game.endGame(players.get(0)));
    }

    // TC32
    @Test
    public void endGame_gameInSetup_throwsIllegalStateException() {
        List<Player> players = createPlayers(3);
        Game game = new Game(players);
        game.startGame();

        assertThrows(IllegalStateException.class,
                () -> game.endGame(players.get(0)));
    }

    // TC33
    @Test
    public void endGame_gameAlreadyFinished_throwsIllegalStateException() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);
        game.endGame(players.get(0));

        assertThrows(IllegalStateException.class,
                () -> game.endGame(players.get(1)));
    }

    // TC34
    @Test
    public void getWinner_gameNotStarted_returnsNull() {
        Game game = createGame(3);

        assertNull(game.getWinner());
    }

    // TC35
    @Test
    public void getWinner_gameInProgress_returnsNull() {
        Game game = createPlayingGame(createPlayers(3));

        assertNull(game.getWinner());
    }

    // TC36
    @Test
    public void getWinner_firstPlayerWins_returnsFirstPlayer() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);

        game.endGame(players.get(0));

        assertSame(players.get(0), game.getWinner());
    }

    // TC37
    @Test
    public void getWinner_lastPlayerWins_returnsLastPlayer() {
        List<Player> players = createPlayers(4);
        Game game = createPlayingGame(players);

        game.endGame(players.get(3));

        assertSame(players.get(3), game.getWinner());
    }

    // TC38
    @Test
    public void completeSetup_beforeStart_throwsIllegalStateException() {
        Game game = createGame(3);

        assertThrows(IllegalStateException.class, () -> completeSetupForTest(game));
        assertEquals(GamePhase.NOT_STARTED, game.getPhase());
    }

    // TC40
    @Test
    public void completeSetup_duringPlaying_throwsIllegalStateException() {
        Game game = createPlayingGame(createPlayers(3));

        assertThrows(IllegalStateException.class, () -> completeSetupForTest(game));
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    // TC41
    @Test
    public void completeSetup_afterFinished_throwsIllegalStateException() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);

        game.endGame(players.get(0));

        assertThrows(IllegalStateException.class, () -> completeSetupForTest(game));
        assertEquals(GamePhase.FINISHED, game.getPhase());
    }

    // TC42
    @Test
    public void placeSettlement_beforeStart_throwsIllegalStateException() {
        List<Player> players = createPlayers(3);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex vertex = vertex(0);
        replay(board, bank);
        Game game = new Game(players, board, bank);

        assertThrows(IllegalStateException.class, () -> game.placeSettlement(vertex));
        verify(board, bank);
    }

    // TC43
    @Test
    public void placeSettlement_nullVertex_throwsIllegalArgumentException() {
        List<Player> players = createPlayers(3);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        replay(board, bank);
        Game game = startedGame(players, board, bank);

        assertThrows(IllegalArgumentException.class, () -> game.placeSettlement(null));
        verify(board, bank);
    }

    // TC44
    @Test
    public void placeRoad_beforeSettlement_throwsIllegalStateException() {
        List<Player> players = createPlayers(3);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Edge edge = touching(vertex(0));
        replay(board, bank);
        Game game = startedGame(players, board, bank);

        assertThrows(IllegalStateException.class, () -> game.placeRoad(edge));
        verify(board, bank);
    }

     // TC45
    @Test
    public void placeSettlement_adjacentToSettlement_throwsIllegalArgumentException() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex site = vertex(0);
        Vertex blocked = vertex(1);
        Edge road = touching(site);
        List<Vertex> owned = new ArrayList<>();
        expect(board.getVertices()).andStubReturn(List.of(site, blocked));
        expect(board.getAdjacentVertices(site)).andStubReturn(List.of(blocked));
        expect(board.getAdjacentVertices(blocked)).andStubReturn(List.of(site));
        expect(board.getEdges()).andStubReturn(List.of(road));
        stubLocations(alice, owned);
        stubLocations(bob, List.of());
        stubLocations(cara, List.of());
        expect(bob.getSettlementCount()).andStubReturn(0);
        recordSettlement(alice, site, owned);
        alice.addRoad(road);
        expect(alice.getRoadLocations())
            .andStubReturn(List.of());

        expect(bob.getRoadLocations())
            .andStubReturn(List.of());

        expect(cara.getRoadLocations())
            .andStubReturn(List.of());
        replay(alice, bob, cara, board, bank);

        Game game = startedGame(List.of(alice, bob, cara), board, bank);
        game.placeSettlement(game.legalSetupSettlements().get(0));
        game.placeRoad(game.legalSetupRoads().get(0));

        assertThrows(IllegalArgumentException.class, () -> game.placeSettlement(blocked));
        assertEquals(0, game.getSetupPlayer().getSettlementCount());
        verify(alice, bob, cara, board, bank);
    }

    // TC46
    @Test
    public void placeRoad_notTouchingNewSettlement_throwsIllegalArgumentException() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex site = vertex(0);
        Edge road = touching(site);
        Edge rejected = new Edge(vertex(2), vertex(3));
        stubBoard(board, List.of(site), List.of(road, rejected), List.of());
        stubLocations(alice, List.of());
        stubLocations(bob, List.of());
        stubLocations(cara, List.of());
        expect(alice.getRoadCount()).andStubReturn(0);
        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);
        expect(alice.getRoadLocations())
            .andStubReturn(List.of());

        expect(bob.getRoadLocations())
            .andStubReturn(List.of());

        expect(cara.getRoadLocations())
            .andStubReturn(List.of());
        replay(alice, bob, cara, board, bank);

        Game game = startedGame(List.of(alice, bob, cara), board, bank);
        game.placeSettlement(game.legalSetupSettlements().get(0));
        Edge illegal = null;
        for (Edge edge : game.getBoard().getEdges()) {
            if (!game.legalSetupRoads().contains(edge)) {
                illegal = edge;
                break;
            }
        }

        Edge chosen = illegal;
        assertThrows(IllegalArgumentException.class, () -> game.placeRoad(chosen));
        assertEquals(0, game.getSetupPlayer().getRoadCount());
        verify(alice, bob, cara, board, bank);
    }

    // TC47
    @Test
    public void setup_secondSettlementPaysItsHexesAndReversesTurnOrder() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        List<Player> players = List.of(alice, bob, cara);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        List<Vertex> sites = List.of(
            vertex(0), vertex(2), vertex(4), vertex(6));

        List<Edge> roads = setupRoads(sites);

        Hex forest = hex(TerrainType.FORESTS, 6);
        Hex desert = hex(TerrainType.DESERTS, 0);

        stubBoard(board, sites, roads, List.of(forest, desert));

        stubHand(alice, ResourceType.LUMBER);
        stubHand(bob, ResourceType.LUMBER);
        int[] hand = stubHand(cara, ResourceType.LUMBER);

        stubSetupPlacements(alice,
            List.of(sites.get(0)),
            List.of(roads.get(0)));

        stubSetupPlacements(bob,
            List.of(sites.get(1)),
            List.of(roads.get(1)));

        stubSetupPlacements(cara,
            List.of(sites.get(2), sites.get(3)),
            List.of(roads.get(2)));

        bank.giveResource(ResourceType.LUMBER, 1);
        expectPayout(cara, ResourceType.LUMBER, hand);

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(players, board, bank);

        for (Player player : players) {
            assertSame(player, game.getSetupPlayer());

            int before = total(player);

            game.placeSettlement(game.legalSetupSettlements().get(0));
            game.placeRoad(game.legalSetupRoads().get(0));

            assertEquals(before, total(player));
            assertEquals(1, player.getVictoryPoints());
        }

        assertSame(cara, game.getSetupPlayer());

        Vertex second = producingSite(game);
        int expected = nonDesert(game, second);
        int before = total(cara);

        game.placeSettlement(second);

        assertTrue(expected > 0);
        assertEquals(before + expected, total(cara));
        assertEquals(2, cara.getVictoryPoints());

        verify(alice, bob, cara, board, bank);
    }

    // TC48
    @Test
    public void setup_eachPlayerEndsWithTwoSettlementsTwoRoadsAndTwoPoints() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        List<Player> players = List.of(alice, bob, cara);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        List<Vertex> sites = List.of(
            vertex(0), vertex(2), vertex(4),
            vertex(6), vertex(8), vertex(10));

        List<Edge> roads = setupRoads(sites);

        stubBoard(board, sites, roads, List.of());

        stubSetupPlacements(alice,
            List.of(sites.get(0), sites.get(5)),
            List.of(roads.get(0), roads.get(5)));

        stubSetupPlacements(bob,
            List.of(sites.get(1), sites.get(4)),
            List.of(roads.get(1), roads.get(4)));

        stubSetupPlacements(cara,
            List.of(sites.get(2), sites.get(3)),
            List.of(roads.get(2), roads.get(3)));

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(players, board, bank);

        while (!game.isSetupFinished()) {
            game.placeSettlement(game.legalSetupSettlements().get(0));
            game.placeRoad(game.legalSetupRoads().get(0));
        }

        for (Player player : players) {
            assertEquals(2, player.getSettlementCount());
            assertEquals(2, player.getRoadCount());
            assertEquals(0, player.getCityCount());
            assertEquals(2, player.getVictoryPoints());
        }

        verify(alice, bob, cara, board, bank);
    }

    // TC49
    @Test
    public void distributeResources_paysBuildingsOnTheRolledNumberAndSkipsSeven() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex vertex = vertex(0);
        Edge road = touching(vertex);
        Hex hex = hex(TerrainType.FORESTS, 8);
        Hex other = hex(TerrainType.HILLS, 5);
        List<Vertex> owned = new ArrayList<>();
        int[] hand = stubHand(alice, ResourceType.LUMBER);
        stubBoard(board, List.of(vertex), List.of(road), List.of(hex, other));
        expect(board.getHexes()).andStubReturn(List.of(hex));
        expect(board.getVerticesAt(hex)).andStubReturn(List.of(vertex));
        expect(board.getHexesProducingResource(8)).andReturn(List.of(hex));
        stubLocations(alice, owned);
        stubLocations(bob, List.of());
        stubLocations(cara, List.of());
        recordSettlement(alice, vertex, owned);
        alice.addRoad(road);
        expect(bank.hasResource(ResourceType.LUMBER, 1)).andReturn(true);
        bank.giveResource(ResourceType.LUMBER, 1);
        expectPayout(alice, ResourceType.LUMBER, hand);
        expect(alice.getRoadLocations())
            .andStubReturn(List.of());

        expect(bob.getRoadLocations())
            .andStubReturn(List.of());

        expect(cara.getRoadLocations())
            .andStubReturn(List.of());
        replay(alice, bob, cara, board, bank);

        Game game = startedGame(List.of(alice, bob, cara), board, bank);
        Hex rolled = producingHex(game);
        Vertex site = game.getBoard().getVerticesAt(rolled).get(0);
        game.placeSettlement(site);
        game.placeRoad(game.legalSetupRoads().get(0));
        completeSetupForTest(game);

        int before = total(alice);
        int roll = rolled.getNumberDisc();
        game.distributeResources(roll);
        int produced = 0;
        for (Hex touching : game.getBoard().getHexesAt(site)) {
            if (touching.producesResource(roll)) {
                produced++;
            }
        }

        assertTrue(produced >= 1);
        assertEquals(before + produced, total(alice));
        game.distributeResources(7);
        assertEquals(before + produced, total(alice));
        verify(alice, bob, cara, board, bank);
    }

    // TC50
    @Test
    public void buildRoadSettlementAndCity_spendResourcesAndScorePoints() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex site = vertex(0);
        Vertex far = vertex(3);

        Edge firstRoad = new Edge(site, vertex(1));
        Edge second = new Edge(vertex(1), vertex(2));
        Edge third = new Edge(vertex(2), far);

        List<Vertex> settlements = new ArrayList<>();
        int[] roads = new int[1];
        int[] cities = new int[1];
        int[] points = new int[1];

        List<Edge> built = new ArrayList<>();

        Map<ResourceType, Integer> hand = new HashMap<>(Map.of(
            ResourceType.BRICK, 3,
            ResourceType.LUMBER, 3,
            ResourceType.WOOL, 1,
            ResourceType.GRAIN, 3,
            ResourceType.ORE, 3
        ));

        stubBoard(board, List.of(site, vertex(1), vertex(2), far),
            List.of(firstRoad, second, third), List.of());

        expect(alice.getRoadLocations())
            .andStubAnswer(() -> List.copyOf(built));
        stubIdle(bob, cara);

        stubPieces(alice, settlements, roads, cities, points, hand);

        expectPiece(alice, site, Building.SETTLEMENT,
            settlements, cities, points);

        expectAddedRoad(alice, firstRoad, roads, built);

        expectBuiltRoad(alice, bank, second, roads, built, hand);
        expectBuiltRoad(alice, bank, third, roads, built, hand);

        expectPayment(alice, bank, ResourceType.BRICK, 1, hand);
        expectPayment(alice, bank, ResourceType.LUMBER, 1, hand);
        expectPayment(alice, bank, ResourceType.WOOL, 1, hand);
        expectPayment(alice, bank, ResourceType.GRAIN, 1, hand);

        expectPiece(alice, far, Building.SETTLEMENT,
            settlements, cities, points);

        expectPayment(alice, bank, ResourceType.ORE, 3, hand);
        expectPayment(alice, bank, ResourceType.GRAIN, 2, hand);

        expectPiece(alice, site, Building.CITY,
            settlements, cities, points);

        stubBankResources(bank, hand);

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        Vertex settlement = game.legalSetupSettlements().get(0);

        game.placeSettlement(settlement);
        game.placeRoad(game.legalSetupRoads().get(0));
        completeSetupForTest(game);

        game.buildRoad(second);
        game.buildRoad(third);
        game.buildSettlement(far);

        assertConstructionState(alice, 2, 3, 0, 2);

        game.buildCity(settlement);

        assertConstructionState(alice, 1, 3, 1, 3);
        assertEquals(0, total(alice));

        verify(alice, bob, cara, board, bank);
    }

    // TC51
    @Test
    public void buildRoad_withoutResources_throwsIllegalStateException() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex site = vertex(0);
        Edge road = touching(site);
        Edge extra = new Edge(site, vertex(1));
        int[] roads = new int[1];
        List<Edge> built = new ArrayList<>();
        stubBoard(board, List.of(site), List.of(road, extra), List.of());
        stubRoadBuilder(alice, built);
        stubIdle(bob, cara);
        expect(alice.getRoadCount()).andStubAnswer(() -> roads[0]);
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubReturn(0);
        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);
        expectAddedRoad(alice, road, roads, built);
        replay(alice, bob, cara, board, bank);

        Game game = startedGame(List.of(alice, bob, cara), board, bank);
        game.placeSettlement(game.legalSetupSettlements().get(0));
        game.placeRoad(game.legalSetupRoads().get(0));
        completeSetupForTest(game);

        assertThrows(IllegalStateException.class, () -> game.buildRoad(extra));
        assertEquals(1, alice.getRoadCount());
        verify(alice, bob, cara, board, bank);
    }

    // TC52
    @Test
    public void legalRoads_oneSettlementNoRoads_listsEdgesTouchingSettlement() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex site = vertex(0);
        Edge left = new Edge(site, vertex(1));
        Edge right = new Edge(vertex(2), site);
        Edge away = new Edge(vertex(1), vertex(2));
        stubBoard(board, List.of(), List.of(left, away, right), List.of());
        stubPlayingPieces(alice, List.of(site), List.of());
        stubPlayingPieces(bob, List.of(), List.of());
        stubPlayingPieces(cara, List.of(), List.of());
        replay(alice, bob, cara, board, bank);

        Game game = startedGame(List.of(alice, bob, cara), board, bank);
        completeSetupForTest(game);

        assertEquals(List.of(left, right), game.legalRoads());
        verify(alice, bob, cara, board, bank);
    }

    // TC53
    @Test
    public void legalRoads_edgeHasAnotherPlayersRoad_doesNotListThatEdge() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex site = vertex(0);
        Edge free = new Edge(site, vertex(1));
        Edge taken = new Edge(vertex(2), site);
        stubBoard(board, List.of(), List.of(free, taken), List.of());
        stubPlayingPieces(alice, List.of(site), List.of());
        stubPlayingPieces(bob, List.of(), List.of(taken));
        stubPlayingPieces(cara, List.of(), List.of());
        replay(alice, bob, cara, board, bank);

        Game game = startedGame(List.of(alice, bob, cara), board, bank);
        completeSetupForTest(game);

        assertEquals(List.of(free), game.legalRoads());
        verify(alice, bob, cara, board, bank);
    }

    // TC54
    @Test
    public void legalSettlements_onlyRoadEndsNextToOwnSettlement_returnsEmptyList() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex site = vertex(0);
        Vertex end = vertex(1);
        Edge road = new Edge(site, end);

        expect(board.getVertices())
            .andStubReturn(List.of(site, end));

        expect(board.getAdjacentVertices(site))
            .andStubReturn(List.of(end));

        expect(board.getAdjacentVertices(end))
            .andStubReturn(List.of(site));

        stubPlayingPieces(alice, List.of(site), List.of(road));
        stubPlayingPieces(bob, List.of(), List.of());
        stubPlayingPieces(cara, List.of(), List.of());

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertEquals(List.of(), game.legalSettlements());

        verify(alice, bob, cara, board, bank);
    }

    // TC55
    @Test
    public void legalSettlements_roadEndsTwoStepsFromSettlement_listsThatRoadEnd() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex site = vertex(0);
        Vertex middle = vertex(1);
        Vertex far = vertex(2);

        expect(board.getVertices())
            .andStubReturn(List.of(site, middle, far));

        expect(board.getAdjacentVertices(site))
            .andStubReturn(List.of(middle));

        expect(board.getAdjacentVertices(middle))
            .andStubReturn(List.of(site, far));

        expect(board.getAdjacentVertices(far))
            .andStubReturn(List.of(middle));

        stubPlayingPieces(alice, List.of(site),
            List.of(new Edge(site, middle), new Edge(middle, far)));

        stubPlayingPieces(bob, List.of(), List.of());
        stubPlayingPieces(cara, List.of(), List.of());

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertEquals(List.of(far), game.legalSettlements());

        verify(alice, bob, cara, board, bank);
    }

    // TC57
    @Test
    public void legalRoads_settlementWithOneRoad_listsEdgesAtRoadEndButNotTheRoad() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex site = vertex(0);
        Vertex middle = vertex(1);
        Vertex far = vertex(2);
        Edge road = new Edge(site, middle);
        Edge besideSite = new Edge(site, vertex(3));
        Edge extend = new Edge(middle, far);
        Edge away = new Edge(far, vertex(4));
        stubBoard(board, List.of(), List.of(road, besideSite, extend, away), List.of());
        stubPlayingPieces(alice, List.of(site), List.of(road));
        stubPlayingPieces(bob, List.of(), List.of());
        stubPlayingPieces(cara, List.of(), List.of());
        replay(alice, bob, cara, board, bank);

        Game game = startedGame(List.of(alice, bob, cara), board, bank);
        completeSetupForTest(game);

        assertEquals(List.of(besideSite, extend), game.legalRoads());
        verify(alice, bob, cara, board, bank);
    }

    // TC58
    @Test
    public void legalSettlements_roadEndHasAnotherPlayersSettlement_doesNotListThatVertex() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex site = vertex(0);
        Vertex middle = vertex(1);
        Vertex taken = vertex(2);
        Vertex free = vertex(3);

        expect(board.getVertices())
            .andStubReturn(List.of(site, middle, taken, free));

        expect(board.getAdjacentVertices(site))
            .andStubReturn(List.of(middle));

        expect(board.getAdjacentVertices(middle))
            .andStubReturn(List.of(site, taken, free));

        expect(board.getAdjacentVertices(taken))
            .andStubReturn(List.of(middle));

        expect(board.getAdjacentVertices(free))
            .andStubReturn(List.of(middle));

        stubPlayingPieces(alice, List.of(site), List.of(
            new Edge(site, middle),
            new Edge(middle, taken),
            new Edge(middle, free)));

        stubPlayingPieces(bob, List.of(taken), List.of());
        stubPlayingPieces(cara, List.of(), List.of());

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertEquals(List.of(free), game.legalSettlements());

        verify(alice, bob, cara, board, bank);
    }

    // TC59
    @Test
    public void buildSettlement_vertexNotInLegalSettlements_throwsIllegalArgumentExceptionAndPaysNothing() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex site = vertex(0);
        Vertex middle = vertex(1);

        expect(board.getVertices())
            .andStubReturn(List.of(site, middle));

        expect(board.getAdjacentVertices(site))
            .andStubReturn(List.of(middle));

        expect(board.getAdjacentVertices(middle))
            .andStubReturn(List.of(site));

        stubPlayingPieces(alice, List.of(site),
            List.of(new Edge(site, middle)));

        stubIdle(bob, cara);

        expect(alice.getSettlementCount()).andStubReturn(1);

        expect(alice.getResourceCount(isA(ResourceType.class)))
            .andStubReturn(1);

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class,
            () -> game.buildSettlement(middle));

        assertEquals(1, alice.getSettlementCount());

        for (ResourceType type : ResourceType.values()) {
            assertEquals(1, alice.getResourceCount(type));
        }

        verify(alice, bob, cara, board, bank);
    }

    // TC56
    @Test
    public void buildRoad_edgeNotInLegalRoads_throwsIllegalArgumentExceptionAndPaysNothing() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex site = vertex(0);
        Edge connected = new Edge(site, vertex(1));
        Edge away = new Edge(vertex(2), vertex(3));
        stubBoard(board, List.of(), List.of(connected, away), List.of());
        stubPlayingPieces(alice, List.of(site), List.of());
        stubPlayingPieces(bob, List.of(), List.of());
        stubPlayingPieces(cara, List.of(), List.of());
        expect(alice.getRoadCount()).andStubReturn(0);
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubReturn(1);
        replay(alice, bob, cara, board, bank);

        Game game = startedGame(List.of(alice, bob, cara), board, bank);
        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class, () -> game.buildRoad(away));
        assertEquals(0, alice.getRoadCount());
        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));
        verify(alice, bob, cara, board, bank);
    }

    // TC60
    @Test
    public void distributeResources_rolledHills_paysOneBrick() {
        assertRollPays(TerrainType.HILLS, ResourceType.BRICK);
    }

    // TC61
    @Test
    public void distributeResources_rolledMountains_paysOneOre() {
        assertRollPays(TerrainType.MOUNTAINS, ResourceType.ORE);
    }

    // TC62
    @Test
    public void distributeResources_rolledFields_paysOneGrain() {
        assertRollPays(TerrainType.FIELDS, ResourceType.GRAIN);
    }

    // TC63
    @Test
    public void distributeResources_rolledPastures_paysOneWool() {
        assertRollPays(TerrainType.PASTURES, ResourceType.WOOL);
    }

    private static void assertRollPays(TerrainType terrain, ResourceType resource) {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        Vertex site = vertex(0);
        Hex rolled = hex(terrain, 6);
        expect(board.getHexesProducingResource(6)).andReturn(List.of(rolled));
        expect(board.getVerticesAt(rolled)).andReturn(List.of(site));
        stubLocations(alice, List.of(site));
        stubLocations(bob, List.of());
        stubLocations(cara, List.of());
        expect(bank.hasResource(resource, 1)).andReturn(true);
        bank.giveResource(resource, 1);
        alice.addResource(resource, 1);
        replay(alice, bob, cara, board, bank);

        Game game = startedGame(List.of(alice, bob, cara), board, bank);
        completeSetupForTest(game);
        game.distributeResources(6);

        verify(alice, bob, cara, board, bank);
    }

    // TC64
    @Test
    public void trade_twoWoolForOneBrick_swapsHandsAndLeavesBankUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        int[] aliceWool = {2};
        int[] aliceBrick = {0};
        int[] bobWool = {0};
        int[] bobBrick = {1};
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            hand(aliceWool, aliceBrick));
        expect(bob.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            hand(bobWool, bobBrick));
        alice.removeResource(ResourceType.WOOL, 2);
        expectLastCall().andAnswer(() -> {
            aliceWool[0] = 0;
            return null;
        });
        bob.addResource(ResourceType.WOOL, 2);
        expectLastCall().andAnswer(() -> {
            bobWool[0] = 2;
            return null;
        });
        bob.removeResource(ResourceType.BRICK, 1);
        expectLastCall().andAnswer(() -> {
            bobBrick[0] = 0;
            return null;
        });
        alice.addResource(ResourceType.BRICK, 1);
        expectLastCall().andAnswer(() -> {
            aliceBrick[0] = 1;
            return null;
        });
        replay(alice, bob, cara, board, bank);

        Game game = new Game(List.of(alice, bob, cara), board, bank);
        game.trade(alice, ResourceType.WOOL, 2, bob, ResourceType.BRICK, 1);

        assertEquals(0, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(2, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(0, bob.getResourceCount(ResourceType.BRICK));
        verify(alice, bob, cara, board, bank);
    }

    // TC65
    @Test
    public void trade_giverShortOneWool_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        int[] aliceWool = {1};
        int[] aliceBrick = {0};
        int[] bobWool = {0};
        int[] bobBrick = {1};
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            hand(aliceWool, aliceBrick));
        expect(bob.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            hand(bobWool, bobBrick));
        replay(alice, bob, cara, board, bank);

        Game game = new Game(List.of(alice, bob, cara), board, bank);
        assertThrows(IllegalStateException.class,
            () -> game.trade(alice, ResourceType.WOOL, 2, bob, ResourceType.BRICK, 1));

        assertEquals(1, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));
        verify(alice, bob, cara, board, bank);
    }

    // TC66
    @Test
    public void trade_receiverHasNoBrick_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        int[] aliceWool = {2};
        int[] aliceBrick = {0};
        int[] bobWool = {0};
        int[] bobBrick = {0};
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            hand(aliceWool, aliceBrick));
        expect(bob.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            hand(bobWool, bobBrick));
        replay(alice, bob, cara, board, bank);

        Game game = new Game(List.of(alice, bob, cara), board, bank);
        assertThrows(IllegalStateException.class,
            () -> game.trade(alice, ResourceType.WOOL, 2, bob, ResourceType.BRICK, 1));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(0, bob.getResourceCount(ResourceType.BRICK));
        verify(alice, bob, cara, board, bank);
    }

    // TC67
    @Test
    public void trade_giveAmountZero_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        int[] aliceWool = {2};
        int[] aliceBrick = {0};
        int[] bobWool = {0};
        int[] bobBrick = {1};
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            hand(aliceWool, aliceBrick));
        expect(bob.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            hand(bobWool, bobBrick));
        replay(alice, bob, cara, board, bank);

        Game game = new Game(List.of(alice, bob, cara), board, bank);
        assertThrows(IllegalArgumentException.class,
            () -> game.trade(alice, ResourceType.WOOL, 0, bob, ResourceType.BRICK, 1));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));
        verify(alice, bob, cara, board, bank);
    }

    // TC68
    @Test
    public void trade_outsiderGiver_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Player dan = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        int[] aliceWool = {2};
        int[] aliceBrick = {0};
        int[] bobWool = {0};
        int[] bobBrick = {1};

        expect(alice.getResourceCount(isA(ResourceType.class)))
            .andStubAnswer(() -> hand(aliceWool, aliceBrick));

        expect(bob.getResourceCount(isA(ResourceType.class)))
            .andStubAnswer(() -> hand(bobWool, bobBrick));

        replay(alice, bob, cara, dan, board, bank);

        Game game = new Game(List.of(bob, cara, dan), board, bank);

        assertThrows(IllegalArgumentException.class,
            () -> game.trade(
                alice, ResourceType.WOOL, 2,
                bob, ResourceType.BRICK, 1));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara, dan, board, bank);
    }
    // TC69
    @Test
    public void tradeWithBank_fourLumberForOneGrain_updatesHandAndBank() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        int[] aliceLumber = {4};
        int[] aliceGrain = {0};
        int[] bankLumber = {15};
        int[] bankGrain = {1};
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            count(aliceLumber, aliceGrain));
        expect(bank.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            count(bankLumber, bankGrain));
        alice.removeResource(ResourceType.LUMBER, 4);
        expectLastCall().andAnswer(() -> {
            aliceLumber[0] = 0;
            return null;
        });
        bank.receiveResource(ResourceType.LUMBER, 4);
        expectLastCall().andAnswer(() -> {
            bankLumber[0] = 19;
            return null;
        });
        bank.giveResource(ResourceType.GRAIN, 1);
        expectLastCall().andAnswer(() -> {
            bankGrain[0] = 0;
            return null;
        });
        alice.addResource(ResourceType.GRAIN, 1);
        expectLastCall().andAnswer(() -> {
            aliceGrain[0] = 1;
            return null;
        });
        replay(alice, bob, cara, board, bank);

        Game game = new Game(List.of(alice, bob, cara), board, bank);
        game.tradeWithBank(alice, ResourceType.LUMBER, ResourceType.GRAIN);

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, alice.getResourceCount(ResourceType.GRAIN));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bank.getResourceCount(ResourceType.GRAIN));
        verify(alice, bob, cara, board, bank);
    }

    // TC70
    @Test
    public void tradeWithBank_threeLumber_throwsAndLeavesHandAndBankUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        int[] aliceLumber = {3};
        int[] aliceGrain = {0};
        int[] bankLumber = {15};
        int[] bankGrain = {1};
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            count(aliceLumber, aliceGrain));
        expect(bank.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            count(bankLumber, bankGrain));
        replay(alice, bob, cara, board, bank);

        Game game = new Game(List.of(alice, bob, cara), board, bank);
        assertThrows(IllegalStateException.class,
            () -> game.tradeWithBank(alice, ResourceType.LUMBER, ResourceType.GRAIN));

        assertEquals(3, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, alice.getResourceCount(ResourceType.GRAIN));
        assertEquals(15, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, bank.getResourceCount(ResourceType.GRAIN));
        verify(alice, bob, cara, board, bank);
    }

    // TC71
    @Test
    public void tradeWithBank_bankHasNoGrain_throwsAndLeavesHandAndBankUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        int[] aliceLumber = {4};
        int[] aliceGrain = {0};
        int[] bankLumber = {15};
        int[] bankGrain = {0};
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            count(aliceLumber, aliceGrain));
        expect(bank.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            count(bankLumber, bankGrain));
        replay(alice, bob, cara, board, bank);

        Game game = new Game(List.of(alice, bob, cara), board, bank);
        assertThrows(IllegalStateException.class,
            () -> game.tradeWithBank(alice, ResourceType.LUMBER, ResourceType.GRAIN));

        assertEquals(4, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, alice.getResourceCount(ResourceType.GRAIN));
        assertEquals(15, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bank.getResourceCount(ResourceType.GRAIN));
        verify(alice, bob, cara, board, bank);
    }

    // TC72
    @Test
    public void tradeWithBank_bankAlreadyFullOfLumber_throwsAndLeavesHandAndBankUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);
        int[] aliceLumber = {4};
        int[] aliceGrain = {0};
        int[] bankLumber = {19};
        int[] bankGrain = {1};
        expect(alice.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            count(aliceLumber, aliceGrain));
        expect(bank.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            count(bankLumber, bankGrain));
        replay(alice, bob, cara, board, bank);

        Game game = new Game(List.of(alice, bob, cara), board, bank);
        assertThrows(IllegalStateException.class,
            () -> game.tradeWithBank(alice, ResourceType.LUMBER, ResourceType.GRAIN));

        assertEquals(4, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, alice.getResourceCount(ResourceType.GRAIN));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, bank.getResourceCount(ResourceType.GRAIN));
        verify(alice, bob, cara, board, bank);
    }

    // TC73
    @Test
    public void distributeResources_cityOnMatchingHex_paysTwoResources() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex site = vertex(0);
        Hex rolled = hex(TerrainType.FORESTS, 6);

        expect(board.getHexesProducingResource(6))
            .andReturn(List.of(rolled));

        expect(board.getVerticesAt(rolled))
            .andReturn(List.of(site));

        stubLocations(alice, List.of(), List.of(site));
        stubLocations(bob, List.of());
        stubLocations(cara, List.of());

        expect(alice.getCityLocations())
            .andStubReturn(List.of(site));

        expect(bob.getCityLocations())
            .andStubReturn(List.of());

        expect(cara.getCityLocations())
            .andStubReturn(List.of());

        expect(bank.hasResource(ResourceType.LUMBER, 2))
            .andReturn(true);

        bank.giveResource(ResourceType.LUMBER, 2);
        alice.addResource(ResourceType.LUMBER, 2);

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);
        game.distributeResources(6);

        verify(alice, bob, cara, board, bank);
    }

    // TC74
    @Test
    public void distributeResources_cityOnNonMatchingHex_paysNothing() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex site = vertex(0);

        stubLocations(alice, List.of(), List.of(site));
        stubLocations(bob, List.of());
        stubLocations(cara, List.of());

        expect(alice.getCityLocations())
            .andStubReturn(List.of(site));

        expect(bob.getCityLocations())
            .andStubReturn(List.of());

        expect(cara.getCityLocations())
            .andStubReturn(List.of());

        expect(board.getHexesProducingResource(8))
            .andReturn(List.of());

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);
        game.distributeResources(8);

        verify(alice, bob, cara, board, bank);
    }

    // TC75
    @Test
    public void distributeResources_robberOnMatchingHex_paysNothing() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Game game = new Game(
            List.of(alice, bob, cara), new Random(42));

        game.startGame();
        completeSetupForTest(game);

        Board board = game.getBoard();

        Hex target = board.getHexes().stream()
            .filter(hex -> hex.getNumberDisc() == 2)
            .findFirst()
            .orElseThrow();

        Vertex site = board.getVerticesAt(target).get(0);

        alice.addIntersection(site, Building.CITY);

        board.moveRobber(target);

        int before = total(alice);

        game.distributeResources(2);

        assertEquals(before, total(alice));
    }

    // TC76
    @Test
    public void distributeResources_cityAndSettlementOnSameHex_paysBothPlayers() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        Vertex citySite = vertex(0);
        Vertex settlementSite = vertex(2);
        Hex rolled = hex(TerrainType.FORESTS, 6);

        expect(board.getHexesProducingResource(6))
            .andReturn(List.of(rolled));

        expect(board.getVerticesAt(rolled))
            .andReturn(List.of(citySite, settlementSite));

        stubLocations(alice, List.of(), List.of(citySite));
        stubLocations(bob, List.of(settlementSite));
        stubLocations(cara, List.of());

        expect(alice.getCityLocations())
            .andStubReturn(List.of(citySite));

        expect(bob.getCityLocations())
            .andStubReturn(List.of());

        expect(cara.getCityLocations())
            .andStubReturn(List.of());

        expect(bank.hasResource(ResourceType.LUMBER, 3))
            .andReturn(true);

        bank.giveResource(ResourceType.LUMBER, 2);
        alice.addResource(ResourceType.LUMBER, 2);

        bank.giveResource(ResourceType.LUMBER, 1);
        bob.addResource(ResourceType.LUMBER, 1);

        replay(alice, bob, cara, board, bank);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);
        game.distributeResources(6);

        verify(alice, bob, cara, board, bank);
    }

    // TC77
    @Test
    public void distributeResources_multiplePlayersAndInsufficientBankResources_paysNobody() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex citySite = vertex(0);
        Vertex settlementSite = vertex(2);
        Hex rolled = hex(TerrainType.FORESTS, 6);

        alice.addIntersection(citySite, Building.CITY);
        bob.addIntersection(settlementSite, Building.SETTLEMENT);

        bank.giveResource(ResourceType.LUMBER, 17);
        cara.addResource(ResourceType.LUMBER, 17);

        expect(board.getHexesProducingResource(6))
            .andReturn(List.of(rolled));

        expect(board.getVerticesAt(rolled))
            .andReturn(List.of(citySite, settlementSite));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);
        game.distributeResources(6);

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bob.getResourceCount(ResourceType.LUMBER));
        assertEquals(2, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }

    // TC78
    @Test
    public void distributeResources_singlePlayerAndInsufficientBankResources_paysRemaining() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex citySite = vertex(0);
        Hex rolled = hex(TerrainType.FORESTS, 6);

        alice.addIntersection(citySite, Building.CITY);

        bank.giveResource(ResourceType.LUMBER, 18);
        cara.addResource(ResourceType.LUMBER, 18);

        expect(board.getHexesProducingResource(6))
            .andReturn(List.of(rolled));

        expect(board.getVerticesAt(rolled))
            .andReturn(List.of(citySite));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);
        game.distributeResources(6);

        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bob.getResourceCount(ResourceType.LUMBER));
        assertEquals(18, cara.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }

    // TC79
    @Test
    public void distributeResources_emptyBank_paysNothing() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex citySite = vertex(0);
        Hex rolled = hex(TerrainType.FORESTS, 6);

        alice.addIntersection(citySite, Building.CITY);

        bank.giveResource(ResourceType.LUMBER, 19);
        cara.addResource(ResourceType.LUMBER, 19);

        expect(board.getHexesProducingResource(6))
            .andReturn(List.of(rolled));

        expect(board.getVerticesAt(rolled))
            .andReturn(List.of(citySite));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertDoesNotThrow(() -> game.distributeResources(6));

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bob.getResourceCount(ResourceType.LUMBER));
        assertEquals(19, cara.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }

    // TC80
    @Test
    public void distributeResources_multipleHexesAndInsufficientBankResources_paysNobody() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex citySite = vertex(0);
        Vertex settlementSite = vertex(2);

        Hex first = new Hex(TerrainType.FORESTS, 6,
            new HexCoordinate(0, 0));

        Hex second = new Hex(TerrainType.FORESTS, 6,
            new HexCoordinate(1, 0));

        alice.addIntersection(citySite, Building.CITY);
        bob.addIntersection(settlementSite, Building.SETTLEMENT);

        bank.giveResource(ResourceType.LUMBER, 17);
        cara.addResource(ResourceType.LUMBER, 17);

        expect(board.getHexesProducingResource(6))
            .andReturn(List.of(first, second));

        expect(board.getVerticesAt(first))
            .andReturn(List.of(citySite));

        expect(board.getVerticesAt(second))
            .andReturn(List.of(settlementSite));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);
        game.distributeResources(6);

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bob.getResourceCount(ResourceType.LUMBER));
        assertEquals(17, cara.getResourceCount(ResourceType.LUMBER));
        assertEquals(2, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }

    // TC81
    @Test
    public void distributeResources_insufficientOneResource_distributesOtherResource() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex citySite = vertex(0);
        Vertex settlementSite = vertex(2);
        Vertex brickSite = vertex(4);

        Hex forest = new Hex(TerrainType.FORESTS, 6,
            new HexCoordinate(0, 0));

        Hex hills = new Hex(TerrainType.HILLS, 6,
            new HexCoordinate(1, 0));

        alice.addIntersection(citySite, Building.CITY);
        bob.addIntersection(settlementSite, Building.SETTLEMENT);
        cara.addIntersection(brickSite, Building.SETTLEMENT);

        bank.giveResource(ResourceType.LUMBER, 17);
        cara.addResource(ResourceType.LUMBER, 17);

        expect(board.getHexesProducingResource(6))
            .andReturn(List.of(forest, hills));

        expect(board.getVerticesAt(forest))
            .andReturn(List.of(citySite, settlementSite));

        expect(board.getVerticesAt(hills))
            .andReturn(List.of(brickSite));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);
        game.distributeResources(6);

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bob.getResourceCount(ResourceType.LUMBER));
        assertEquals(17, cara.getResourceCount(ResourceType.LUMBER));
        assertEquals(2, bank.getResourceCount(ResourceType.LUMBER));

        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, bob.getResourceCount(ResourceType.BRICK));
        assertEquals(1, cara.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));

        verify(board);
    }

    // TC82
    @Test
    public void buildRoad_hasBrickButNoLumber_leavesResourcesUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Edge road = new Edge(site, vertex(1));

        alice.addIntersection(site, Building.SETTLEMENT);

        bank.giveResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.BRICK, 1);

        expect(board.getEdges()).andReturn(List.of(road));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalStateException.class,
            () -> game.buildRoad(road));

        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));

        assertEquals(0, alice.getRoadCount());

        verify(board);
    }

    // TC83
    @Test
    public void buildSettlement_missingGrain_leavesResourcesUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Vertex middle = vertex(1);
        Vertex target = vertex(2);

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        alice.addRoad(new Edge(site, middle));
        alice.addRoad(new Edge(middle, target));

        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);
        bank.giveResource(ResourceType.WOOL, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);
        alice.addResource(ResourceType.WOOL, 1);

        expect(board.getVertices())
            .andStubReturn(List.of(site, middle, target));

        expect(board.getAdjacentVertices(middle))
            .andStubReturn(List.of(site, target));

        expect(board.getAdjacentVertices(target))
            .andStubReturn(List.of(middle));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertTrue(game.legalSettlements().contains(target));

        assertThrows(IllegalStateException.class,
            () -> game.buildSettlement(target));

        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(18, bank.getResourceCount(ResourceType.WOOL));
        assertEquals(19, bank.getResourceCount(ResourceType.GRAIN));

        assertEquals(1, alice.getSettlementCount());
        assertEquals(1, alice.getVictoryPoints());
        assertEquals(List.of(site), alice.getSettlementLocations());

        verify(board);
    }

    // TC84
    @Test
    public void buildCity_insufficientGrain_leavesResourcesUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 1);

        alice.addResource(ResourceType.ORE, 3);
        alice.addResource(ResourceType.GRAIN, 1);

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalStateException.class,
            () -> game.buildCity(site));

        assertEquals(3, alice.getResourceCount(ResourceType.ORE));
        assertEquals(1, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.ORE));
        assertEquals(18, bank.getResourceCount(ResourceType.GRAIN));

        assertEquals(1, alice.getSettlementCount());
        assertEquals(0, alice.getCityCount());
        assertEquals(1, alice.getVictoryPoints());

        assertEquals(List.of(site), alice.getSettlementLocations());

        verify(board);
    }

    // TC85
    @Test
    public void buildRoad_bankCannotReceivePayment_leavesResourcesUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Edge road = new Edge(site, vertex(1));

        alice.addIntersection(site, Building.SETTLEMENT);

        bank.giveResource(ResourceType.BRICK, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);

        expect(board.getEdges()).andReturn(List.of(road));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalStateException.class,
            () -> game.buildRoad(road));

        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));

        assertEquals(0, alice.getRoadCount());

        verify(board);
    }

    // TC86
    @Test
    public void buildRoad_fourteenRoads_canBuildFifteenthRoad() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        alice.addIntersection(vertex(0), Building.SETTLEMENT);

        for (int i = 0; i < 14; i++) {
            alice.addRoad(new Edge(vertex(i), vertex(i + 1)));
        }

        Edge target = new Edge(vertex(14), vertex(15));

        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);

        expect(board.getEdges())
            .andReturn(List.of(target));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertEquals(14, alice.getRoadCount());

        game.buildRoad(target);

        assertEquals(15, alice.getRoadCount());
        assertTrue(alice.getRoadLocations().contains(target));

        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(19, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }

    // TC87
    @Test
    public void buildRoad_fifteenRoads_cannotBuildSixteenthRoad() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        alice.addIntersection(vertex(0), Building.SETTLEMENT);

        for (int i = 0; i < 15; i++) {
            alice.addRoad(new Edge(vertex(i), vertex(i + 1)));
        }

        Edge target = new Edge(vertex(15), vertex(16));

        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);

        expect(board.getEdges())
            .andReturn(List.of(target));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertEquals(15, alice.getRoadCount());

        assertThrows(IllegalStateException.class,
            () -> game.buildRoad(target));

        assertEquals(15, alice.getRoadCount());
        assertFalse(alice.getRoadLocations().contains(target));

        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }

    // TC88
    @Test
    public void buildSettlement_fourSettlements_canBuildFifthSettlement() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        for (int i = 0; i < 4; i++) {
            alice.addIntersection(vertex(i * 2), Building.SETTLEMENT);
            alice.addVictoryPoints(1);
        }

        Vertex middle = vertex(7);
        Vertex target = vertex(8);

        alice.addRoad(new Edge(vertex(6), middle));
        alice.addRoad(new Edge(middle, target));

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
            .andStubReturn(List.of(
                vertex(0), vertex(2), vertex(4), vertex(6),
                middle, target));

        expect(board.getAdjacentVertices(middle))
            .andStubReturn(List.of(vertex(6), target));

        expect(board.getAdjacentVertices(target))
            .andStubReturn(List.of(middle));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertEquals(4, alice.getSettlementCount());
        assertTrue(game.legalSettlements().contains(target));

        game.buildSettlement(target);

        assertEquals(5, alice.getSettlementCount());
        assertEquals(5, alice.getVictoryPoints());
        assertTrue(alice.getSettlementLocations().contains(target));

        for (ResourceType type : resources) {
            assertEquals(0, alice.getResourceCount(type));
            assertEquals(19, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC89
    @Test
    public void buildSettlement_fiveSettlements_cannotBuildSixthSettlement() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        for (int i = 0; i < 5; i++) {
            alice.addIntersection(vertex(i * 2), Building.SETTLEMENT);
            alice.addVictoryPoints(1);
        }

        Vertex middle = vertex(9);
        Vertex target = vertex(10);

        alice.addRoad(new Edge(vertex(8), middle));
        alice.addRoad(new Edge(middle, target));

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
            .andStubReturn(List.of(
                vertex(0), vertex(2), vertex(4), vertex(6),
                vertex(8), middle, target));

        expect(board.getAdjacentVertices(middle))
            .andStubReturn(List.of(vertex(8), target));

        expect(board.getAdjacentVertices(target))
            .andStubReturn(List.of(middle));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertEquals(5, alice.getSettlementCount());
        assertTrue(game.legalSettlements().contains(target));

        assertThrows(IllegalStateException.class,
            () -> game.buildSettlement(target));

        assertEquals(5, alice.getSettlementCount());
        assertEquals(5, alice.getVictoryPoints());
        assertFalse(alice.getSettlementLocations().contains(target));

        for (ResourceType type : resources) {
            assertEquals(1, alice.getResourceCount(type));
            assertEquals(18, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC90
    @Test
    public void buildCity_threeCities_canBuildFourthCity() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        for (int i = 0; i < 3; i++) {
            alice.addIntersection(vertex(i * 2), Building.CITY);
            alice.addVictoryPoints(2);
        }

        Vertex site = vertex(6);

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 2);

        alice.addResource(ResourceType.ORE, 3);
        alice.addResource(ResourceType.GRAIN, 2);

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertEquals(3, alice.getCityCount());
        assertEquals(1, alice.getSettlementCount());

        game.buildCity(site);

        assertEquals(4, alice.getCityCount());
        assertEquals(0, alice.getSettlementCount());
        assertEquals(8, alice.getVictoryPoints());

        assertTrue(alice.getCityLocations().contains(site));
        assertFalse(alice.getSettlementLocations().contains(site));

        assertEquals(0, alice.getResourceCount(ResourceType.ORE));
        assertEquals(0, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(19, bank.getResourceCount(ResourceType.ORE));
        assertEquals(19, bank.getResourceCount(ResourceType.GRAIN));

        verify(board);
    }

    // TC91
    @Test
    public void buildCity_fourCities_cannotBuildFifthCity() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        for (int i = 0; i < 4; i++) {
            alice.addIntersection(vertex(i * 2), Building.CITY);
            alice.addVictoryPoints(2);
        }

        Vertex site = vertex(8);

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 2);

        alice.addResource(ResourceType.ORE, 3);
        alice.addResource(ResourceType.GRAIN, 2);

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertEquals(4, alice.getCityCount());
        assertEquals(1, alice.getSettlementCount());

        assertThrows(IllegalStateException.class,
            () -> game.buildCity(site));

        assertEquals(4, alice.getCityCount());
        assertEquals(1, alice.getSettlementCount());
        assertEquals(9, alice.getVictoryPoints());

        assertFalse(alice.getCityLocations().contains(site));
        assertTrue(alice.getSettlementLocations().contains(site));

        assertEquals(3, alice.getResourceCount(ResourceType.ORE));
        assertEquals(2, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.ORE));
        assertEquals(17, bank.getResourceCount(ResourceType.GRAIN));

        verify(board);
    }

    // TC92
    @Test
    public void buildCity_emptyVertex_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Vertex target = vertex(2);

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 2);

        alice.addResource(ResourceType.ORE, 3);
        alice.addResource(ResourceType.GRAIN, 2);

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class,
            () -> game.buildCity(target));

        assertEquals(1, alice.getSettlementCount());
        assertEquals(0, alice.getCityCount());
        assertEquals(1, alice.getVictoryPoints());

        assertTrue(alice.getSettlementLocations().contains(site));
        assertFalse(alice.getCityLocations().contains(target));

        assertEquals(3, alice.getResourceCount(ResourceType.ORE));
        assertEquals(2, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.ORE));
        assertEquals(17, bank.getResourceCount(ResourceType.GRAIN));

        verify(board);
    }

    // TC93
    @Test
    public void buildCity_opponentSettlement_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Vertex target = vertex(2);

        alice.addIntersection(site, Building.SETTLEMENT);
        alice.addVictoryPoints(1);

        bob.addIntersection(target, Building.SETTLEMENT);
        bob.addVictoryPoints(1);

        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 2);

        alice.addResource(ResourceType.ORE, 3);
        alice.addResource(ResourceType.GRAIN, 2);

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class,
            () -> game.buildCity(target));

        assertEquals(1, alice.getSettlementCount());
        assertEquals(0, alice.getCityCount());
        assertEquals(1, alice.getVictoryPoints());

        assertEquals(1, bob.getSettlementCount());
        assertEquals(0, bob.getCityCount());
        assertEquals(1, bob.getVictoryPoints());

        assertTrue(alice.getSettlementLocations().contains(site));
        assertTrue(bob.getSettlementLocations().contains(target));

        assertFalse(alice.getCityLocations().contains(target));

        assertEquals(3, alice.getResourceCount(ResourceType.ORE));
        assertEquals(2, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.ORE));
        assertEquals(17, bank.getResourceCount(ResourceType.GRAIN));

        verify(board);
    }

    // TC94
    @Test
    public void buildCity_existingCity_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);

        alice.addIntersection(site, Building.CITY);
        alice.addVictoryPoints(2);

        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 2);

        alice.addResource(ResourceType.ORE, 3);
        alice.addResource(ResourceType.GRAIN, 2);

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class,
            () -> game.buildCity(site));

        assertEquals(0, alice.getSettlementCount());
        assertEquals(1, alice.getCityCount());
        assertEquals(2, alice.getVictoryPoints());

        assertTrue(alice.getCityLocations().contains(site));
        assertFalse(alice.getSettlementLocations().contains(site));

        assertEquals(3, alice.getResourceCount(ResourceType.ORE));
        assertEquals(2, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.ORE));
        assertEquals(17, bank.getResourceCount(ResourceType.GRAIN));

        verify(board);
    }

    // TC95
    @Test
    public void buildCity_nullVertex_throwsAndLeavesStateUnchanged() {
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

        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class,
            () -> game.buildCity(null));

        assertEquals(1, alice.getSettlementCount());
        assertEquals(0, alice.getCityCount());
        assertEquals(1, alice.getVictoryPoints());

        assertEquals(List.of(site), alice.getSettlementLocations());
        assertTrue(alice.getCityLocations().isEmpty());

        assertEquals(3, alice.getResourceCount(ResourceType.ORE));
        assertEquals(2, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.ORE));
        assertEquals(17, bank.getResourceCount(ResourceType.GRAIN));

        verify(board);
    }

    // TC96
    @Test
    public void buildRoad_connectedToOwnCity_buildsSuccessfully() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex site = vertex(0);
        Edge target = new Edge(site, vertex(1));

        alice.addIntersection(site, Building.CITY);
        alice.addVictoryPoints(2);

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

        game.buildRoad(target);

        assertEquals(1, alice.getRoadCount());
        assertTrue(alice.getRoadLocations().contains(target));

        assertEquals(1, alice.getCityCount());
        assertEquals(2, alice.getVictoryPoints());

        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(19, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));

        verify(board);
    }

    // TC97
    @Test
    public void buildRoad_blockedByOpponentSettlement_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex start = vertex(0);
        Vertex blocked = vertex(1);
        Vertex end = vertex(2);

        Edge existingRoad = new Edge(start, blocked);
        Edge target = new Edge(blocked, end);

        alice.addRoad(existingRoad);

        bob.addIntersection(blocked, Building.SETTLEMENT);
        bob.addVictoryPoints(1);

        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);

        expect(board.getEdges())
            .andStubReturn(List.of(existingRoad, target));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class,
            () -> game.buildRoad(target));

        assertFalse(game.legalRoads().contains(target));

        assertEquals(1, alice.getRoadCount());
        assertEquals(List.of(existingRoad), alice.getRoadLocations());

        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));

        assertEquals(1, bob.getSettlementCount());
        assertEquals(1, bob.getVictoryPoints());

        verify(board);
    }

    // TC98
    @Test
    public void buildRoad_blockedByOpponentCity_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex start = vertex(0);
        Vertex blocked = vertex(1);
        Vertex end = vertex(2);

        Edge existingRoad = new Edge(start, blocked);
        Edge target = new Edge(blocked, end);

        alice.addRoad(existingRoad);

        bob.addIntersection(blocked, Building.CITY);
        bob.addVictoryPoints(2);

        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);

        expect(board.getEdges())
            .andStubReturn(List.of(existingRoad, target));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class,
            () -> game.buildRoad(target));

        assertFalse(game.legalRoads().contains(target));

        assertEquals(1, alice.getRoadCount());
        assertEquals(List.of(existingRoad), alice.getRoadLocations());

        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(1, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));

        assertEquals(1, bob.getCityCount());
        assertEquals(2, bob.getVictoryPoints());

        verify(board);
    }

    // TC99
    @Test
    public void buildRoad_oneEndpointBlocked_otherEndpointLegal_buildsSuccessfully() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex start = vertex(0);
        Vertex connection = vertex(1);
        Vertex blocked = vertex(2);

        Edge existingRoad = new Edge(start, connection);
        Edge target = new Edge(connection, blocked);

        alice.addRoad(existingRoad);

        bob.addIntersection(blocked, Building.SETTLEMENT);
        bob.addVictoryPoints(1);

        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);

        alice.addResource(ResourceType.BRICK, 1);
        alice.addResource(ResourceType.LUMBER, 1);

        expect(board.getEdges())
            .andStubReturn(List.of(existingRoad, target));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertTrue(game.legalRoads().contains(target));

        game.buildRoad(target);

        assertEquals(2, alice.getRoadCount());
        assertTrue(alice.getRoadLocations().contains(target));
        assertTrue(alice.getRoadLocations().contains(existingRoad));

        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));

        assertEquals(19, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));

        assertEquals(1, bob.getSettlementCount());
        assertEquals(1, bob.getVictoryPoints());
        assertEquals(0, alice.getVictoryPoints());

        verify(board);
    }

    // TC100
    @Test
    public void buildSettlement_vertexOccupiedByCity_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex start = vertex(0);
        Vertex target = vertex(1);

        alice.addRoad(new Edge(start, target));

        bob.addIntersection(target, Building.CITY);
        bob.addVictoryPoints(2);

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

        assertThrows(IllegalArgumentException.class,
            () -> game.buildSettlement(target));

        assertFalse(game.legalSettlements().contains(target));

        assertEquals(0, alice.getSettlementCount());
        assertEquals(0, alice.getVictoryPoints());

        assertEquals(1, bob.getCityCount());
        assertEquals(2, bob.getVictoryPoints());
        assertTrue(bob.getCityLocations().contains(target));

        for (ResourceType type : resources) {
            assertEquals(1, alice.getResourceCount(type));
            assertEquals(18, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC101
    @Test
    public void buildSettlement_adjacentToCity_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);

        Board board = mock(Board.class);
        Bank bank = new Bank(new Random(42));

        Vertex start = vertex(0);
        Vertex target = vertex(1);
        Vertex citySite = vertex(2);

        alice.addRoad(new Edge(start, target));

        bob.addIntersection(citySite, Building.CITY);
        bob.addVictoryPoints(2);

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
            .andStubReturn(List.of(start, target, citySite));

        expect(board.getAdjacentVertices(start))
            .andStubReturn(List.of(target));

        expect(board.getAdjacentVertices(target))
            .andStubReturn(List.of(start, citySite));

        replay(board);

        Game game = startedGame(
            List.of(alice, bob, cara), board, bank);

        completeSetupForTest(game);

        assertThrows(IllegalArgumentException.class,
            () -> game.buildSettlement(target));

        assertFalse(game.legalSettlements().contains(target));

        assertEquals(0, alice.getSettlementCount());
        assertEquals(0, alice.getVictoryPoints());

        assertEquals(1, bob.getCityCount());
        assertEquals(2, bob.getVictoryPoints());
        assertTrue(bob.getCityLocations().contains(citySite));

        for (ResourceType type : resources) {
            assertEquals(1, alice.getResourceCount(type));
            assertEquals(18, bank.getResourceCount(type));
        }

        verify(board);
    }

    // TC122
    @Test
    public void getTurnNumber_justEnteredPlaying_returnsZero() {
        Game game = createPlayingGame(createPlayers(3));

        assertEquals(0, game.getTurnNumber());
    }

    // TC123
    @Test
    public void getTurnNumber_advancedOnce_returnsOne() {
        Game game = createPlayingGame(createPlayers(3));

        game.advanceTurn();

        assertEquals(1, game.getTurnNumber());
    }

    // TC124
    @Test
    public void getTurnNumber_threePlayersFullRound_returnsThree() {
        List<Player> players = createPlayers(3);
        Game game = createPlayingGame(players);

        game.advanceTurn();
        game.advanceTurn();
        game.advanceTurn();

        assertSame(players.get(0), game.getCurrentPlayer());
        assertEquals(3, game.getTurnNumber());
    }

    // TC125
    @Test
    public void buyDevelopmentCard_exactCost_givesTopCardAndPaysBank() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Bank bank = new Bank(keepOrderRandom());
        Game game = startedGame(List.of(alice, bob, cara), mock(Board.class), bank);
        completeSetupForTest(game);
        giveFromBank(alice, bank, ResourceType.ORE, ResourceType.GRAIN, ResourceType.WOOL);

        DevelopmentCard card = game.buyDevelopmentCard();

        assertEquals(DevelopmentCardType.MONOPOLY, card.getType());
        assertEquals(List.of(card), alice.getDevelopmentCards());
        assertEquals(24, bank.getDevelopmentCardCount());
        for (ResourceType type : List.of(ResourceType.ORE, ResourceType.GRAIN, ResourceType.WOOL)) {
            assertEquals(0, alice.getResourceCount(type));
            assertEquals(19, bank.getResourceCount(type));
        }
    }

    // TC126
    @Test
    public void buyDevelopmentCard_noOre_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Bank bank = new Bank(keepOrderRandom());
        Game game = startedGame(List.of(alice, bob, cara), mock(Board.class), bank);
        completeSetupForTest(game);
        giveFromBank(alice, bank, ResourceType.GRAIN, ResourceType.WOOL);

        assertThrows(IllegalStateException.class, game::buyDevelopmentCard);

        assertTrue(alice.getDevelopmentCards().isEmpty());
        assertEquals(25, bank.getDevelopmentCardCount());
        assertEquals(1, alice.getResourceCount(ResourceType.GRAIN));
        assertEquals(1, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(19, bank.getResourceCount(ResourceType.ORE));
        assertEquals(18, bank.getResourceCount(ResourceType.GRAIN));
        assertEquals(18, bank.getResourceCount(ResourceType.WOOL));
    }

    // TC127
    @Test
    public void buyDevelopmentCard_emptyDeck_throwsAndKeepsResources() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Bank bank = new Bank(keepOrderRandom());
        Game game = startedGame(List.of(alice, bob, cara), mock(Board.class), bank);
        completeSetupForTest(game);
        giveFromBank(alice, bank, ResourceType.ORE, ResourceType.GRAIN, ResourceType.WOOL);
        for (int i = 0; i < Bank.DEVELOPMENT_CARD_SUPPLY; i++) {
            bank.drawDevelopmentCard(0);
        }

        assertThrows(IllegalStateException.class, game::buyDevelopmentCard);

        assertTrue(alice.getDevelopmentCards().isEmpty());
        for (ResourceType type : List.of(ResourceType.ORE, ResourceType.GRAIN, ResourceType.WOOL)) {
            assertEquals(1, alice.getResourceCount(type));
            assertEquals(18, bank.getResourceCount(type));
        }
    }

    // TC128
    @Test
    public void buyDevelopmentCard_turnTwo_cardPlayableFromTurnThree() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Bank bank = new Bank(keepOrderRandom());
        Game game = startedGame(List.of(alice, bob, cara), mock(Board.class), bank);
        completeSetupForTest(game);
        game.advanceTurn();
        game.advanceTurn();
        giveFromBank(cara, bank, ResourceType.ORE, ResourceType.GRAIN, ResourceType.WOOL);

        DevelopmentCard card = game.buyDevelopmentCard();

        assertEquals(List.of(card), cara.getDevelopmentCards());
        assertTrue(alice.getDevelopmentCards().isEmpty());
        assertFalse(card.canBePlayed(2));
        assertTrue(card.canBePlayed(3));
    }

    // TC129
    @Test
    public void buyDevelopmentCard_inSetup_throwsAndLeavesStateUnchanged() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Bank bank = new Bank(keepOrderRandom());
        Game game = startedGame(List.of(alice, bob, cara), mock(Board.class), bank);
        giveFromBank(alice, bank, ResourceType.ORE, ResourceType.GRAIN, ResourceType.WOOL);

        assertThrows(IllegalStateException.class, game::buyDevelopmentCard);

        assertTrue(alice.getDevelopmentCards().isEmpty());
        assertEquals(25, bank.getDevelopmentCardCount());
        for (ResourceType type : List.of(ResourceType.ORE, ResourceType.GRAIN, ResourceType.WOOL)) {
            assertEquals(1, alice.getResourceCount(type));
        }
    }

    // TC140
    @Test
    public void longestRoadLength_noRoads_returnsZero() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Game game = new Game(List.of(alice, bob, cara));

        assertEquals(0, game.longestRoadLength(alice));
    }

    // TC141
    @Test
    public void longestRoadLength_oneRoad_returnsOne() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Game game = new Game(List.of(alice, bob, cara));
        alice.addRoad(new Edge(vertex(0), vertex(1)));

        assertEquals(1, game.longestRoadLength(alice));
    }

    // TC142
    @Test
    public void longestRoadLength_twoConnectedRoads_returnsTwo() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Game game = new Game(List.of(alice, bob, cara));
        alice.addRoad(new Edge(vertex(0), vertex(1)));
        alice.addRoad(new Edge(vertex(1), vertex(2)));

        assertEquals(2, game.longestRoadLength(alice));
    }

    // TC143
    @Test
    public void longestRoadLength_twoSeparateRoads_returnsOne() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Game game = new Game(List.of(alice, bob, cara));
        alice.addRoad(new Edge(vertex(0), vertex(1)));
        alice.addRoad(new Edge(vertex(2), vertex(3)));

        assertEquals(1, game.longestRoadLength(alice));
    }

    // TC144
    @Test
    public void longestRoadLength_fourRoadChain_returnsFour() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Game game = new Game(List.of(alice, bob, cara));
        addChain(alice, 0, 1, 2, 3, 4);

        assertEquals(4, game.longestRoadLength(alice));
    }

    // TC145
    @Test
    public void longestRoadLength_fiveRoadChain_returnsFive() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Game game = new Game(List.of(alice, bob, cara));
        addChain(alice, 0, 1, 2, 3, 4, 5);

        assertEquals(5, game.longestRoadLength(alice));
    }

    // TC146
    @Test
    public void longestRoadLength_chainWithBranch_returnsThree() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Game game = new Game(List.of(alice, bob, cara));
        addChain(alice, 0, 1, 2, 3);
        addChain(alice, 1, 9);

        assertEquals(3, game.longestRoadLength(alice));
    }

    // TC147
    @Test
    public void longestRoadLength_closedLoop_countsEachRoadOnce() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.ORANGE);
        Game game = new Game(List.of(alice, bob, cara));
        addChain(alice, 0, 1, 2, 3, 4, 5, 0);

        assertEquals(6, game.longestRoadLength(alice));
    }

    private static void addChain(Player player, int... vertices) {
        for (int i = 1; i < vertices.length; i++) {
            player.addRoad(new Edge(vertex(vertices[i - 1]), vertex(vertices[i])));
        }
    }

    private static Random keepOrderRandom() {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return bound - 1;
            }
        };
    }

    private static void giveFromBank(Player player, Bank bank, ResourceType... types) {
        for (ResourceType type : types) {
            bank.giveResource(type, 1);
            player.addResource(type, 1);
        }
    }

    private static void stubBankResources(Bank bank,
        Map<ResourceType, Integer> hand) {

        expect(bank.getResourceCount(isA(ResourceType.class)))
            .andStubAnswer(() -> {
                ResourceType type =
                    (ResourceType) getCurrentArguments()[0];

                return Bank.RESOURCE_SUPPLY
                    - hand.getOrDefault(type, 0);
            });
    }

    private static int count(int[] lumber, int[] grain) {
        ResourceType type = (ResourceType) getCurrentArguments()[0];
        if (type == ResourceType.LUMBER) {
            return lumber[0];
        }
        if (type == ResourceType.GRAIN) {
            return grain[0];
        }
        return 0;
    }

    private static int hand(int[] wool, int[] brick) {
        ResourceType type = (ResourceType) getCurrentArguments()[0];
        if (type == ResourceType.WOOL) {
            return wool[0];
        }
        if (type == ResourceType.BRICK) {
            return brick[0];
        }
        return 0;
    }

    private static Game startedGame(List<Player> players, Board board, Bank bank) {
        Game game = new Game(players, board, bank);
        game.startGame();
        return game;
    }

    private static void stubBoard(Board board, List<Vertex> vertices, List<Edge> edges, List<Hex> hexes) {
        expect(board.getVertices()).andStubReturn(vertices);
        expect(board.getAdjacentVertices(isA(Vertex.class))).andStubReturn(List.of());
        expect(board.getEdges()).andStubReturn(edges);
        expect(board.getHexesAt(isA(Vertex.class))).andStubReturn(hexes);
    }

    private static void stubLocations(Player player, List<Vertex> owned) {
        stubLocations(player, owned, List.of());
    }

    private static void stubLocations(Player player,
            List<Vertex> settlements, List<Vertex> cities) {

        expect(player.getSettlementLocations())
            .andStubReturn(settlements);

        expect(player.getCityLocations())
            .andStubReturn(cities);
    }

    private static void stubPlayingPieces(
            Player player, List<Vertex> settlements, List<Edge> roads) {

        stubLocations(player, settlements);

        expect(player.getRoadLocations()).andStubReturn(roads);
    }

    private static void recordSettlement(Player player, Vertex site, List<Vertex> owned) {
        player.addIntersection(site, Building.SETTLEMENT);
        expectLastCall().andAnswer(() -> {
            owned.add(site);
            return null;
        });
        player.addVictoryPoints(1);
    }

    private static int[] stubHand(Player player, ResourceType tracked) {
        int[] amount = new int[1];
        expect(player.getResourceCount(isA(ResourceType.class))).andStubAnswer(() ->
            getCurrentArguments()[0] == tracked ? amount[0] : 0);
        return amount;
    }

    private static void expectPayout(Player player, ResourceType type, int[] amount) {
        player.addResource(type, 1);
        expectLastCall().andAnswer(() -> {
            amount[0] = amount[0] + 1;
            return null;
        });
    }

    private static Hex hex(TerrainType type, int number) {
        return new Hex(type, number, new HexCoordinate(0, 0));
    }

    private static Hex producingHex(Game game) {
        for (Hex tile : game.getBoard().getHexes()) {
            if (tile.getTerrainType() != TerrainType.DESERTS && tile.getNumberDisc() != 7) {
                return tile;
            }
        }
        throw new AssertionError("No producing hex");
    }

    private static Vertex producingSite(Game game) {
        for (Vertex site : game.legalSetupSettlements()) {
            if (nonDesert(game, site) > 0) {
                return site;
            }
        }
        throw new AssertionError("No producing settlement site");
    }

    private static int nonDesert(Game game, Vertex site) {
        int count = 0;
        for (Hex tile : game.getBoard().getHexesAt(site)) {
            if (tile.getTerrainType() != TerrainType.DESERTS) {
                count++;
            }
        }
        return count;
    }

    private static int total(Player player) {
        int count = 0;
        for (ResourceType type : ResourceType.values()) {
            count += player.getResourceCount(type);
        }
        return count;
    }

    private static void stubPieces(Player player,
            List<Vertex> settlements, int[] roads, int[] cities,
            int[] points, Map<ResourceType, Integer> hand) {

        expect(player.getSettlementCount())
            .andStubAnswer(settlements::size);

        expect(player.getSettlementLocations())
            .andStubAnswer(() -> List.copyOf(settlements));

        expect(player.getCityLocations())
            .andStubReturn(List.of());

        expect(player.getRoadCount())
            .andStubAnswer(() -> roads[0]);

        expect(player.getCityCount())
            .andStubAnswer(() -> cities[0]);

        expect(player.getVictoryPoints())
            .andStubAnswer(() -> points[0]);

        expect(player.getResourceCount(isA(ResourceType.class)))
            .andStubAnswer(() -> {
                ResourceType type =
                    (ResourceType) getCurrentArguments()[0];

                return hand.getOrDefault(type, 0);
            });
    }

    private static void expectPiece(Player player,
        Vertex site, Building building,
        List<Vertex> settlements, int[] cities, int[] points) {

        player.addIntersection(site, building);

        expectLastCall().andAnswer(() -> {
            if (building == Building.CITY) {
                settlements.remove(site);
                cities[0] = cities[0] + 1;
            } else {
                settlements.add(site);
            }

            return null;
        });

        player.addVictoryPoints(1);

        expectLastCall().andAnswer(() -> {
            points[0] = points[0] + 1;
            return null;
        });
    }

    private static void stubRoadBuilder(Player player, List<Edge> built) {
        stubLocations(player, List.of());

        expect(player.getRoadLocations())
            .andStubAnswer(() -> List.copyOf(built));
    }

    private static void stubIdle(Player... players) {
        for (Player player : players) {
            stubPlayingPieces(player, List.of(), List.of());
        }
    }

    private static void expectAddedRoad(Player player, Edge edge, int[] roads, List<Edge> built) {
        player.addRoad(edge);
        expectLastCall().andAnswer(() -> {
            roads[0] = roads[0] + 1;
            built.add(edge);
            return null;
        });
    }

    private static void expectBuiltRoad(Player player, Bank bank,
        Edge edge, int[] roads, List<Edge> built,
        Map<ResourceType, Integer> hand) {

        expectPayment(player, bank, ResourceType.BRICK, 1, hand);
        expectPayment(player, bank, ResourceType.LUMBER, 1, hand);

        expectAddedRoad(player, edge, roads, built);
    }

    private static void expectPayment(Player player, Bank bank,
            ResourceType type, int amount,
            Map<ResourceType, Integer> hand) {

        player.removeResource(type, amount);

        expectLastCall().andAnswer(() -> {
            hand.put(type, hand.get(type) - amount);
            return null;
        });

        bank.receiveResource(type, amount);
    }

    private static Edge touching(Vertex site) {
        return new Edge(site, vertex(50));
    }

    private static Vertex vertex(int n) {
        return new Vertex(
            new HexCoordinate(n, 0),
            new HexCoordinate(n, 1),
            new HexCoordinate(n + 1, 0));
    }

    private static void assertConstructionState(Player player,
        int settlements, int roads, int cities, int points) {

        assertEquals(settlements, player.getSettlementCount());
        assertEquals(roads, player.getRoadCount());
        assertEquals(cities, player.getCityCount());
        assertEquals(points, player.getVictoryPoints());
    }

    private static void stubSetupPlacements(
        Player player, List<Vertex> settlements, List<Edge> roads) {

        List<Vertex> owned = new ArrayList<>();
        List<Edge> built = new ArrayList<>();
        int[] roadCount = new int[1];

        stubLocations(player, owned);

        expect(player.getRoadLocations()).andStubReturn(built);

        expect(player.getSettlementCount())
            .andStubAnswer(owned::size);

        expect(player.getRoadCount())
            .andStubAnswer(() -> roadCount[0]);

        expect(player.getVictoryPoints())
            .andStubAnswer(owned::size);

        expect(player.getCityCount()).andStubReturn(0);

        for (Vertex site : settlements) {
            recordSettlement(player, site, owned);
        }

        for (Edge road : roads) {
            expectAddedRoad(player, road, roadCount, built);
        }
    }

    private static List<Edge> setupRoads(List<Vertex> sites) {
        List<Edge> roads = new ArrayList<>();

        for (int i = 0; i < sites.size(); i++) {
            roads.add(new Edge(sites.get(i), vertex(20 + i)));
        }

        return roads;
    }
}