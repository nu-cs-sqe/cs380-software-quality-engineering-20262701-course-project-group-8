package domain;

import java.util.ArrayList;
import java.util.List;

public final class Game {

    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 4;

    private final List<Player> players;
    private final Board board;
    private final Bank bank;
    private GamePhase phase;
    private int currentPlayerIndex;
    private int setupIndex;
    private boolean awaitingRoad;
    private Vertex pendingSettlement;

    public Game(List<Player> players) {
        this(players, null, null);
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
            throw new IllegalArgumentException("Error: Game must have at least 2 players");
        }
        if (players.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException("Error: Game cannot have more than 4 players");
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

    public Player getCurrentPlayer() {
        if (phase == GamePhase.NOT_STARTED || phase == GamePhase.SETUP) {
            return null;
        }
        return this.players.get(this.currentPlayerIndex);
    }

    public void advanceTurn() {
        if (phase == GamePhase.PLAYING) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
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
        return players.get(setupIndex);
    }

    public List<Vertex> legalSetupSettlements() {
        List<Vertex> sites = new ArrayList<>();
        for (Vertex vertex : board.getVertices()) {
            if (!tooClose(vertex)) {
                sites.add(vertex);
            }
        }
        return sites;
    }

    public List<Edge> legalSetupRoads() {
        List<Edge> sites = new ArrayList<>();
        for (Edge edge : board.getEdges()) {
            if (touches(edge, pendingSettlement)) {
                sites.add(edge);
            }
        }
        return sites;
    }

    public void placeSettlement(Vertex vertex) {
        if (phase != GamePhase.SETUP) {
            throw new IllegalStateException("Error: No setup placement is waiting");
        }
        if (vertex == null || !board.getVertices().contains(vertex)) {
            throw new IllegalArgumentException("Error: Vertex does not belong to this board");
        }
        if (tooClose(vertex)) {
            throw new IllegalArgumentException("Error: Settlement violates the distance rule");
        }
        Player player = getSetupPlayer();
        player.addIntersection(vertex, Building.SETTLEMENT);
        player.addVictoryPoints(1);
        pendingSettlement = vertex;
        awaitingRoad = true;
    }

    public void placeRoad(Edge edge) {
        if (!awaitingRoad) {
            throw new IllegalStateException("Error: Place a settlement before placing a road");
        }
        if (edge == null || !touches(edge, pendingSettlement)) {
            throw new IllegalArgumentException("Error: Road must connect to the new settlement");
        }
        getSetupPlayer().addRoad(edge);
        awaitingRoad = false;
        pendingSettlement = null;
        setupIndex = setupIndex + 1;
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
            if (player.getSettlementLocations().contains(vertex)) {
                return true;
            }
        }
        return false;
    }

    private static boolean touches(Edge edge, Vertex vertex) {
        return edge.getEndpoints().get(0).equals(vertex)
            || edge.getEndpoints().get(1).equals(vertex);
    }

    public void completeSetup() {
        if (phase == GamePhase.SETUP) {
            this.phase = GamePhase.PLAYING;
        } else {
            throw new IllegalStateException("Error: Cannot complete setup in current phase");
        }
    }

}
