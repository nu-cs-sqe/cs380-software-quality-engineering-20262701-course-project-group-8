package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class SetupRounds {

    private static final int SECOND_ROUND = 1;
    private static final int ROUNDS = 2;

    private final List<Player> players;
    private int index;
    private int round;
    private Vertex pendingSettlement;

    SetupRounds(List<Player> players) {
        this.players = List.copyOf(players);
    }

    Player currentPlayer() {
        return roundOrder().get(index);
    }

    boolean isFinished() {
        return round >= ROUNDS;
    }

    boolean isSecondRound() {
        return round == SECOND_ROUND;
    }

    boolean isAwaitingRoad() {
        return pendingSettlement != null;
    }

    Vertex pendingSettlement() {
        return pendingSettlement;
    }

    void settlementPlaced(Vertex vertex) {
        pendingSettlement = vertex;
    }

    void roadPlaced() {
        pendingSettlement = null;
        index++;
        if (index >= players.size()) {
            round++;
            index = 0;
        }
    }

    private List<Player> roundOrder() {
        if (round != SECOND_ROUND) {
            return players;
        }
        List<Player> reverse = new ArrayList<>(players);
        Collections.reverse(reverse);
        return reverse;
    }
}
