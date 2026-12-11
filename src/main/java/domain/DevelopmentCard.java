package domain;

public final class DevelopmentCard {
    public static final String CANNOT_PLAY_THIS_TURN =
        "Error: Card cannot be played this turn";

    private final DevelopmentCardType type;
    private final int turnPurchased;
    private boolean played;

    public DevelopmentCard(DevelopmentCardType type, int turnPurchased) {
        this.type = type;
        this.turnPurchased = turnPurchased;
        if (turnPurchased < 0) {
            throw new IllegalArgumentException("Error: turnPurchased must be >= 0");
        }
    }

    public DevelopmentCardType getType() {
        return type;
    }

    public boolean isVictoryPoint() {
        return type == DevelopmentCardType.VICTORY_POINT;
    }

    public boolean isPlayed() {
        return played;
    }

    public boolean canBePlayed(int currentTurn) {
        if (currentTurn < turnPurchased) {
            throw new IllegalArgumentException("Error: currentTurn must be >= turnPurchased");
        }
        return !played && !isVictoryPoint() && currentTurn > turnPurchased;
    }

    public void play(int currentTurn) {
        if (!canBePlayed(currentTurn)) {
            throw new IllegalStateException(CANNOT_PLAY_THIS_TURN);
        }
        played = true;
    }
}
