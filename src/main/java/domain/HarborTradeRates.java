package domain;

import java.util.List;

public final class HarborTradeRates {

    private static final int STANDARD_RATE = 4;
    private static final int GENERAL_RATE = 3;
    private static final int SPECIFIC_RATE = 2;

    private HarborTradeRates() {}

    public static int getRate(Player player,
        ResourceType offer, List<Harbor> harbors
    ) {
        int rate = STANDARD_RATE;
        for (Harbor harbor : harbors) {
            if (!hasAccess(player, harbor)) {
                continue;
            }

            if (harbor.getType().matches(offer)) {
                return SPECIFIC_RATE;
            }

            if (harbor.getType() == HarborType.GENERAL) {
                rate = Math.min(rate, GENERAL_RATE);
            }
        }
        return rate;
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
