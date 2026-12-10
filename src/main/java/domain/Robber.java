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
        List<Player> victims = new ArrayList<>();
        for (Player player : players) {
            if (player != thief && canBeRobbed(player)) {
                victims.add(player);
            }
        }
        return victims;
    }

    public ResourceType steal(Player thief, Player victim) {
        if (thief == victim) {
            throw new IllegalArgumentException("Error: A player cannot rob themselves");
        }
        ResourceType stolen = victim.removeRandomResource(random);
        thief.addResource(stolen, 1);
        return stolen;
    }

    public void discard(Player player, ResourceType type) {
        if (player.getResourceCount(type) < 1) {
            throw new IllegalStateException("Error: Player has no " + type + " to discard");
        }
        bank.receiveResource(type, 1);
        player.removeResource(type, 1);
    }

    private boolean canBeRobbed(Player player) {
        return player.getResourceTotal() > 0 && hasBuildingOnRobberHex(player);
    }

    private boolean hasBuildingOnRobberHex(Player player) {
        for (Vertex vertex : board.getVerticesAt(board.getRobberHex())) {
            if (player.getSettlementLocations().contains(vertex)
                    || player.getCityLocations().contains(vertex)) {
                return true;
            }
        }
        return false;
    }
}
