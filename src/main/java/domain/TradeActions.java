package domain;

import java.util.List;

public class TradeActions {

    private final List<Player> players;

    public TradeActions(List<Player> players) {
        this.players = List.copyOf(players);
    }


    public void trade(Player giver, ResourceType give,
        int giveAmount, Player receiver,
        ResourceType receive, int receiveAmount) {

        validateParticipant(giver, "Giver");
        validateParticipant(receiver, "Receiver");

        if (giver == receiver) {
            throw new IllegalArgumentException("Error: Players cannot trade with themselves");
        }

        if (giveAmount < 1 || receiveAmount < 1) {
            throw new IllegalArgumentException(
                "Error: Trade amount must be at least 1");
        }

        if (giver.getResourceCount(give) < giveAmount
                || receiver.getResourceCount(receive) < receiveAmount) {
            throw new IllegalStateException(
                "Error: Player cannot afford this trade");
        }

        giver.removeResource(give, giveAmount);
        receiver.addResource(give, giveAmount);
        receiver.removeResource(receive, receiveAmount);
        giver.addResource(receive, receiveAmount);
    }

    public void tradeWithBank(Player player, ResourceType offer,
        ResourceType request, Bank bank, List<Harbor> harbors) {

        validateParticipant(player, "Player");

        if (offer == request) {
            throw new IllegalArgumentException(
                "Error: Cannot trade the same resource type");
        }

        int rate = HarborTradeRates.getRate(player, offer, harbors);

        if (player.getResourceCount(offer) < rate
                || bank.getResourceCount(request) < 1
                || bank.getResourceCount(offer) + rate
                    > Bank.RESOURCE_SUPPLY) {
            throw new IllegalStateException(
                "Error: Insufficient resources for bank trade");
        }

        player.removeResource(offer, rate);
        bank.receiveResource(offer, rate);
        bank.giveResource(request, 1);
        player.addResource(request, 1);
    }

    public void tradeWithBank(Player player, ResourceType offer,
        ResourceType request, Bank bank) {

        tradeWithBank(player, offer, request, bank, List.of());
    }

    private void validateParticipant(Player player, String role) {
        if (!players.contains(player)) {
            throw new IllegalArgumentException(
                "Error: " + role + " must be a player in this game");
        }
    }
}
