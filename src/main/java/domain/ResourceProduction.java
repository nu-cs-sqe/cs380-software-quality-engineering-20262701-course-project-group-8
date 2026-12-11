package domain;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    void grantStartingResources(Player player, Vertex vertex) {
        for (Hex hex : board.getHexesAt(vertex)) {
            TerrainType terrain = hex.getTerrainType();
            if (terrain.producesResource()) {
                payResource(player, terrain.getResource(), 1);
            }
        }
    }

    private void collectHexClaims(Hex hex,
            Map<ResourceType, Map<Player, Integer>> claims) {
        ResourceType type = hex.getTerrainType().getResource();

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

    private static int productionAmount(Player player, Vertex vertex) {
        if (player.getSettlementLocations().contains(vertex)) {
            return SETTLEMENT_PRODUCTION;
        }

        if (player.getCityLocations().contains(vertex)) {
            return CITY_PRODUCTION;
        }

        return 0;
    }

    private void payClaims(ResourceType type, Map<Player, Integer> claims) {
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

    private void payResource(Player player, ResourceType type, int amount) {
        bank.giveResource(type, amount);
        player.addResource(type, amount);
    }
}
