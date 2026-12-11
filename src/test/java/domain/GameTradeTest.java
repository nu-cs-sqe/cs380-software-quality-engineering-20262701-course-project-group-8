package domain;

import static domain.GameTestFixtures.completeSetupForTest;
import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Random;

import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

public class GameTradeTest {

    // TC130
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

    // TC131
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

    // TC132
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

    // TC133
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

    // TC134
    @Test
    public void tradeWithBank_generalHarbor_exchangesThreeForOne() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player charlie = new Player("Charlie", PlayerColor.WHITE);

        Game game = new Game(
            List.of(alice, bob, charlie), new Random(42));

        game.startGame();
        completeSetupForTest(game);

        Harbor harbor = game.getBoard().getHarbors().stream()
            .filter(h -> h.getType() == HarborType.GENERAL)
            .findFirst()
            .orElseThrow();

        alice.addIntersection(
            harbor.getEdge().getEndpoints().get(0),
            Building.SETTLEMENT);

        Bank bank = game.getBank();

        bank.giveResource(ResourceType.LUMBER, 3);
        alice.addResource(ResourceType.LUMBER, 3);

        game.tradeWithBank(
            alice, ResourceType.LUMBER, ResourceType.GRAIN);

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(18, bank.getResourceCount(ResourceType.GRAIN));
    }

    // TC135
    @Test
    public void tradeWithBank_matchingResourceHarbor_exchangesTwoForOne() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player charlie = new Player("Charlie", PlayerColor.WHITE);

        Game game = new Game(
            List.of(alice, bob, charlie), new Random(42));

        game.startGame();
        completeSetupForTest(game);

        Harbor harbor = game.getBoard().getHarbors().stream()
            .filter(h -> h.getType() == HarborType.LUMBER)
            .findFirst()
            .orElseThrow();

        alice.addIntersection(
            harbor.getEdge().getEndpoints().get(0),
            Building.SETTLEMENT);

        Bank bank = game.getBank();

        bank.giveResource(ResourceType.LUMBER, 2);
        alice.addResource(ResourceType.LUMBER, 2);

        game.tradeWithBank(
            alice, ResourceType.LUMBER, ResourceType.GRAIN);

        assertEquals(0, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(19, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(18, bank.getResourceCount(ResourceType.GRAIN));
    }

    // TC136
    @Test
    public void tradeWithBank_noAccessibleHarbor_throwsIllegalStateException() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player charlie = new Player("Charlie", PlayerColor.WHITE);

        Game game = new Game(
            List.of(alice, bob, charlie), new Random(42));

        game.startGame();
        completeSetupForTest(game);

        Bank bank = game.getBank();

        bank.giveResource(ResourceType.LUMBER, 3);
        alice.addResource(ResourceType.LUMBER, 3);

        assertThrows(IllegalStateException.class, () ->
            game.tradeWithBank(
                alice, ResourceType.LUMBER, ResourceType.GRAIN));

        assertEquals(3, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(19, bank.getResourceCount(ResourceType.GRAIN));
    }

    private static Game playingTradeGame(Player alice) {
        Game game = new Game(List.of(alice,
            new Player("Bob", PlayerColor.BLUE),
            new Player("Charlie", PlayerColor.WHITE)), new Random(42));
        game.startGame();
        completeSetupForTest(game);
        return game;
    }

    // TC156
    @Test
    public void getBankTradeRate_noHarbor_returnsFour() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Game game = playingTradeGame(alice);

        assertEquals(4, game.getBankTradeRate(alice, ResourceType.LUMBER));
    }

    private static void settleOnHarbor(Game game, Player player, HarborType type) {
        Harbor harbor = game.getBoard().getHarbors().stream()
            .filter(h -> h.getType() == type)
            .findFirst()
            .orElseThrow();
        player.addIntersection(
            harbor.getEdge().getEndpoints().get(0), Building.SETTLEMENT);
    }

    // TC157
    @Test
    public void getBankTradeRate_generalHarbor_returnsThree() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Game game = playingTradeGame(alice);
        settleOnHarbor(game, alice, HarborType.GENERAL);

        assertEquals(3, game.getBankTradeRate(alice, ResourceType.LUMBER));
    }

    // TC158
    @Test
    public void getBankTradeRate_matchingHarbor_returnsTwo() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Game game = playingTradeGame(alice);
        settleOnHarbor(game, alice, HarborType.LUMBER);

        assertEquals(2, game.getBankTradeRate(alice, ResourceType.LUMBER));
    }
}
