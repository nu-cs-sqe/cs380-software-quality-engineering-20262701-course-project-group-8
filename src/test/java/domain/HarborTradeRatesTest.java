package domain;

import java.lang.reflect.Constructor;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.easymock.EasyMock.*;

public class HarborTradeRatesTest {

    // TC1
    @Test
    public void getRate_settlementAtGeneralHarbor_returnsThree() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Edge edge = new Edge(first, second);

        Harbor harbor = new Harbor(edge, HarborType.GENERAL);

        Player alice = mock(Player.class);

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(first));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        replay(alice);

        assertEquals(3, HarborTradeRates.getRate(
            alice, ResourceType.LUMBER, List.of(harbor)));

        verify(alice);
    }

    // TC2
    @Test
    public void getRate_noHarbors_returnsFour() {
        Player alice = mock(Player.class);

        replay(alice);

        assertEquals(4, HarborTradeRates.getRate(
            alice, ResourceType.LUMBER, List.of()));

        verify(alice);
    }

    // TC3
    @Test
    public void getRate_noAccessibleHarbors_returnsFour() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Edge edge = new Edge(first, second);
        Harbor harbor = new Harbor(edge, HarborType.GENERAL);

        Player alice = mock(Player.class);

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of());

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        replay(alice);

        assertEquals(4, HarborTradeRates.getRate(
            alice, ResourceType.LUMBER, List.of(harbor)));

        verify(alice);
    }

   // TC4
    @Test
    public void getRate_cityAtSecondEndpointOfGeneralHarbor_returnsThree() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Edge edge = new Edge(first, second);
        Harbor harbor = new Harbor(edge, HarborType.GENERAL);

        Player alice = mock(Player.class);

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of());

        expect(alice.getCityLocations())
            .andStubReturn(List.of(edge.getEndpoints().get(1)));

        GameTestFixtures.stubBuildingQuery(alice);

        replay(alice);

        assertEquals(3, HarborTradeRates.getRate(
            alice, ResourceType.LUMBER, List.of(harbor)));

        verify(alice);
    } 

    // TC5
    @Test
    public void getRate_matchingResourceHarbor_returnsTwo() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Edge edge = new Edge(first, second);
        Harbor harbor = new Harbor(edge, HarborType.LUMBER);

        Player alice = mock(Player.class);

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(first));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        replay(alice);

        assertEquals(2, HarborTradeRates.getRate(
            alice, ResourceType.LUMBER, List.of(harbor)));

        verify(alice);
    }

    // TC6
    @Test
    public void getRate_nonmatchingResourceHarbor_returnsFour() {
        Vertex first = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(3, -1));

        Vertex second = new Vertex(
            new HexCoordinate(2, 0),
            new HexCoordinate(3, 0),
            new HexCoordinate(2, 1));

        Edge edge = new Edge(first, second);
        Harbor harbor = new Harbor(edge, HarborType.LUMBER);

        Player alice = mock(Player.class);

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(first));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        replay(alice);

        assertEquals(4, HarborTradeRates.getRate(
            alice, ResourceType.BRICK, List.of(harbor)));

        verify(alice);
    }

    // TC7
    @Test
    public void getRate_generalAndMatchingHarbor_returnsTwo() {
        Board board = new Board();

        Edge generalEdge = board.getEdges().get(0);

        Edge lumberEdge = board.getEdges().stream()
            .filter(edge -> !edge.getEndpoints().stream()
                .anyMatch(generalEdge.getEndpoints()::contains))
            .findFirst()
            .orElseThrow();

        Harbor general = new Harbor(generalEdge, HarborType.GENERAL);
        Harbor lumber = new Harbor(lumberEdge, HarborType.LUMBER);

        Player alice = mock(Player.class);

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(
                generalEdge.getEndpoints().get(0),
                lumberEdge.getEndpoints().get(0)));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        replay(alice);

        assertEquals(2, HarborTradeRates.getRate(
            alice, ResourceType.LUMBER, List.of(general, lumber)));

        assertEquals(2, HarborTradeRates.getRate(
            alice, ResourceType.LUMBER, List.of(lumber, general)));

        verify(alice);
    }

    // TC8
    @Test
    public void getRate_generalAndNonmatchingHarbor_returnsThree() {
        Board board = new Board();

        Edge generalEdge = board.getEdges().get(0);

        Edge lumberEdge = board.getEdges().stream()
            .filter(edge -> !edge.getEndpoints().stream()
                .anyMatch(generalEdge.getEndpoints()::contains))
            .findFirst()
            .orElseThrow();

        Harbor general = new Harbor(generalEdge, HarborType.GENERAL);
        Harbor lumber = new Harbor(lumberEdge, HarborType.LUMBER);

        Player alice = mock(Player.class);

        expect(alice.getSettlementLocations())
            .andStubReturn(List.of(
                generalEdge.getEndpoints().get(0),
                lumberEdge.getEndpoints().get(0)));

        expect(alice.getCityLocations())
            .andStubReturn(List.of());

        GameTestFixtures.stubBuildingQuery(alice);

        replay(alice);

        assertEquals(3, HarborTradeRates.getRate(
            alice, ResourceType.BRICK, List.of(general, lumber)));

        assertEquals(3, HarborTradeRates.getRate(
            alice, ResourceType.BRICK, List.of(lumber, general)));

        verify(alice);
    }

    @Test
    public void constructor_isCallable() throws Exception {
        Constructor<HarborTradeRates> constructor =
            HarborTradeRates.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        constructor.newInstance();
    }
}
