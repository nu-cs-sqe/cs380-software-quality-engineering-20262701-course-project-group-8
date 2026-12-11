package domain;

import java.util.List;

public final class DevelopmentCardActions {
    private final GameRules rules;
    private final Bank bank;

    public DevelopmentCardActions(GameRules rules, Bank bank) {
        this.rules = rules;
        this.bank = bank;
    }

    public DevelopmentCard buyDevelopmentCard(ResourceHand hand, int currentTurn) {
        if (currentTurn < 0) {
            throw new IllegalArgumentException("Error: currentTurn must be >= 0");
        }
        if (bank.getDevelopmentCardCount() == 0) {
            throw new IllegalStateException(Bank.NO_DEVELOPMENT_CARDS_MESSAGE);
        }
        rules.payCost(hand, bank, PurchaseType.DEVELOPMENT_CARD);
        return bank.drawDevelopmentCard(currentTurn);
    }

    public void playYearOfPlenty(DevelopmentCard card, int currentTurn, ResourceHand hand, 
        ResourceType first, ResourceType second) {
        if (card.getType() != DevelopmentCardType.YEAR_OF_PLENTY) {
            throw new IllegalArgumentException("Error: Card is not YEAR_OF_PLENTY");
        }
        if (!card.canBePlayed(currentTurn)) {
            throw new IllegalStateException(DevelopmentCard.CANNOT_PLAY_THIS_TURN);
        }
        int firstNeeded = first == second ? 2 : 1;
        if (!bank.hasResource(first, firstNeeded) || !bank.hasResource(second, 1)) {
            throw new IllegalStateException("Error: Bank does not have enough resources");
        }

        bank.giveResource(first, 1);
        hand.add(first, 1);
        bank.giveResource(second, 1);
        hand.add(second, 1);
        card.play(currentTurn);
    }

    public int playMonopoly(DevelopmentCard card, int currentTurn, ResourceHand hand, 
        List<ResourceHand> otherHands, ResourceType type) {
        if (card.getType() != DevelopmentCardType.MONOPOLY) {
            throw new IllegalArgumentException("Error: Card is not MONOPOLY");
        }
        if (!card.canBePlayed(currentTurn)) {
            throw new IllegalStateException(DevelopmentCard.CANNOT_PLAY_THIS_TURN);
        }
        if (otherHands.contains(hand)) {
            throw new IllegalArgumentException("Error: otherHands must not contain hand");
        }

        int total = 0;
        for (ResourceHand other : otherHands) {
            int count = other.getCount(type);
            if (count > 0) {
                other.remove(type, count);
                hand.add(type, count);
                total += count;
            }
        }
        card.play(currentTurn);
        return total;
    }

    public void playKnight(DevelopmentCard card, int currentTurn, Board board, Hex target) {
        if (card.getType() != DevelopmentCardType.KNIGHT) {
            throw new IllegalArgumentException("Error: Card is not KNIGHT");
        }
        if (!card.canBePlayed(currentTurn)) {
            throw new IllegalStateException(DevelopmentCard.CANNOT_PLAY_THIS_TURN);
        }
        board.moveRobber(target);
        card.play(currentTurn);
    }

    public int countVictoryPoints(List<DevelopmentCard> cards) {
        int points = 0;
        for (DevelopmentCard card : cards) {
            if (card.isVictoryPoint()) {
                points++;
            }
        }
        return points;
    }
}