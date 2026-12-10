package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public final class Game {

    private static final int MIN_PLAYERS = 3;
    private static final int MAX_PLAYERS = 4;
    private static final int SECOND_SETUP_ROUND = 1;
    private static final int SETUP_ROUNDS = 2;
    private static final int NO_PRODUCTION_ROLL = 7;
    private static final int BANK_TRADE_OFFER = 4;
    private static final int SETTLEMENT_PRODUCTION = 1;
    private static final int CITY_PRODUCTION = 2;
    private static final int MAX_ROADS = 15;
    private static final int MAX_SETTLEMENTS = 5;
    private static final int MAX_CITIES = 4;

    private final List<Player> players;
    private final Board board;
    private final Bank bank;
    private GamePhase phase;
    private int currentPlayerIndex;
    private int turnNumber;
    private int setupIndex;
    private int setupRound;
    private boolean awaitingRoad;
    private Vertex pendingSettlement;

    public Game(List<Player> players) {
        this(players, new Random());
    }

    public Game(List<Player> players, Random random) {
        this(players, new Board(random), new Bank(random));
    }

    Game(List<Player> players, Board board, Bank bank) {
        validatePlayerCount(players);
        this.players = List.copyOf(players);
        this.board = board;
        this.bank = bank;
        this.phase = GamePhase.NOT_STARTED;
        this.currentPlayerIndex = 0;
    }

    private static void validatePlayerCount(List<Player> players) {
        if (players.size() < MIN_PLAYERS) {
            throw new IllegalArgumentException(
                "Error: Game must have at least " + MIN_PLAYERS + " players");
        }
        if (players.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                "Error: Game cannot have more than " + MAX_PLAYERS + " players");
        }
    }

    public void startGame() {
        if (phase == GamePhase.NOT_STARTED) {
            this.phase = GamePhase.SETUP;
        } else {
            throw new IllegalStateException("Error: Game has already started");
        }
    }

    public GamePhase getPhase() {
        return this.phase;
    }

    public Board getBoard() {
        return board;
    }

    public Bank getBank() {
        return bank;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Player getCurrentPlayer() {
        if (phase == GamePhase.NOT_STARTED || phase == GamePhase.SETUP) {
            return null;
        }
        return this.players.get(this.currentPlayerIndex);
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    public void advanceTurn() {
        if (phase == GamePhase.PLAYING) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            turnNumber++;
        } else {
            throw new IllegalStateException("Error: Cannot advance turn in current phase");
        }
    }

    public void endGame(Player winner) {
        validateWinner(winner);

        if (phase == GamePhase.PLAYING) {
            this.phase = GamePhase.FINISHED;
            this.currentPlayerIndex = players.indexOf(winner);
        } else {
            throw new IllegalStateException("Error: Cannot end game in current phase");
        }
    }

    private void validateWinner(Player winner) {
        if (!players.contains(winner)) {
            throw new IllegalArgumentException("Error: Winner must be a player in this game");
        }
    }

    public Player getWinner() {
        if (phase == GamePhase.FINISHED) {
            return this.players.get(this.currentPlayerIndex);
        } else {
            return null;
        }
    }

    public Player getSetupPlayer() {
        return roundOrder().get(setupIndex);
    }

    public boolean isSetupFinished() {
        return phase == GamePhase.SETUP && setupRound >= SETUP_ROUNDS;
    }

    public List<Vertex> legalSetupSettlements() {
        if (!canPlaceSetupPieces() || awaitingRoad) {
            return List.of();
        }

        List<Vertex> sites = new ArrayList<>();

        for (Vertex vertex : board.getVertices()) {
            if (!tooClose(vertex)) {
                sites.add(vertex);
            }
        }

        return sites;
    }

    public List<Edge> legalSetupRoads() {
        if (!canPlaceSetupPieces() || !awaitingRoad) {
            return List.of();
        }

        List<Edge> sites = new ArrayList<>();

        for (Edge edge : board.getEdges()) {
            if (touches(edge, pendingSettlement) && !roadTaken(edge)) {
                sites.add(edge);
            }
        }

        return sites;
    }

    public void placeSettlement(Vertex vertex) {
        if (phase != GamePhase.SETUP) {
            throw new IllegalStateException(
                "Error: No setup placement is waiting");
        }

        if (isSetupFinished()) {
            throw new IllegalStateException(
                "Error: Setup placements are already finished");
        }

        if (awaitingRoad) {
            throw new IllegalStateException(
                "Error: Place a road before placing another settlement");
        }

        if (vertex == null || !board.getVertices().contains(vertex)) {
            throw new IllegalArgumentException(
                "Error: Vertex does not belong to this board");
        }

        if (tooClose(vertex)) {
            throw new IllegalArgumentException(
                "Error: Settlement violates the distance rule");
        }

        Player player = getSetupPlayer();

        player.addIntersection(vertex, Building.SETTLEMENT);
        player.addVictoryPoints(1);

        grantStartingResources(player, vertex);

        pendingSettlement = vertex;
        awaitingRoad = true;
    }

    public void placeRoad(Edge edge) {
        if (!awaitingRoad) {
            throw new IllegalStateException(
                "Error: Place a settlement before placing a road");
        }

        if (edge == null || !board.getEdges().contains(edge)) {
            throw new IllegalArgumentException(
                "Error: Edge does not belong to this board");
        }

        if (!touches(edge, pendingSettlement)) {
            throw new IllegalArgumentException(
                "Error: Road must connect to the new settlement");
        }

        if (roadTaken(edge)) {
            throw new IllegalArgumentException(
                "Error: Road edge is already occupied");
        }

        getSetupPlayer().addRoad(edge);

        awaitingRoad = false;
        pendingSettlement = null;

        advanceSetup();
    }

    private List<Player> roundOrder() {
        if (setupRound != SECOND_SETUP_ROUND) {
            return players;
        }
        List<Player> reverse = new ArrayList<>(players);
        Collections.reverse(reverse);
        return reverse;
    }

    private void advanceSetup() {
        setupIndex = setupIndex + 1;
        if (setupIndex >= players.size()) {
            setupRound = setupRound + 1;
            setupIndex = 0;
        }
    }

    private void grantStartingResources(Player player, Vertex vertex) {
        if (setupRound != SECOND_SETUP_ROUND) {
            return;
        }
        for (Hex hex : board.getHexesAt(vertex)) {
            ResourceType type = resourceOf(hex.getTerrainType());
            if (type != null) {
                bank.giveResource(type, 1);
                player.addResource(type, 1);
            }
        }
    }

    private static ResourceType resourceOf(TerrainType terrain) {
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

    private boolean tooClose(Vertex vertex) {
        if (occupied(vertex)) {
            return true;
        }
        for (Vertex neighbor : board.getAdjacentVertices(vertex)) {
            if (occupied(neighbor)) {
                return true;
            }
        }
        return false;
    }

    private boolean occupied(Vertex vertex) {
        for (Player player : players) {
            if (hasBuildingAt(player, vertex)) {
                return true;
            }
        }

        return false;
    }

    private static boolean hasBuildingAt(Player player, Vertex vertex) {
        return player.getSettlementLocations().contains(vertex)
            || player.getCityLocations().contains(vertex);
    }

    private static boolean touches(Edge edge, Vertex vertex) {
        return edge.getEndpoints().get(0).equals(vertex)
            || edge.getEndpoints().get(1).equals(vertex);
    }

    public void distributeResources(int roll) {
        if (roll == NO_PRODUCTION_ROLL) {
            return;
        }

        Map<ResourceType, Map<Player, Integer>> claims =
            new EnumMap<>(ResourceType.class);

        for (Hex hex : board.getHexesProducingResource(roll)) {
            collectHexClaims(hex, claims);
        }

        for (Map.Entry<ResourceType, Map<Player, Integer>> entry
                : claims.entrySet()) {
            payClaims(entry.getKey(), entry.getValue());
        }
    }

    private void collectHexClaims(Hex hex,
        Map<ResourceType, Map<Player, Integer>> claims) {
        ResourceType type = resourceOf(hex.getTerrainType());

        if (type == null) {
            return;
        }

        for (Vertex vertex : board.getVerticesAt(hex)) {
            collectVertexClaim(vertex, type, claims);
        }
    }

    private void collectVertexClaim(Vertex vertex, ResourceType type,
            Map<ResourceType, Map<Player, Integer>> claims) {
        for (Player player : players) {
            int amount = productionAmount(player, vertex);

            if (amount > 0) {
                claims.computeIfAbsent(type, key -> new LinkedHashMap<>())
                    .merge(player, amount, Integer::sum);
                return;
            }
        }
    }

    private void payClaims(ResourceType type,
        Map<Player, Integer> claims) {
        int total = claims.values().stream()
            .mapToInt(Integer::intValue)
            .sum();

        if (!bank.hasResource(type, total)) {
            if (claims.size() == 1) {
                payRemainingResources(type, claims);
            }
            return;
        }

        for (Map.Entry<Player, Integer> claim : claims.entrySet()) {
            payResource(claim.getKey(), type, claim.getValue());
        }
    }

    private void payRemainingResources(ResourceType type,
        Map<Player, Integer> claims) {
        int remaining = bank.getResourceCount(type);

        if (remaining > 0) {
            Player player = claims.keySet().iterator().next();
            payResource(player, type, remaining);
        }
    }

    private void payResource(Player player,
        ResourceType type, int amount) {
        bank.giveResource(type, amount);
        player.addResource(type, amount);
    }

    private void validatePurchase(Player player, PurchaseType type) {
        for (Map.Entry<ResourceType, Integer> cost
                : GameRules.costOf(type).entrySet()) {

            if (player.getResourceCount(cost.getKey()) < cost.getValue()) {
                throw new IllegalStateException(
                    "Error: Player cannot afford " + type);
            }

            if (bank.getResourceCount(cost.getKey()) + cost.getValue()
                    > Bank.RESOURCE_SUPPLY) {
                throw new IllegalStateException(
                    "Error: Bank cannot receive payment");
            }
        }
    }

    private void payForPurchase(Player player, PurchaseType type) {
        validatePurchase(player, type);

        for (Map.Entry<ResourceType, Integer> cost
                : GameRules.costOf(type).entrySet()) {

            pay(player, cost.getKey(), cost.getValue());
        }
    }
        
    private int productionAmount(Player player, Vertex vertex) {
        if (player.getSettlementLocations().contains(vertex)) {
            return SETTLEMENT_PRODUCTION;
        }

        if (player.getCityLocations().contains(vertex)) {
            return CITY_PRODUCTION;
        }

        return 0;
    }

    public List<Edge> legalRoads() {
        List<Vertex> anchors = roadAnchors(getCurrentPlayer());
        List<Edge> sites = new ArrayList<>();
        for (Edge edge : board.getEdges()) {
            if (!roadTaken(edge) && touchesAny(edge, anchors)) {
                sites.add(edge);
            }
        }
        return sites;
    }

    private List<Vertex> roadAnchors(Player player) {
        List<Vertex> anchors =
            new ArrayList<>(player.getSettlementLocations());

        anchors.addAll(player.getCityLocations());

        for (Edge road : player.getRoadLocations()) {
            for (Vertex endpoint : road.getEndpoints()) {
                if (!blockedByOpponentBuilding(player, endpoint)) {
                    anchors.add(endpoint);
                }
            }
        }

        return anchors;
    }

    public List<Vertex> legalSettlements() {
        List<Vertex> sites = new ArrayList<>();
        List<Vertex> boardVertices = board.getVertices();

        for (Edge road : getCurrentPlayer().getRoadLocations()) {
            for (Vertex end : road.getEndpoints()) {
                if (boardVertices.contains(end)
                        && !tooClose(end)
                        && !sites.contains(end)) {
                    sites.add(end);
                }
            }
        }

        return sites;
    }

    private boolean roadTaken(Edge edge) {
        for (Player player : players) {
            if (player.getRoadLocations().contains(edge)) {
                return true;
            }
        }
        return false;
    }

    private static boolean touchesAny(Edge edge, List<Vertex> vertices) {
        for (Vertex vertex : vertices) {
            if (touches(edge, vertex)) {
                return true;
            }
        }
        return false;
    }

    public void buildRoad(Edge edge) {
        validatePlayingPhase();

        if (!legalRoads().contains(edge)) {
            throw new IllegalArgumentException(
                "Error: Road must connect to your own pieces");
        }

        Player player = getCurrentPlayer();

        if (player.getRoadCount() >= MAX_ROADS) {
            throw new IllegalStateException(
                "Error: Player has reached maximum road count");
        }

        payForPurchase(player, PurchaseType.ROAD);

        player.addRoad(edge);

        if (longestRoadLength(player) >= GameRules.MIN_LONGEST_ROAD) {
            endGame(player);
        }
    }

    public int longestRoadLength(Player player) {
        if (!players.contains(player)) {
            throw new IllegalArgumentException(
                "Error: Player must be in this game");
        }
        List<Edge> roads = player.getRoadLocations();
        int longest = 0;
        for (Edge road : roads) {
            for (Vertex start : road.getEndpoints()) {
                longest = Math.max(longest,
                    extendRoad(start, roads, new HashSet<>()));
            }
        }
        return longest;
    }

    private static int extendRoad(Vertex end, List<Edge> roads, Set<Edge> used) {
        int longest = 0;
        for (Edge road : roads) {
            if (!used.contains(road) && touches(road, end)) {
                used.add(road);
                longest = Math.max(longest,
                    1 + extendRoad(otherEnd(road, end), roads, used));
                used.remove(road);
            }
        }
        return longest;
    }

    private static Vertex otherEnd(Edge road, Vertex end) {
        List<Vertex> ends = road.getEndpoints();
        return ends.get(0).equals(end) ? ends.get(1) : ends.get(0);
    }


    public void buildSettlement(Vertex vertex) {
        validatePlayingPhase();

        if (!legalSettlements().contains(vertex)) {
            throw new IllegalArgumentException(
                "Error: Settlement is not a legal spot");
        }

        Player player = getCurrentPlayer();

        if (player.getSettlementCount() >= MAX_SETTLEMENTS) {
            throw new IllegalStateException(
                "Error: Player has reached maximum settlement count");
        }

        payForPurchase(player, PurchaseType.SETTLEMENT);

        player.addIntersection(vertex, Building.SETTLEMENT);
        player.addVictoryPoints(1);
    }


    private boolean blockedByOpponentBuilding(
            Player player, Vertex vertex) {

        for (Player opponent : players) {
            if (opponent != player && hasBuildingAt(opponent, vertex)) {
                return true;
            }
        }

        return false;
    }

    public void buildCity(Vertex vertex) {
        validatePlayingPhase();

        Player player = getCurrentPlayer();

        if (vertex == null
                || !player.getSettlementLocations().contains(vertex)) {
            throw new IllegalArgumentException(
                "Error: Player must own a settlement at this vertex");
        }

        if (player.getCityCount() >= MAX_CITIES) {
            throw new IllegalStateException(
                "Error: Player has reached maximum city count");
        }

        payForPurchase(player, PurchaseType.CITY);

        player.addIntersection(vertex, Building.CITY);
        player.addVictoryPoints(1);
    }

    private void validatePlayingPhase() {
        if (phase != GamePhase.PLAYING) {
            throw new IllegalStateException(
                "Error: Game is not in the playing phase");
        }
    }

    public void trade(Player giver, ResourceType give, int giveAmount,
            Player receiver, ResourceType receive, int receiveAmount) {
        if (!players.contains(giver)) {
            throw new IllegalArgumentException("Error: Giver must be a player in this game");
        }
        if (giveAmount < 1) {
            throw new IllegalArgumentException("Error: Trade amount must be at least 1");
        }
        if (giver.getResourceCount(give) < giveAmount
                || receiver.getResourceCount(receive) < receiveAmount) {
            throw new IllegalStateException("Error: Player cannot afford this trade");
        }
        giver.removeResource(give, giveAmount);
        receiver.addResource(give, giveAmount);
        receiver.removeResource(receive, receiveAmount);
        giver.addResource(receive, receiveAmount);
    }

    public void tradeWithBank(Player player, ResourceType offer, ResourceType request) {
        if (player.getResourceCount(offer) < BANK_TRADE_OFFER
                || bank.getResourceCount(request) < 1
                || bank.getResourceCount(offer) + BANK_TRADE_OFFER > Bank.RESOURCE_SUPPLY) {
            throw new IllegalStateException("Error: Player cannot afford this trade");
        }
        player.removeResource(offer, BANK_TRADE_OFFER);
        bank.receiveResource(offer, BANK_TRADE_OFFER);
        bank.giveResource(request, 1);
        player.addResource(request, 1);
    }

    public DevelopmentCard buyDevelopmentCard() {
        validatePlayingPhase();

        if (bank.getDevelopmentCardCount() == 0) {
            throw new IllegalStateException("Error: No development cards left");
        }

        Player player = getCurrentPlayer();
        payForPurchase(player, PurchaseType.DEVELOPMENT_CARD);
        DevelopmentCard card = bank.drawDevelopmentCard(turnNumber);
        player.addDevelopmentCard(card);
        return card;
    }

    private void pay(Player player, ResourceType type, int amount) {
        player.removeResource(type, amount);
        bank.receiveResource(type, amount);
    }

    public void completeSetup() {
        if (!isSetupFinished()) {
            throw new IllegalStateException(
                "Error: Cannot complete setup before all placements are finished");
        }

        this.phase = GamePhase.PLAYING;
    }

    private boolean canPlaceSetupPieces() {
        return phase == GamePhase.SETUP && !isSetupFinished();
    }
}
