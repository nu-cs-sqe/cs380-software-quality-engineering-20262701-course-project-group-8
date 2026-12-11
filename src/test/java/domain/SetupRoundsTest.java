package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SetupRoundsTest {

    private Player alice;
    private Player bob;
    private Player cara;
    private SetupRounds rounds;

    @BeforeEach
    public void setUp() {
        alice = new Player("Alice", PlayerColor.RED);
        bob = new Player("Bob", PlayerColor.BLUE);
        cara = new Player("Cara", PlayerColor.ORANGE);
        rounds = new SetupRounds(List.of(alice, bob, cara));
    }

    // TC1
    @Test
    public void currentPlayer_noPlacements_returnsFirstPlayer() {
        assertEquals(alice, rounds.currentPlayer());
    }

    // TC2
    @Test
    public void currentPlayer_onePlacement_returnsSecondPlayer() {
        place(rounds, 1);

        assertEquals(bob, rounds.currentPlayer());
    }

    // TC3
    @Test
    public void currentPlayer_firstRoundDone_returnsLastPlayerAgain() {
        place(rounds, 3);

        assertEquals(cara, rounds.currentPlayer());
    }

    // TC4
    @Test
    public void currentPlayer_fourPlacements_returnsSecondPlayer() {
        place(rounds, 4);

        assertEquals(bob, rounds.currentPlayer());
    }

    // TC5
    @Test
    public void currentPlayer_fourPlayersFirstRoundDone_returnsFourthPlayerAgain() {
        Player dan = new Player("Dan", PlayerColor.WHITE);
        SetupRounds fourPlayers = new SetupRounds(List.of(alice, bob, cara, dan));
        place(fourPlayers, 4);

        assertEquals(dan, fourPlayers.currentPlayer());
    }

    // TC6
    @Test
    public void currentPlayer_setupDone_returnsFirstPlayer() {
        place(rounds, 6);

        assertEquals(alice, rounds.currentPlayer());
    }

    // TC7
    @Test
    public void isFinished_fivePlacements_returnsFalse() {
        place(rounds, 5);

        assertFalse(rounds.isFinished());
    }

    // TC8
    @Test
    public void isFinished_sixPlacements_returnsTrue() {
        place(rounds, 6);

        assertTrue(rounds.isFinished());
    }

    // TC9
    @Test
    public void isSecondRound_twoPlacements_returnsFalse() {
        place(rounds, 2);

        assertFalse(rounds.isSecondRound());
    }

    // TC10
    @Test
    public void isSecondRound_threePlacements_returnsTrue() {
        place(rounds, 3);

        assertTrue(rounds.isSecondRound());
    }

    // TC11
    @Test
    public void isAwaitingRoad_noPlacements_returnsFalse() {
        assertFalse(rounds.isAwaitingRoad());
    }

    // TC12
    @Test
    public void settlementPlaced_newSettlement_waitsForRoadFromSamePlayer() {
        Vertex site = vertex(0);

        rounds.settlementPlaced(site);

        assertTrue(rounds.isAwaitingRoad());
        assertEquals(site, rounds.pendingSettlement());
        assertEquals(alice, rounds.currentPlayer());
    }

    // TC13
    @Test
    public void roadPlaced_afterSettlement_stopsWaitingAndMovesToNextPlayer() {
        rounds.settlementPlaced(vertex(0));

        rounds.roadPlaced();

        assertFalse(rounds.isAwaitingRoad());
        assertEquals(bob, rounds.currentPlayer());
    }

    private static void place(SetupRounds rounds, int placements) {
        for (int i = 0; i < placements; i++) {
            rounds.settlementPlaced(vertex(i));
            rounds.roadPlaced();
        }
    }

    private static Vertex vertex(int n) {
        return new Vertex(
            new HexCoordinate(n, 0),
            new HexCoordinate(n, 1),
            new HexCoordinate(n + 1, 0));
    }
}
