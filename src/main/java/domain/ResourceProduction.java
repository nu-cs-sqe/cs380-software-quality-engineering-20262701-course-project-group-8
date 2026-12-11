package domain;

import java.util.List;

final class ResourceProduction {

    private final Board board;
    private final Bank bank;
    private final List<Player> players;

    ResourceProduction(Board board, Bank bank, List<Player> players) {
        this.board = board;
        this.bank = bank;
        this.players = List.copyOf(players);
    }

    void distribute(int roll) {
        for (Hex hex : board.getHexesProducingResource(roll)) {
            ResourceType type = hex.getTerrainType().getResource();
            for (Vertex vertex : board.getVerticesAt(hex)) {
                payOwner(vertex, type);
            }
        }
    }

    private void payOwner(Vertex vertex, ResourceType type) {
        for (Player player : players) {
            if (player.getSettlementLocations().contains(vertex)) {
                bank.giveResource(type, 1);
                player.addResource(type, 1);
            }
        }
    }
}
