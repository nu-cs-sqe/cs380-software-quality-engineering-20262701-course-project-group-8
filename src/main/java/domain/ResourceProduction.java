package domain;

import java.util.List;

final class ResourceProduction {

    private static final int SETTLEMENT_PRODUCTION = 1;
    private static final int CITY_PRODUCTION = 2;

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
            int amount = productionAmount(player, vertex);

            if (amount > 0) {
                bank.giveResource(type, amount);
                player.addResource(type, amount);
            }
        }
    }

    private static int productionAmount(Player player, Vertex vertex) {
        if (player.getSettlementLocations().contains(vertex)) {
            return SETTLEMENT_PRODUCTION;
        }

        if (player.getCityLocations().contains(vertex)) {
            return CITY_PRODUCTION;
        }

        return 0;
    }
}
