package domain;

import java.util.List;

public class TradeActions {

    private static final int BANK_TRADE_OFFER = 4;
    private final List<Player> players;

    public TradeActions(List<Player> players) {
        this.players = List.copyOf(players);
    }


    public void trade(Player giver, ResourceType give,
        int giveAmount, Player receiver,
        ResourceType receive, int receiveAmount) {

        validateParticipant(giver);
        validateParticipant(receiver);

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

    public void tradeWithBank(Player player,
            ResourceType offer, ResourceType request, Bank bank) {
            
        validateParticipant(player);

        if (offer == request) {
            throw new IllegalArgumentException(
                "Error: Offered and requested resources must differ");
        }

        if (player.getResourceCount(offer) < BANK_TRADE_OFFER
                || bank.getResourceCount(request) < 1
                || bank.getResourceCount(offer) + BANK_TRADE_OFFER
                    > Bank.RESOURCE_SUPPLY) {
            throw new IllegalStateException(
                "Error: Player cannot afford this trade");
        }

        player.removeResource(offer, BANK_TRADE_OFFER);
        bank.receiveResource(offer, BANK_TRADE_OFFER);
        bank.giveResource(request, 1);
        player.addResource(request, 1);
    }

    private void validateParticipant(Player player) {
        if (!players.contains(player)) {
            throw new IllegalArgumentException(
                "Error: Giver must be a player in this game");
        }
    }
}
