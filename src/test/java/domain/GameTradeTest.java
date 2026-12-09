package domain;

import static domain.GameTestFixtures.completeSetupForTest;
import static org.easymock.EasyMock.mock;
import static org.easymock.EasyMock.replay;
import static org.easymock.EasyMock.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

public class GameTradeTest {

    // TC122
    @Test
    public void trade_domesticTradeAttemptedOutsidePlayingPhase_throwIllegalArgumentException() {
        Player alice = EasyMock.createMock(Player.class);
        Player bob = EasyMock.createMock(Player.class);
        Player bob2 = EasyMock.createMock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        replay(alice, bob, bob2, board, bank);
    
        Game game = new Game(List.of(alice, bob, bob2), board, bank);
        
        assertDomesticTradeRejected(game, alice, bob2);
        assertEquals(GamePhase.NOT_STARTED, game.getPhase());
        
        game.startGame();
        
        assertDomesticTradeRejected(game, alice, bob2);
        assertEquals(GamePhase.SETUP, game.getPhase());

        completeSetupForTest(game);
        game.endGame(alice);

        assertDomesticTradeRejected(game, alice, bob2);
        assertEquals(GamePhase.FINISHED, game.getPhase());

        verify(alice, bob, bob2, board, bank);
    }

    private void assertDomesticTradeRejected(Game game,
            Player giver, Player receiver
    ) {
        assertThrows(IllegalStateException.class, 
            () -> game.trade(giver, ResourceType.WOOL, 2, receiver, ResourceType.BRICK, 1));
    }
}
