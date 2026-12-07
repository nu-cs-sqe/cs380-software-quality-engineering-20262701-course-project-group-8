package domain;

public package domain;

import java.lang.reflect.Field;

public final class GameTestFixtures {

    private GameTestFixtures() {
    }

    public static void completeSetupForTest(Game game) {
        if (game.getPhase() != GamePhase.SETUP) {
            throw new IllegalStateException(
                "Test game must be in SETUP");
        }

        try {
            Field field = Game.class.getDeclaredField("setupRound");
            field.setAccessible(true);
            field.setInt(game, 2);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(
                "Unable to initialize test game", e);
        }

        game.completeSetup();
    }
}