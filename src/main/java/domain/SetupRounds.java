package domain;

import java.util.List;

final class SetupRounds {

    private final List<Player> players;
    private int index;

    SetupRounds(List<Player> players) {
        this.players = List.copyOf(players);
    }

    Player currentPlayer() {
        return players.get(index);
    }

    void settlementPlaced(Vertex vertex) {
    }

    void roadPlaced() {
        index++;
    }
}
