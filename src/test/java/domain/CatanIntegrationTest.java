package domain;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
        Board board = new Board(new Random(1));
        Vertex home = board.getVertices().get(0);
        Vertex next = board.getAdjacentVertices(home).get(0);
        player.addResource(ResourceType.LUMBER, 1);
        player.addIntersection(home, Building.SETTLEMENT);
        player.addIntersection(separateVertex(board, home, next), Building.CITY);
        player.addRoad(new Edge(home, next));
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

    // TC3, F3
    @Test
    public void f3_setupPlacesTwoSettlementsAndTwoRoads() {
        GameRules rules = new GameRules();
        assertFalse(rules.isValidPlayerCount(2));
        assertTrue(rules.isValidPlayerCount(4));
        assertEquals(GamePhase.NOT_STARTED, new Game(Arrays.asList(table(4)), new Random(1)).getPhase());
        Player[] five = table(5);
        assertThrows(IllegalArgumentException.class, () -> new Game(Arrays.asList(five), new Random(1)));

        Player[] players = table(3);
        Game game = new Game(Arrays.asList(players), new Random(1));
        game.startGame();
        assertEquals(GamePhase.SETUP, game.getPhase());
        assertThrows(IllegalStateException.class, () -> game.endGame(players[0]));
        assertEquals(GamePhase.SETUP, game.getPhase());

        Vertex[] secondSettlements = placeSetup(game, players);
        for (int i = 0; i < players.length; i++) {
            assertEquals(2, players[i].getSettlementCount());
            assertEquals(2, players[i].getRoadCount());
            assertEquals(0, players[i].getCityCount());
            assertSecondSettlementPaid(players[i], game, secondSettlements[i]);
        }
        game.completeSetup();
        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertEquals(players[0], game.getCurrentPlayer());
    }

    // TC4, F4
    @Test
    public void f4_rollsTwoAndTwelvePayTheSettledPlayerAndSevenPaysNobody() {
        Player[] players = table(3);
        Game game = new Game(Arrays.asList(players), new Random(1));
        Player settled = players[0];
        settleOn(settled, game.getBoard(), LOW_TOKEN);
        settleOn(settled, game.getBoard(), HIGH_TOKEN);

        payOnlySettledPlayer(game, players, settled, LOW_TOKEN);
        payOnlySettledPlayer(game, players, settled, HIGH_TOKEN);

        int settledTotal = totalResources(settled);
        game.distributeResources(ROBBER_TOKEN);
        assertEquals(settledTotal, totalResources(settled));
        assertOthersUnpaid(players, settled);
    }

    // TC5, F5
    @Test
    public void f5_rejectsPurchasesUntilTheBankSuppliesEachCost() {
        Player[] players = table(3);
        Game game = new Game(Arrays.asList(players), new Random(1));
        game.startGame();
        placeSetup(game, players);
        game.completeSetup();
        Player builder = game.getCurrentPlayer();
        emptyHand(builder);
        Edge road = roadToSettlementSpot(game);
        Vertex spot = settlementEnd(road, game);

        assertThrows(IllegalStateException.class, () -> game.buildRoad(road));
        assertEquals(2, builder.getRoadCount());
        supply(game, builder, ResourceType.BRICK, 1);
        supply(game, builder, ResourceType.LUMBER, 1);
        game.buildRoad(road);
        assertEquals(3, builder.getRoadCount());

        assertThrows(IllegalStateException.class, () -> game.buildSettlement(spot));
        assertEquals(2, builder.getSettlementCount());
        supply(game, builder, ResourceType.BRICK, 1);
        supply(game, builder, ResourceType.LUMBER, 1);
        supply(game, builder, ResourceType.WOOL, 1);
        supply(game, builder, ResourceType.GRAIN, 1);
        game.buildSettlement(spot);
        assertEquals(3, builder.getSettlementCount());
        assertTrue(road.getEndpoints().contains(spot));

        assertThrows(IllegalStateException.class, () -> game.buildCity(spot));
        assertEquals(0, builder.getCityCount());
        supply(game, builder, ResourceType.ORE, 3);
        supply(game, builder, ResourceType.GRAIN, 2);
        game.buildCity(spot);
        assertEquals(1, builder.getCityCount());
        assertEquals(2, builder.getSettlementCount());
        assertTrue(builder.getCityLocations().contains(spot));
        assertFalse(builder.getSettlementLocations().contains(spot));
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    // TC6, F6
    @Test
    public void f6_playsBoughtCardsOnALaterTurnAndKeepsTheVictoryPoint() {
        Player[] players = table(3);
        Game game = new Game(Arrays.asList(players), new Random(1));
        game.startGame();
        placeSetup(game, players);
        game.completeSetup();
        Player buyer = game.getCurrentPlayer();
        holdBrick(game, players, buyer);
        DevelopmentCard[] cards = buyFourKinds(game, buyer);
        GameRules rules = new GameRules();
        DevelopmentCardActions actions = new DevelopmentCardActions(rules, game.getBank());
        Hex open = hexWithoutRobber(game.getBoard());

        assertEquals(0, game.getTurnNumber());
        assertUnplayable(actions, game.getBoard(), buyer, cards, open);

        nextTurnFor(game, buyer);
        assertTrue(rules.canPlayDevelopmentCard(cards[1], game.getTurnNumber(), 0));
        playPlentyWhenBankHasTwo(actions, game, buyer, cards[1]);
        assertFalse(rules.canPlayDevelopmentCard(cards[2], game.getTurnNumber(), 1));
        assertFalse(cards[2].isPlayed());
        assertTrue(othersHoldBrick(players, buyer));

        nextTurnFor(game, buyer);
        takeEveryBrick(actions, game, players, buyer, cards[2]);

        nextTurnFor(game, buyer);
        int[] beforeKnight = resourceTotals(players);
        actions.playKnight(cards[0], game.getTurnNumber(), game.getBoard(), open);
        assertTrue(cards[0].isPlayed());
        assertTrue(open.hasRobber());
        assertEquals(beforeKnight[0], totalResources(players[0]));
        assertEquals(beforeKnight[1], totalResources(players[1]));
        assertEquals(beforeKnight[2], totalResources(players[2]));

        assertFalse(rules.canPlayDevelopmentCard(cards[3], game.getTurnNumber(), 0));
        assertThrows(IllegalStateException.class, () -> cards[3].play(game.getTurnNumber()));
        assertFalse(cards[3].isPlayed());
        assertTrue(buyer.getDevelopmentCards().contains(cards[3]));
    }

    // TC7, F7
    @Test
    public void f7_rejectsAShortTradeThenExchangesAtTheBankRate() {
        Player[] players = table(3);
        Game game = new Game(Arrays.asList(players), new Random(1));
        game.startGame();
        placeSetup(game, players);
        game.completeSetup();
        Player giver = players[0];
        Player receiver = players[1];
        assertEquals(giver, game.getCurrentPlayer());
        emptyHand(giver);
        int receiverBrick = receiver.getResourceCount(ResourceType.BRICK);
        int receiverLumber = receiver.getResourceCount(ResourceType.LUMBER);

        assertThrows(IllegalStateException.class,
            () -> game.trade(giver, ResourceType.BRICK, 1, receiver, ResourceType.LUMBER, 1));
        assertEquals(0, giver.getResourceCount(ResourceType.BRICK));
        assertEquals(0, giver.getResourceCount(ResourceType.LUMBER));
        assertEquals(receiverBrick, receiver.getResourceCount(ResourceType.BRICK));
        assertEquals(receiverLumber, receiver.getResourceCount(ResourceType.LUMBER));

        supply(game, giver, ResourceType.BRICK, 1);
        supply(game, receiver, ResourceType.LUMBER, 1);
        game.trade(giver, ResourceType.BRICK, 1, receiver, ResourceType.LUMBER, 1);
        assertEquals(0, giver.getResourceCount(ResourceType.BRICK));
        assertEquals(1, giver.getResourceCount(ResourceType.LUMBER));
        assertEquals(receiverBrick + 1, receiver.getResourceCount(ResourceType.BRICK));
        assertEquals(receiverLumber, receiver.getResourceCount(ResourceType.LUMBER));

        exchangeOreForWoolAtRate(game, giver);
    }

    // TC8, F8
    @Test
    public void f8_discardsOnSevenThenMovesTheRobberAndSteals() {
        Player[] players = table(4);
        Game game = new Game(Arrays.asList(players), new Random(1));
        Hex blocked = hexWithoutRobber(game.getBoard());
        List<Vertex> corners = game.getBoard().getVerticesAt(blocked);
        players[2].addIntersection(corners.get(0), Building.SETTLEMENT);
        players[3].addIntersection(corners.get(1), Building.SETTLEMENT);
        supply(game, players[0], ResourceType.BRICK, 8);
        supply(game, players[1], ResourceType.LUMBER, 7);
        supply(game, players[2], ResourceType.WOOL, 1);

        int[] beforeRoll = resourceTotals(players);
        game.distributeResources(ROBBER_TOKEN);
        assertEquals(beforeRoll[0], totalResources(players[0]));
        assertEquals(beforeRoll[1], totalResources(players[1]));
        assertEquals(beforeRoll[2], totalResources(players[2]));
        assertEquals(beforeRoll[3], totalResources(players[3]));

        GameRules rules = new GameRules();
        assertEquals(0, rules.getDiscardCount(players[1].getResourceTotal()));
        assertEquals(4, rules.getDiscardCount(players[0].getResourceTotal()));
        Robber robber = new Robber(game.getBoard(), game.getBank(), new Random(1));
        int bankBrick = game.getBank().getResourceCount(ResourceType.BRICK);
        discard(robber, players[0], ResourceType.BRICK, 4);
        assertEquals(4, players[0].getResourceCount(ResourceType.BRICK));
        assertEquals(7, players[1].getResourceTotal());
        assertEquals(bankBrick + 4, game.getBank().getResourceCount(ResourceType.BRICK));

        Hex current = game.getBoard().getRobberHex();
        assertThrows(IllegalArgumentException.class, () -> robber.moveTo(current));
        assertTrue(current.hasRobber());
        robber.moveTo(blocked);
        assertTrue(blocked.hasRobber());
        game.distributeResources(blocked.getNumberDisc());
        assertEquals(1, players[2].getResourceTotal());
        assertEquals(0, players[3].getResourceTotal());

        assertEquals(List.of(players[2]), robber.victims(players[0], Arrays.asList(players)));
        assertEquals(ResourceType.WOOL, robber.steal(players[0], players[2]));
        assertEquals(0, players[2].getResourceTotal());
        assertEquals(0, players[3].getResourceTotal());
        assertEquals(1, players[0].getResourceCount(ResourceType.WOOL));
    }

    // TC9, F9
    @Test
    public void f9_endsWhenAContinuousRoadReachesFive() {
        Player[] chainPlayers = table(3);
        buildContinuousRoad(playingGame(chainPlayers), chainPlayers[0]);

        Player[] splitPlayers = table(3);
        buildFiveSeparateRoads(playingGame(splitPlayers), splitPlayers[0]);

        Player[] scoredPlayers = table(3);
        keepPlayingAtTenPoints(playingGame(scoredPlayers));
    }

    private static Game playingGame(Player[] players) {
        Game game = new Game(Arrays.asList(players), new Random(1));
        game.startGame();
        GameTestFixtures.completeSetupForTest(game);
        return game;
    }

    private static void buildContinuousRoad(Game game, Player player) {
        List<Vertex> path = GameTestFixtures.boardPath(game.getBoard(), 5);
        GameTestFixtures.addRoadChain(player, path.subList(0, 4));
        payForRoad(game, player);
        game.buildRoad(GameTestFixtures.pathRoad(path, 4));
        assertEquals(4, player.getRoadCount());
        assertEquals(4, game.longestRoadLength(player));
        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertThrows(IllegalStateException.class, game::getWinner);

        payForRoad(game, player);
        game.buildRoad(GameTestFixtures.pathRoad(path, 5));
        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(player, game.getWinner());
    }

    private static void buildFiveSeparateRoads(Game game, Player player) {
        List<Vertex> path = GameTestFixtures.boardPath(game.getBoard(), 6);
        GameTestFixtures.addRoadChain(player, path.subList(0, 3));
        GameTestFixtures.addRoadChain(player, path.subList(4, 7));
        payForRoad(game, player);
        game.buildRoad(GameTestFixtures.pathRoad(path, 3));
        assertEquals(5, player.getRoadCount());
        assertEquals(3, game.longestRoadLength(player));
        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertThrows(IllegalStateException.class, game::getWinner);
    }

    private static void keepPlayingAtTenPoints(Game game) {
        Player player = game.getCurrentPlayer();
        player.addVictoryPoints(GameRules.WINNING_POINTS);
        assertEquals(GameRules.WINNING_POINTS, player.getVictoryPoints());
        assertEquals(0, game.longestRoadLength(player));
        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertThrows(IllegalStateException.class, game::getWinner);
        Player outsider = new Player("Outsider", PlayerColor.WHITE);
        assertThrows(IllegalArgumentException.class, () -> game.endGame(outsider));
        assertEquals(GamePhase.PLAYING, game.getPhase());
    }

    private static void payForRoad(Game game, Player player) {
        supply(game, player, ResourceType.BRICK, 1);
        supply(game, player, ResourceType.LUMBER, 1);
    }

    private static void discard(Robber robber, Player player, ResourceType type, int count) {
        for (int card = 0; card < count; card++) {
            robber.discard(player, type);
        }
    }

    private static void exchangeOreForWoolAtRate(Game game, Player player) {
        int rate = HarborTradeRates.getRate(
            player, ResourceType.ORE, game.getBoard().getHarbors());
        supply(game, player, ResourceType.ORE, rate - 1);
        int ore = player.getResourceCount(ResourceType.ORE);
        int wool = player.getResourceCount(ResourceType.WOOL);
        int bankOre = game.getBank().getResourceCount(ResourceType.ORE);
        int bankWool = game.getBank().getResourceCount(ResourceType.WOOL);
        assertThrows(IllegalStateException.class,
            () -> game.tradeWithBank(player, ResourceType.ORE, ResourceType.WOOL));
        assertEquals(ore, player.getResourceCount(ResourceType.ORE));
        assertEquals(wool, player.getResourceCount(ResourceType.WOOL));
        assertEquals(bankOre, game.getBank().getResourceCount(ResourceType.ORE));
        assertEquals(bankWool, game.getBank().getResourceCount(ResourceType.WOOL));

        supply(game, player, ResourceType.ORE, 1);
        game.tradeWithBank(player, ResourceType.ORE, ResourceType.WOOL);
        assertEquals(0, player.getResourceCount(ResourceType.ORE));
        assertEquals(wool + 1, player.getResourceCount(ResourceType.WOOL));
    }

    private static void supply(Game game, Player player, ResourceType type, int amount) {
        game.getBank().giveResource(type, amount);
        player.addResource(type, amount);
    }

    private static void emptyHand(Player player) {
        for (ResourceType type : ResourceType.values()) {
            int count = player.getResourceCount(type);
            if (count > 0) {
                player.removeResource(type, count);
            }
        }
    }

    private static Edge roadToSettlementSpot(Game game) {
        for (Edge edge : game.legalRoads()) {
            for (Vertex end : edge.getEndpoints()) {
                if (openForSettlement(game, end)) {
                    return edge;
                }
            }
        }
        throw new IllegalStateException("No road reaches a settlement spot");
    }

    private static Vertex settlementEnd(Edge road, Game game) {
        for (Vertex end : road.getEndpoints()) {
            if (openForSettlement(game, end)) {
                return end;
            }
        }
        throw new IllegalStateException("Road has no settlement spot");
    }

    private static boolean openForSettlement(Game game, Vertex vertex) {
        for (Player player : game.getPlayers()) {
            if (holdsBuilding(player, vertex)) {
                return false;
            }
        }
        for (Vertex neighbor : game.getBoard().getAdjacentVertices(vertex)) {
            for (Player player : game.getPlayers()) {
                if (holdsBuilding(player, neighbor)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean holdsBuilding(Player player, Vertex vertex) {
        return player.getSettlementLocations().contains(vertex)
            || player.getCityLocations().contains(vertex);
    }

    private static void holdBrick(Game game, Player[] players, Player buyer) {
        for (Player player : players) {
            if (player != buyer) {
                supply(game, player, ResourceType.BRICK, 1);
            }
        }
    }

    private static DevelopmentCard[] buyFourKinds(Game game, Player buyer) {
        DevelopmentCard knight = null;
        DevelopmentCard plenty = null;
        DevelopmentCard monopoly = null;
        DevelopmentCard victory = null;
        while (stillMissing(knight, plenty, monopoly, victory)) {
            supply(game, buyer, ResourceType.ORE, 1);
            supply(game, buyer, ResourceType.WOOL, 1);
            supply(game, buyer, ResourceType.GRAIN, 1);
            DevelopmentCard card = game.buyDevelopmentCard();
            knight = keep(knight, card, DevelopmentCardType.KNIGHT);
            plenty = keep(plenty, card, DevelopmentCardType.YEAR_OF_PLENTY);
            monopoly = keep(monopoly, card, DevelopmentCardType.MONOPOLY);
            victory = keep(victory, card, DevelopmentCardType.VICTORY_POINT);
        }
        return new DevelopmentCard[] { knight, plenty, monopoly, victory };
    }

    private static boolean stillMissing(DevelopmentCard knight, DevelopmentCard plenty,
            DevelopmentCard monopoly, DevelopmentCard victory) {
        return knight == null || plenty == null || monopoly == null || victory == null;
    }

    private static DevelopmentCard keep(DevelopmentCard kept, DevelopmentCard card,
            DevelopmentCardType type) {
        if (kept == null && card.getType() == type) {
            return card;
        }
        return kept;
    }

    private static void assertUnplayable(DevelopmentCardActions actions, Board board,
            Player buyer, DevelopmentCard[] cards, Hex open) {
        ResourceHand hand = handOf(buyer);
        for (DevelopmentCard card : cards) {
            assertFalse(card.canBePlayed(0));
        }
        assertThrows(IllegalStateException.class,
            () -> actions.playKnight(cards[0], 0, board, open));
        assertThrows(IllegalStateException.class,
            () -> actions.playYearOfPlenty(
                cards[1], 0, hand, ResourceType.LUMBER, ResourceType.LUMBER));
        assertThrows(IllegalStateException.class,
            () -> actions.playMonopoly(cards[2], 0, hand, List.of(), ResourceType.BRICK));
        assertThrows(IllegalStateException.class, () -> cards[3].play(0));
        assertFalse(open.hasRobber());
        for (DevelopmentCard card : cards) {
            assertFalse(card.isPlayed());
        }
    }

    private static void playPlentyWhenBankHasTwo(DevelopmentCardActions actions, Game game,
            Player buyer, DevelopmentCard card) {
        leaveBank(game, ResourceType.LUMBER, 1);
        int before = buyer.getResourceCount(ResourceType.LUMBER);
        int turn = game.getTurnNumber();
        assertThrows(IllegalStateException.class,
            () -> actions.playYearOfPlenty(
                card, turn, handOf(buyer), ResourceType.LUMBER, ResourceType.LUMBER));
        assertFalse(card.isPlayed());
        assertEquals(before, buyer.getResourceCount(ResourceType.LUMBER));
        game.getBank().receiveResource(ResourceType.LUMBER, 1);
        actions.playYearOfPlenty(
            card, turn, handOf(buyer), ResourceType.LUMBER, ResourceType.LUMBER);
        assertTrue(card.isPlayed());
        assertEquals(before + 2, buyer.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, game.getBank().getResourceCount(ResourceType.LUMBER));
    }

    private static void leaveBank(Game game, ResourceType type, int amount) {
        int extra = game.getBank().getResourceCount(type) - amount;
        if (extra > 0) {
            game.getBank().giveResource(type, extra);
        }
    }

    private static void nextTurnFor(Game game, Player player) {
        game.advanceTurn();
        int guard = 0;
        while (game.getCurrentPlayer() != player) {
            game.advanceTurn();
            guard++;
            if (guard > 4) {
                throw new IllegalStateException("Current player did not return");
            }
        }
    }

    private static boolean othersHoldBrick(Player[] players, Player buyer) {
        for (Player player : players) {
            if (player != buyer && player.getResourceCount(ResourceType.BRICK) < 1) {
                return false;
            }
        }
        return true;
    }

    private static void takeEveryBrick(DevelopmentCardActions actions, Game game,
            Player[] players, Player buyer, DevelopmentCard monopoly) {
        int expected = 0;
        for (Player player : players) {
            if (player != buyer) {
                expected += player.getResourceCount(ResourceType.BRICK);
            }
        }
        int before = buyer.getResourceCount(ResourceType.BRICK);
        assertTrue(expected > 0);
        assertEquals(expected, actions.playMonopoly(
            monopoly, game.getTurnNumber(), handOf(buyer), otherHands(players, buyer),
            ResourceType.BRICK));
        assertEquals(before + expected, buyer.getResourceCount(ResourceType.BRICK));
        for (Player player : players) {
            if (player != buyer) {
                assertEquals(0, player.getResourceCount(ResourceType.BRICK));
            }
        }
        assertTrue(monopoly.isPlayed());
    }

    private static List<ResourceHand> otherHands(Player[] players, Player buyer) {
        List<ResourceHand> hands = new ArrayList<>();
        for (Player player : players) {
            if (player != buyer) {
                hands.add(handOf(player));
            }
        }
        return hands;
    }

    private static ResourceHand handOf(Player player) {
        try {
            Field field = Player.class.getDeclaredField("resourceHand");
            field.setAccessible(true);
            return (ResourceHand) field.get(player);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Unable to read hand", ex);
        }
    }

    private static int[] resourceTotals(Player[] players) {
        int[] totals = new int[players.length];
        for (int i = 0; i < players.length; i++) {
            totals[i] = totalResources(players[i]);
        }
        return totals;
    }

    private static Hex hexWithoutRobber(Board board) {
        for (Hex hex : board.getHexes()) {
            if (!hex.hasRobber()) {
                return hex;
            }
        }
        throw new IllegalStateException("No open hex");
    }

    private static void payOnlySettledPlayer(Game game, Player[] players,
            Player settled, int roll) {
        ResourceType resource = hexNumbered(game.getBoard(), roll)
            .getTerrainType().getResource();
        int before = settled.getResourceCount(resource);
        int beforeTotal = totalResources(settled);
        game.distributeResources(roll);
        assertEquals(before + 1, settled.getResourceCount(resource));
        assertEquals(beforeTotal + 1, totalResources(settled));
        assertOthersUnpaid(players, settled);
    }

    private static void assertOthersUnpaid(Player[] players, Player settled) {
        for (Player player : players) {
            if (player != settled) {
                assertEquals(0, totalResources(player));
            }
        }
    }

    private static void settleOn(Player player, Board board, int number) {
        Hex hex = hexNumbered(board, number);
        for (Vertex vertex : board.getVerticesAt(hex)) {
            if (player.getSettlementLocations().contains(vertex)) {
                return;
            }
        }
        player.addIntersection(board.getVerticesAt(hex).get(0), Building.SETTLEMENT);
    }

    private static Hex hexNumbered(Board board, int number) {
        for (Hex hex : board.getHexes()) {
            if (hex.getNumberDisc() == number) {
                return hex;
            }
        }
        throw new IllegalStateException("Missing number token");
    }

    private static Player[] table(int count) {
        Player[] players = new Player[count];
        PlayerColor[] colors = PlayerColor.values();
        for (int i = 0; i < count; i++) {
            players[i] = new Player("P" + i, colors[i % colors.length]);
        }
        return players;
    }

    private static Vertex[] placeSetup(Game game, Player[] players) {
        Vertex[] secondSettlements = new Vertex[players.length];
        int placed = 0;
        while (!game.isSetupFinished()) {
            Player current = game.getSetupPlayer();
            assertEquals(setupPlayer(players, placed), current);
            int before = totalResources(current);
            Vertex site = game.legalSetupSettlements().get(0);
            game.placeSettlement(site);
            if (placed < players.length) {
                assertEquals(before, totalResources(current));
            } else {
                secondSettlements[indexOf(players, current)] = site;
                assertEquals(before + produced(game, site), totalResources(current));
            }
            game.placeRoad(game.legalSetupRoads().get(0));
            placed++;
        }
        assertEquals(players.length * 2, placed);
        return secondSettlements;
    }

    private static Player setupPlayer(Player[] players, int placed) {
        if (placed < players.length) {
            return players[placed];
        }
        return players[players.length * 2 - 1 - placed];
    }

    private static int indexOf(Player[] players, Player player) {
        for (int i = 0; i < players.length; i++) {
            if (players[i] == player) {
                return i;
            }
        }
        throw new IllegalStateException("Player missing");
    }

    private static int produced(Game game, Vertex site) {
        int total = 0;
        for (Hex hex : game.getBoard().getHexesAt(site)) {
            if (hex.getTerrainType() != TerrainType.DESERTS) {
                total++;
            }
        }
        return total;
    }

    private static void assertSecondSettlementPaid(Player player, Game game, Vertex site) {
        for (ResourceType type : ResourceType.values()) {
            assertEquals(countResource(game, site, type), player.getResourceCount(type));
        }
    }

    private static int countResource(Game game, Vertex site, ResourceType type) {
        int total = 0;
        for (Hex hex : game.getBoard().getHexesAt(site)) {
            if (paidResource(hex.getTerrainType()) == type) {
                total++;
            }
        }
        return total;
    }

    private static ResourceType paidResource(TerrainType terrain) {
        if (terrain == TerrainType.FORESTS) {
            return ResourceType.LUMBER;
        }
        if (terrain == TerrainType.HILLS) {
            return ResourceType.BRICK;
        }
        if (terrain == TerrainType.MOUNTAINS) {
            return ResourceType.ORE;
        }
        if (terrain == TerrainType.FIELDS) {
            return ResourceType.GRAIN;
        }
        if (terrain == TerrainType.PASTURES) {
            return ResourceType.WOOL;
        }
        return null;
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

    private static Vertex separateVertex(Board board, Vertex first, Vertex second) {
        for (Vertex vertex : board.getVertices()) {
            if (vertex != first && vertex != second) {
                return vertex;
            }
        }
        throw new IllegalStateException("No separate vertex");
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
