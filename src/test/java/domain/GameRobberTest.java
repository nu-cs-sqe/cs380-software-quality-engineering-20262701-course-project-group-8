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

    private Hex robberOnSettlementOfB() {
        Hex target = firstHexWithoutRobber();
        game.moveRobber(target);
        b.addIntersection(
            game.getBoard().getVerticesAt(target).get(0), Building.SETTLEMENT);
        b.addResource(ResourceType.WOOL, 1);
        return target;
    }

    // TC161
    @Test
    public void robberVictims_opponentOnRobberHexWithOneCard_returnsOpponent() {
        robberOnSettlementOfB();

        assertEquals(List.of(b), game.robberVictims());
    }

    // TC162
    @Test
    public void stealFrom_opponentWithOneWool_movesWoolToCurrentPlayer() {
        robberOnSettlementOfB();

        ResourceType stolen = game.stealFrom(b);

        assertEquals(ResourceType.WOOL, stolen);
        assertEquals(1, a.getResourceCount(ResourceType.WOOL));
        assertEquals(0, b.getResourceTotal());
    }

    // TC163
    @Test
    public void discardToBank_oneLumberFromBank_returnsLumberToBank() {
        Bank bank = game.getBank();
        bank.giveResource(ResourceType.LUMBER, 1);
        a.addResource(ResourceType.LUMBER, 1);

        game.discardToBank(a, ResourceType.LUMBER);

        assertEquals(0, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));
    }
}
