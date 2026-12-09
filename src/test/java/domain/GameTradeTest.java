package domain;

import static domain.GameTestFixtures.completeSetupForTest;
import static org.easymock.EasyMock.*;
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

    // TC123
    @Test
    public void trade_nonCurrentPlayer_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        expect(bob.getResourceCount(ResourceType.WOOL))
            .andStubReturn(2);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(1);

        replay(alice, bob, cara, board, bank);

        Game game = new Game(
            List.of(alice, bob, cara), board, bank);

        game.startGame();
        completeSetupForTest(game);

        assertEquals(alice, game.getCurrentPlayer());

        assertThrows(IllegalArgumentException.class,
            () -> game.trade(
                bob, ResourceType.WOOL, 2,
                alice, ResourceType.BRICK, 1));

        assertEquals(2, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara, board, bank);
    }

    // TC124
    @Test
    public void tradeWithBank_outsidePlayingPhase_throwsIllegalStateException() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        replay(alice, bob, cara, board, bank);

        Game game = new Game(
            List.of(alice, bob, cara), board, bank);

        assertBankTradeRejected(game, alice);
        assertEquals(GamePhase.NOT_STARTED, game.getPhase());

        game.startGame();

        assertBankTradeRejected(game, alice);
        assertEquals(GamePhase.SETUP, game.getPhase());

        completeSetupForTest(game);
        game.endGame(alice);

        assertBankTradeRejected(game, alice);
        assertEquals(GamePhase.FINISHED, game.getPhase());

        verify(alice, bob, cara, board, bank);
    }

    // TC125
    @Test
    public void tradeWithBank_nonCurrentPlayer_throwsAndLeavesBalancesUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Board board = mock(Board.class);
        Bank bank = mock(Bank.class);

        expect(bob.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(4);

        expect(bob.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(0);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(15);

        expect(bank.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(1);

        replay(alice, bob, cara, board, bank);

        Game game = new Game(
            List.of(alice, bob, cara), board, bank);

        game.startGame();
        completeSetupForTest(game);

        assertEquals(alice, game.getCurrentPlayer());

        assertThrows(IllegalArgumentException.class,
            () -> game.tradeWithBank(
                bob, ResourceType.LUMBER,
                ResourceType.GRAIN));

        assertEquals(4, bob.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bob.getResourceCount(ResourceType.GRAIN));

        assertEquals(15, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, bank.getResourceCount(ResourceType.GRAIN));

        verify(alice, bob, cara, board, bank);
    }

    private void assertDomesticTradeRejected(Game game,
            Player giver, Player receiver
    ) {
        assertThrows(IllegalStateException.class, 
            () -> game.trade(giver, ResourceType.WOOL, 2, receiver, ResourceType.BRICK, 1));
    }

    private void assertBankTradeRejected(Game game, Player player) {
        assertThrows(IllegalStateException.class,
            () -> game.tradeWithBank(
                player, ResourceType.LUMBER,
                ResourceType.GRAIN));
    }

}
