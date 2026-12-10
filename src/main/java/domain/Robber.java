package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class Robber {

    private final Board board;
    private final Bank bank;
    private final Random random;

    public Robber(Board board, Bank bank, Random random) {
        this.board = board;
        this.bank = bank;
        this.random = random;
    }

    public List<Hex> movableHexes() {
        List<Hex> hexes = new ArrayList<>(board.getHexes());
        hexes.remove(board.getRobberHex());
        return hexes;
    }

    public void moveTo(Hex hex) {
        board.moveRobber(hex);
    }

    public List<Player> victims(Player thief, List<Player> players) {
        return new ArrayList<>();
    }
}
