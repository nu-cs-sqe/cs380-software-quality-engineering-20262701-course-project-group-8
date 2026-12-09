package domain;

import java.util.List;

public final class HarborTradeRates {

    private static final int STANDARD_RATE = 4;
    private static final int GENERAL_RATE = 3;

    private HarborTradeRates() {}

    public static int getRate(Player player,
        ResourceType offer, List<Harbor> harbors
    ) {
        for (Harbor harbor : harbors) {
            if (harbor.getType() == HarborType.GENERAL
                    && hasAccess(player, harbor)) {
                return GENERAL_RATE;
            }
        }
        return STANDARD_RATE;
    }

    private static boolean hasAccess(Player player, Harbor harbor) {
        for (Vertex vertex : harbor.getEdge().getEndpoints()) {
            if (player.getSettlementLocations().contains(vertex)
                || player.getCityLocations().contains(vertex)) {
                return true;
            }
        }
        return false;
    }
}
