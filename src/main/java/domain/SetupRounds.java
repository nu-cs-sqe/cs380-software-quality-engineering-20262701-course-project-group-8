package domain;

import java.util.List;

final class SetupRounds {

    private final List<Player> players;

    SetupRounds(List<Player> players) {
        this.players = List.copyOf(players);
    }

    Player currentPlayer() {
        return players.get(0);
    }

    void settlementPlaced(Vertex vertex) {
    }

    void roadPlaced() {
    }
}
