package domain;

import static domain.GameTestFixtures.completeSetupForTest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameRobberTest {

    private Player a;
    private Player b;
    private Game game;
    private Hex desert;

    @BeforeEach
    public void setUp() {
        a = new Player("A", PlayerColor.RED);
        b = new Player("B", PlayerColor.BLUE);
        game = new Game(List.of(a, b, new Player("C", PlayerColor.ORANGE)),
            new Random(0));
        game.startGame();
        completeSetupForTest(game);
        desert = game.getBoard().getRobberHex();
    }

    // TC159
    @Test
    public void robberMovableHexes_robberOnDesert_returnsEveryOtherHex() {
        List<Hex> expected = new ArrayList<>(game.getBoard().getHexes());
        expected.remove(desert);

        assertEquals(expected, game.robberMovableHexes());
        assertEquals(18, game.robberMovableHexes().size());
    }

    private Hex firstHexWithoutRobber() {
        return game.robberMovableHexes().get(0);
    }

    // TC160
    @Test
    public void moveRobber_anotherBoardHex_movesRobberThere() {
        Hex target = firstHexWithoutRobber();

        game.moveRobber(target);

        assertTrue(target.hasRobber());
        assertFalse(desert.hasRobber());
    }
}
