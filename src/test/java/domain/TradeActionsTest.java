package domain;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.easymock.EasyMock.*;

public class TradeActionsTest {

    // TC1
    @Test
    public void trade_outsiderReceiver_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Player dan = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andStubReturn(2);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(0);

        expect(dan.getResourceCount(ResourceType.WOOL))
            .andStubReturn(0);

        expect(dan.getResourceCount(ResourceType.BRICK))
            .andStubReturn(1);

        replay(alice, bob, cara, dan);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalArgumentException.class,
            () -> tradeActions.trade(
                alice, ResourceType.WOOL, 2,
                dan, ResourceType.BRICK, 1));

        assertEquals(2,
            alice.getResourceCount(ResourceType.WOOL));

        assertEquals(0,
            alice.getResourceCount(ResourceType.BRICK));

        assertEquals(0,
            dan.getResourceCount(ResourceType.WOOL));

        assertEquals(1,
            dan.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara, dan);
    }

    // TC2
    @Test
    public void trade_receiveAmountZero_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andStubReturn(2);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.WOOL))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.BRICK))
            .andStubReturn(1);

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalArgumentException.class,
            () -> tradeActions.trade(
                alice, ResourceType.WOOL, 2,
                bob, ResourceType.BRICK, 0));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));

        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara);
    }

    // TC3
    @Test
    public void trade_receiveAmountNegative_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andStubReturn(2);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.WOOL))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.BRICK))
            .andStubReturn(1);

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalArgumentException.class,
            () -> tradeActions.trade(
                alice, ResourceType.WOOL, 2,
                bob, ResourceType.BRICK, -1));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));

        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara);
    }

    // TC4
    @Test
    public void trade_samePlayer_throwsAndLeavesHandUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andStubReturn(2);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(1);

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalArgumentException.class,
            () -> tradeActions.trade(
                alice, ResourceType.WOOL, 2,
                alice, ResourceType.BRICK, 1));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara);
    }

    // TC5
    @Test
    public void trade_outsiderGiver_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Player dan = mock(Player.class);

        expect(dan.getResourceCount(ResourceType.WOOL))
            .andStubReturn(2);

        expect(dan.getResourceCount(ResourceType.BRICK))
            .andStubReturn(0);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andStubReturn(0);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(1);

        replay(alice, bob, cara, dan);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalArgumentException.class,
            () -> tradeActions.trade(
                dan, ResourceType.WOOL, 2,
                alice, ResourceType.BRICK, 1));

        assertEquals(2, dan.getResourceCount(ResourceType.WOOL));
        assertEquals(0, dan.getResourceCount(ResourceType.BRICK));

        assertEquals(0, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara, dan);
    }
    
    // TC6
    @Test
    public void trade_giveAmountZero_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andStubReturn(2);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.WOOL))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.BRICK))
            .andStubReturn(1);

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalArgumentException.class,
            () -> tradeActions.trade(
                alice, ResourceType.WOOL, 0,
                bob, ResourceType.BRICK, 1));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));

        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara);
    }

    // TC7
    @Test
    public void trade_giveAmountNegative_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andStubReturn(2);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.WOOL))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.BRICK))
            .andStubReturn(1);

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalArgumentException.class,
            () -> tradeActions.trade(
                alice, ResourceType.WOOL, -1,
                bob, ResourceType.BRICK, 1));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));

        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara);
    }

    // TC8
    @Test
    public void trade_giverShortOneResource_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andStubReturn(1);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.WOOL))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.BRICK))
            .andStubReturn(1);

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalStateException.class,
            () -> tradeActions.trade(
                alice, ResourceType.WOOL, 2,
                bob, ResourceType.BRICK, 1));

        assertEquals(1, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));

        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara);
    }

    // TC9
    @Test
    public void trade_receiverShortOneResource_throwsAndLeavesHandsUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andStubReturn(2);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.WOOL))
            .andStubReturn(0);

        expect(bob.getResourceCount(ResourceType.BRICK))
            .andStubReturn(0);

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalStateException.class,
            () -> tradeActions.trade(
                alice, ResourceType.WOOL, 2,
                bob, ResourceType.BRICK, 1));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));

        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(0, bob.getResourceCount(ResourceType.BRICK));

        verify(alice, bob, cara);
    }

    // TC10
    @Test
    public void trade_exactResources_exchangesResourcesSuccessfully() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andReturn(2);

        expect(bob.getResourceCount(ResourceType.BRICK))
            .andReturn(1);

        alice.removeResource(ResourceType.WOOL, 2);
        expectLastCall().once();

        bob.addResource(ResourceType.WOOL, 2);
        expectLastCall().once();

        bob.removeResource(ResourceType.BRICK, 1);
        expectLastCall().once();

        alice.addResource(ResourceType.BRICK, 1);
        expectLastCall().once();

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        tradeActions.trade(
            alice, ResourceType.WOOL, 2,
            bob, ResourceType.BRICK, 1);

        verify(alice, bob, cara);
    }

    // TC11
    @Test
    public void trade_giverHasOneExtraResource_exchangesResourcesSuccessfully() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andReturn(3);

        expect(bob.getResourceCount(ResourceType.BRICK))
            .andReturn(1);

        alice.removeResource(ResourceType.WOOL, 2);
        expectLastCall().once();

        bob.addResource(ResourceType.WOOL, 2);
        expectLastCall().once();

        bob.removeResource(ResourceType.BRICK, 1);
        expectLastCall().once();

        alice.addResource(ResourceType.BRICK, 1);
        expectLastCall().once();

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        tradeActions.trade(
            alice, ResourceType.WOOL, 2,
            bob, ResourceType.BRICK, 1);

        verify(alice, bob, cara);
    }

    // TC12
    @Test
    public void trade_receiverHasOneExtraResource_exchangesResourcesSuccessfully() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        expect(alice.getResourceCount(ResourceType.WOOL))
            .andReturn(2);

        expect(bob.getResourceCount(ResourceType.BRICK))
            .andReturn(2);

        alice.removeResource(ResourceType.WOOL, 2);
        expectLastCall().once();

        bob.addResource(ResourceType.WOOL, 2);
        expectLastCall().once();

        bob.removeResource(ResourceType.BRICK, 1);
        expectLastCall().once();

        alice.addResource(ResourceType.BRICK, 1);
        expectLastCall().once();

        replay(alice, bob, cara);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        tradeActions.trade(
            alice, ResourceType.WOOL, 2,
            bob, ResourceType.BRICK, 1);

        verify(alice, bob, cara);
    }

    // TC13
    @Test
    public void tradeWithBank_outsiderPlayer_throwsAndLeavesBalancesUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);
        Player dan = mock(Player.class);

        Bank bank = mock(Bank.class);

        expect(dan.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(4);

        expect(dan.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(0);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(15);

        expect(bank.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(1);

        replay(alice, bob, cara, dan, bank);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalArgumentException.class,
            () -> tradeActions.tradeWithBank(
                dan, ResourceType.LUMBER,
                ResourceType.GRAIN, bank, List.of()));

        assertEquals(4, dan.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, dan.getResourceCount(ResourceType.GRAIN));

        assertEquals(15, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, bank.getResourceCount(ResourceType.GRAIN));

        verify(alice, bob, cara, dan, bank);
    }

    // TC14
    @Test
    public void tradeWithBank_threeOfferedResources_throwsAndLeavesBalancesUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Bank bank = mock(Bank.class);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(3);

        expect(alice.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(0);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(15);

        expect(bank.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(1);

        replay(alice, bob, cara, bank);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalStateException.class,
            () -> tradeActions.tradeWithBank(
                alice, ResourceType.LUMBER,
                ResourceType.GRAIN, bank, List.of()));

        assertEquals(3, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(15, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, bank.getResourceCount(ResourceType.GRAIN));

        verify(alice, bob, cara, bank);
    }

    // TC15
    @Test
    public void tradeWithBank_exactBoundaries_exchangesResourcesSuccessfully() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Bank bank = mock(Bank.class);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andReturn(4);

        expect(bank.getResourceCount(ResourceType.GRAIN))
            .andReturn(1);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andReturn(15);

        alice.removeResource(ResourceType.LUMBER, 4);
        expectLastCall().once();

        bank.receiveResource(ResourceType.LUMBER, 4);
        expectLastCall().once();

        bank.giveResource(ResourceType.GRAIN, 1);
        expectLastCall().once();

        alice.addResource(ResourceType.GRAIN, 1);
        expectLastCall().once();

        replay(alice, bob, cara, bank);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        tradeActions.tradeWithBank(
            alice, ResourceType.LUMBER,
            ResourceType.GRAIN, bank, List.of());

        verify(alice, bob, cara, bank);
    }

   // TC16
    @Test
    public void tradeWithBank_insideBoundaries_exchangesResourcesSuccessfully() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Bank bank = mock(Bank.class);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andReturn(5);

        expect(bank.getResourceCount(ResourceType.GRAIN))
            .andReturn(2);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andReturn(14);

        alice.removeResource(ResourceType.LUMBER, 4);
        expectLastCall().once();

        bank.receiveResource(ResourceType.LUMBER, 4);
        expectLastCall().once();

        bank.giveResource(ResourceType.GRAIN, 1);
        expectLastCall().once();

        alice.addResource(ResourceType.GRAIN, 1);
        expectLastCall().once();

        replay(alice, bob, cara, bank);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        tradeActions.tradeWithBank(
            alice, ResourceType.LUMBER,
            ResourceType.GRAIN, bank, List.of());

        verify(alice, bob, cara, bank);
    }

    // TC17
    @Test
    public void tradeWithBank_noRequestedResources_throwsAndLeavesBalancesUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Bank bank = mock(Bank.class);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(4);

        expect(alice.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(0);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(15);

        expect(bank.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(0);

        replay(alice, bob, cara, bank);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalStateException.class,
            () -> tradeActions.tradeWithBank(
                alice, ResourceType.LUMBER,
                ResourceType.GRAIN, bank, List.of()));

        assertEquals(4, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(15, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, bank.getResourceCount(ResourceType.GRAIN));

        verify(alice, bob, cara, bank);
    }

    // TC18
    @Test
    public void tradeWithBank_insufficientBankCapacity_throwsAndLeavesBalancesUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Bank bank = mock(Bank.class);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(4);

        expect(alice.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(0);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(16);

        expect(bank.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(1);

        replay(alice, bob, cara, bank);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalStateException.class,
            () -> tradeActions.tradeWithBank(
                alice, ResourceType.LUMBER,
                ResourceType.GRAIN, bank, List.of()));

        assertEquals(4, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, alice.getResourceCount(ResourceType.GRAIN));

        assertEquals(16, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, bank.getResourceCount(ResourceType.GRAIN));

        verify(alice, bob, cara, bank);
    }
   
    // TC19
    @Test
    public void tradeWithBank_sameResourceType_throwsAndLeavesBalancesUnchanged() {
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player cara = mock(Player.class);

        Bank bank = mock(Bank.class);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(4);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(15);

        replay(alice, bob, cara, bank);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        assertThrows(IllegalArgumentException.class,
            () -> tradeActions.tradeWithBank(
                alice, ResourceType.LUMBER,
                ResourceType.LUMBER, bank, List.of()));

        assertEquals(4, alice.getResourceCount(ResourceType.LUMBER));
        assertEquals(15, bank.getResourceCount(ResourceType.LUMBER));

        verify(alice, bob, cara, bank);
    }

    // TC20
    @Test
    public void tradeWithBank_generalHarbor_exchangesThreeForOne() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Harbor harbor = new Harbor(
            new Edge(first, second), HarborType.GENERAL);

        Player alice = mock(Player.class);
        Bank bank = mock(Bank.class);

        TradeActions actions = new TradeActions(List.of(alice));

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(first));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(3);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(16);

        expect(bank.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(1);

        alice.removeResource(ResourceType.LUMBER, 3);
        bank.receiveResource(ResourceType.LUMBER, 3);
        bank.giveResource(ResourceType.GRAIN, 1);
        alice.addResource(ResourceType.GRAIN, 1);

        replay(alice, bank);

        actions.tradeWithBank(
            alice, ResourceType.LUMBER, ResourceType.GRAIN,
            bank, List.of(harbor));

        verify(alice, bank);
    }

    // TC21
    @Test
    public void tradeWithBank_generalHarborInsufficientResources_throwsIllegalStateException() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Harbor harbor = new Harbor(
            new Edge(first, second), HarborType.GENERAL);

        Player alice = mock(Player.class);
        Bank bank = mock(Bank.class);

        TradeActions actions = new TradeActions(List.of(alice));

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(first));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andReturn(2);

        replay(alice, bank);

        assertThrows(IllegalStateException.class, () ->
            actions.tradeWithBank(
                alice, ResourceType.LUMBER, ResourceType.GRAIN,
                bank, List.of(harbor)));

        verify(alice, bank);
    }

    // TC22
    @Test
    public void tradeWithBank_matchingResourceHarbor_exchangesTwoForOne() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Harbor harbor = new Harbor(
            new Edge(first, second), HarborType.LUMBER);

        Player alice = mock(Player.class);
        Bank bank = mock(Bank.class);

        TradeActions actions = new TradeActions(List.of(alice));

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(first));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(2);

        expect(bank.getResourceCount(ResourceType.LUMBER))
            .andStubReturn(17);

        expect(bank.getResourceCount(ResourceType.GRAIN))
            .andStubReturn(1);

        alice.removeResource(ResourceType.LUMBER, 2);
        bank.receiveResource(ResourceType.LUMBER, 2);
        bank.giveResource(ResourceType.GRAIN, 1);
        alice.addResource(ResourceType.GRAIN, 1);

        replay(alice, bank);

        actions.tradeWithBank(
            alice, ResourceType.LUMBER, ResourceType.GRAIN,
            bank, List.of(harbor));

        verify(alice, bank);
    }

    // TC23
    @Test
    public void tradeWithBank_matchingHarborInsufficientResources_throwsIllegalStateException() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Harbor harbor = new Harbor(
            new Edge(first, second), HarborType.LUMBER);

        Player alice = mock(Player.class);
        Bank bank = mock(Bank.class);

        TradeActions actions = new TradeActions(List.of(alice));

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(first));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        expect(alice.getResourceCount(ResourceType.LUMBER))
            .andReturn(1);

        replay(alice, bank);

        assertThrows(IllegalStateException.class, () ->
            actions.tradeWithBank(
                alice, ResourceType.LUMBER, ResourceType.GRAIN,
                bank, List.of(harbor)));

        verify(alice, bank);
    }

    // TC24
    @Test
    public void tradeWithBank_nonmatchingHarborInsufficientResources_throwsIllegalStateException() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Harbor harbor = new Harbor(
            new Edge(first, second), HarborType.LUMBER);

        Player alice = mock(Player.class);
        Bank bank = mock(Bank.class);

        TradeActions actions = new TradeActions(List.of(alice));

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(first));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        expect(alice.getResourceCount(ResourceType.BRICK))
            .andReturn(3);

        replay(alice, bank);

        assertThrows(IllegalStateException.class, () ->
            actions.tradeWithBank(
                alice, ResourceType.BRICK, ResourceType.GRAIN,
                bank, List.of(harbor)));

        verify(alice, bank);
    }

    // TC25
    @Test
    public void trade_outsiderReceiver_throwsWithReceiverMessage() {
        Player alice = new Player("Alice", PlayerColor.RED);
        Player bob = new Player("Bob", PlayerColor.BLUE);
        Player cara = new Player("Cara", PlayerColor.WHITE);
        Player dan = new Player("Dan", PlayerColor.ORANGE);
        alice.addResource(ResourceType.WOOL, 2);
        dan.addResource(ResourceType.BRICK, 1);

        TradeActions tradeActions = new TradeActions(
            List.of(alice, bob, cara));

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> tradeActions.trade(
                alice, ResourceType.WOOL, 2,
                dan, ResourceType.BRICK, 1));

        assertEquals("Error: Receiver must be a player in this game",
            exception.getMessage());
        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(1, dan.getResourceCount(ResourceType.BRICK));
    }
}
