package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;
import org.easymock.EasyMock;


public class PlayerTest {
    private Player player;
    private Board board;

    @BeforeEach
    public void setUp() {
        player = new Player("Alice", PlayerColor.RED);
        board = new Board(new Random(0));
    }

    // TC1
    @Test
    public void constructor_nameIsNullColorIsValid_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> new Player(null, PlayerColor.RED)
        );
        assertEquals("Error: Name cannot be a null value", exception.getMessage());
    }

    // TC4
    @Test
    public void constructor_nameIsValidColorIsNull_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> new Player("Alice", null)
        );
        assertEquals("Error: Color cannot be a null value", exception.getMessage());
    }

    // TC5
    @Test
    public void constructor_nameIsValidColorIsValid_returnsPlayerObject() {
        assertDoesNotThrow(() -> new Player("Alice",  PlayerColor.RED));
    }

    // TC6
    @Test
    public void getName_nameIsValid_returnsName() {
        String expected = "Alice";
        String actual = player.getName();
        assertEquals(expected, actual);
    }

    // TC7
    @Test
    public void getColor_colorIsValid_returnsColor() {
        PlayerColor expected = PlayerColor.RED;
        PlayerColor actual = player.getColor();
        assertEquals(expected, actual);
    }

    // TC8
    @Test
    public void addResource_resourceIsNullAmountIsValid_throwNullPointerException() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> player.addResource(null, 1)
        );
        assertEquals("Error: Resource cannot be a null value", exception.getMessage());
    }

    // TC9
    @Test
    public void addResource_resourceIsValidAmountIsNegative_throwIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> player.addResource(ResourceType.WOOL, -1)
        );
        assertEquals("Error: Amount cannot be a non-positive value", exception.getMessage());
    }

    // TC10
    @Test
    public void addResource_resourceIsValidAmountIsZero_throwIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> player.addResource(ResourceType.WOOL, 0)
        );
        assertEquals("Error: Amount cannot be a non-positive value", exception.getMessage());
    }

    // TC11
    @Test
    public void addResource_oneWoolToZeroResultsInOne() {
        player.addResource(ResourceType.WOOL, 1);
        int expected = 1;
        int actual = player.getResourceCount(ResourceType.WOOL);
        assertEquals(expected, actual);
    }

    // TC12
    @Test
    public void addResource_oneWoolToOneResultsInTwo() {
        player.addResource(ResourceType.WOOL, 1);
        player.addResource(ResourceType.WOOL, 1);
        int expected = 2;
        int actual = player.getResourceCount(ResourceType.WOOL);
        assertEquals(expected, actual);
    }

    // TC13
    @Test
    public void removeResource_resourceIsNullAmountIsValid_throwNullPointerException() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> player.removeResource(null, 1)
        );
        assertEquals("Error: Resource cannot be a null value", exception.getMessage());
    }

    // TC14
    @Test
    public void removeResource_negativeAmountWithTwoWool_throwsIllegalArgumentException() {
        player.addResource(ResourceType.WOOL, 2);
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> player.removeResource(ResourceType.WOOL, -1)
        );
        assertEquals("Error: Amount cannot be a non-positive value", exception.getMessage());
    }

    // TC15
    @Test
    public void removeResource_zeroAmountWithTwoWool_throwsIllegalArgumentException() {
        player.addResource(ResourceType.WOOL, 2);
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> player.removeResource(ResourceType.WOOL, 0)
        );
        assertEquals("Error: Amount cannot be a non-positive value", exception.getMessage());
    }

    // TC16
    @Test
    public void removeResource_oneWoolFromTwoResultsInOne() {
        player.addResource(ResourceType.WOOL, 2);
        player.removeResource(ResourceType.WOOL, 1);
        int expected = 1;
        int actual = player.getResourceCount(ResourceType.WOOL);
        assertEquals(expected, actual);
    }

    // TC17
    @Test
    public void removeResource_twoWoolFromTwoResultsInZero() {
        player.addResource(ResourceType.WOOL, 2);
        player.removeResource(ResourceType.WOOL, 2);
        int expected = 0;
        int actual = player.getResourceCount(ResourceType.WOOL);
        assertEquals(expected, actual);
    }

    // TC18
    @Test
    public void removeResource_threeWoolFromTwo_throwsIllegalStateException() {
        player.addResource(ResourceType.WOOL, 2);
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> player.removeResource(ResourceType.WOOL, 3)
        );
        assertEquals("Not enough " + ResourceType.WOOL + " to remove", exception.getMessage());
    }

    // TC68
    @Test
    public void removeResource_threeBrickFromTwo_throwsWithBrickMessage() {
        player.addResource(ResourceType.BRICK, 2);
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> player.removeResource(ResourceType.BRICK, 3)
        );
        assertEquals("Not enough " + ResourceType.BRICK + " to remove", exception.getMessage());
        assertEquals(2, player.getResourceCount(ResourceType.BRICK));
    }

    // TC19
    @Test
    public void getResourceCount_resourceIsNull_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> player.getResourceCount(null)
        );
        assertEquals("Error: Resource cannot be a null value", exception.getMessage());
    }

    // TC20
    @Test
    public void getResourceCount_resourceIsBrickPlayerHasNoBrick_returnZero() {
        int expected = 0;
        int actual = player.getResourceCount(ResourceType.BRICK);
        assertEquals(expected, actual);
    }

    // TC21
    @Test
    public void getResourceCount_playerHasOneBrick_returnOne() {
        player.addResource(ResourceType.BRICK, 1);

        int expected = 1;
        int actual = player.getResourceCount(ResourceType.BRICK);

        assertEquals(expected, actual);
    }

    // TC22
    @Test
    public void addVictoryPoints_negative_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> player.addVictoryPoints(-1)
        );
        assertEquals("Error: Points cannot be a non-positive value", exception.getMessage());
    }

    // TC23
    @Test
    public void addVictoryPoints_zero_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> player.addVictoryPoints(0)
        );
        assertEquals("Error: Points cannot be a non-positive value", exception.getMessage());
    }

    // TC24
    @Test
    public void addVictoryPoints_oneToZeroResultsInOne() {
        player.addVictoryPoints(1);
        int expected = 1;
        int actual = player.getVictoryPoints();
        assertEquals(expected, actual);
    }

    // TC25
    @Test
    public void addVictoryPoints_oneToNineResultsInTen() {
        player.addVictoryPoints(9);
        player.addVictoryPoints(1);
        int expected = 10;
        int actual = player.getVictoryPoints();
        assertEquals(expected, actual);
    }

    // TC26
    @Test
    public void getVictoryPoints_playerHasZeroVictoryPoints_returnZero() {
        int expected = 0;
        int actual = player.getVictoryPoints();
        assertEquals(expected, actual);
    }

    // TC27
    @Test
    public void getVictoryPoints_playerHas10VictoryPoints_return10() {
        player.addVictoryPoints(10);
        int expected = 10;
        int actual = player.getVictoryPoints();
        assertEquals(expected, actual);
    }

    // TC28
    @Test
    public void getCityCount_playerHasZeroCities_returnZero() {
        int expected = 0;
        int actual = player.getCityCount();
        assertEquals(expected, actual);
    }

    // TC29
    @Test
    public void getCityCount_playerHasOneCity_returnOne() {
        Vertex vertex = board.getVertices().get(0);
        player.addIntersection(vertex, Building.CITY);

        int expected = 1;
        int actual = player.getCityCount();

        assertEquals(expected, actual);
    }

    // TC30
    @Test
    public void getCityCount_playerHasFourCities_returnFour() {
        for (int i = 0; i < 4; i++) {
            Vertex vertex = board.getVertices().get(i);
            player.addIntersection(vertex, Building.CITY);
        }

        int expected = 4;
        int actual = player.getCityCount();

        assertEquals(expected, actual);
    }

    // TC31
    @Test
    public void getCityLocations_playerHasZeroCities_returnEmptyList() {
        List<Vertex> actual = player.getCityLocations();

        assertTrue(actual.isEmpty());
    }

    // TC32
    @Test
    public void getCityLocations_playerHasOneCity_returnListOfOneVertex() {
        Vertex vertex = board.getVertices().get(0);
        player.addIntersection(vertex, Building.CITY);

        List<Vertex> expected = List.of(vertex);
        List<Vertex> actual = player.getCityLocations();

        assertEquals(expected, actual);
    }

    // TC33
    @Test
    public void getCityLocations_playerHasTwoCities_returnListOfTwoVertices() {
        Vertex vertex1 = board.getVertices().get(0);
        Vertex vertex2 = board.getVertices().get(1);

        player.addIntersection(vertex1, Building.CITY);
        player.addIntersection(vertex2, Building.CITY);

        List<Vertex> expected = List.of(vertex1, vertex2);
        List<Vertex> actual = player.getCityLocations();

        assertEquals(expected.size(), actual.size());
        assertTrue(actual.containsAll(expected));
    }

    // TC34
    @Test
    public void getSettlementCount_playerHasZeroSettlements_returnZero() {
        int expected = 0;
        int actual = player.getSettlementCount();
        assertEquals(expected, actual);
    }

    // TC35
    @Test
    public void getSettlementCount_playerHasOneSettlement_returnOne() {
        Vertex vertex = board.getVertices().get(0);
        player.addIntersection(vertex, Building.SETTLEMENT);

        int expected = 1;
        int actual = player.getSettlementCount();

        assertEquals(expected, actual);
    }

    // TC36
    @Test
    public void getSettlementCount_playerHasFiveSettlements_returnFive() {
        for (int i = 0; i < 5; i++) {
            Vertex vertex = board.getVertices().get(i);
            player.addIntersection(vertex, Building.SETTLEMENT);
        }

        int expected = 5;
        int actual = player.getSettlementCount();

        assertEquals(expected, actual);
    }

    // TC37
    @Test
    public void getSettlementLocations_playerHasZeroSettlements_returnEmptyList() {
        List<Vertex> actual = player.getSettlementLocations();

        assertTrue(actual.isEmpty());
    }

    // TC38
    @Test
    public void getSettlementLocations_playerHasOneSettlement_returnListOfOneVertex() {
        Vertex vertex = board.getVertices().get(0);
        player.addIntersection(vertex, Building.SETTLEMENT);

        List<Vertex> expected = List.of(vertex);
        List<Vertex> actual = player.getSettlementLocations();

        assertEquals(expected, actual);
    }

    // TC39
    @Test
    public void getSettlementLocations_playerHasTwoSettlements_returnListOfTwoVertices() {
        Vertex vertex1 = board.getVertices().get(0);
        Vertex vertex2 = board.getVertices().get(1);

        player.addIntersection(vertex1, Building.SETTLEMENT);
        player.addIntersection(vertex2, Building.SETTLEMENT);

        List<Vertex> expected = List.of(vertex1, vertex2);
        List<Vertex> actual = player.getSettlementLocations();

        assertEquals(expected.size(), actual.size());
        assertTrue(actual.containsAll(expected));
    }

    // TC40
    @Test
    public void getRoadCount_playerHasZeroRoads_returnZero() {
        int expected = 0;
        int actual = player.getRoadCount();
        assertEquals(expected, actual);
    }

    // TC41
    @Test
    public void getRoadCount_playerHasOneRoad_returnOne() {
        Edge edge = board.getEdges().get(0);
        player.addRoad(edge);

        assertEquals(1, player.getRoadCount());
    }

    // TC42
    @Test
    public void getRoadCount_playerHas15Roads_return15() {
        for (int i = 0; i < 15; i++) {
            Edge edge = board.getEdges().get(i);
            player.addRoad(edge);
        }

        int expected = 15;
        int actual = player.getRoadCount();

        assertEquals(expected, actual);
    }

    // TC43
    @Test
    public void getRoadLocations_playerHasZeroRoads_returnEmptyList() {
        List<Edge> actual = player.getRoadLocations();
        assertTrue(actual.isEmpty());
    }

    // TC44
    @Test
    public void getRoadLocations_playerHasOneRoad_returnListOfOneEdge() {
        Edge edge = board.getEdges().get(0);
        player.addRoad(edge);

        List<Edge> expected = List.of(edge);
        List<Edge> actual = player.getRoadLocations();

        assertEquals(expected, actual);
    }

    // TC45
    @Test
    public void getRoadLocations_playerHasTwoRoads_returnListOfTwoEdges() {
        Edge edge1 = board.getEdges().get(0);
        Edge edge2 = board.getEdges().get(1);

        player.addRoad(edge1);
        player.addRoad(edge2);

        List<Edge> expected = List.of(edge1, edge2);
        List<Edge> actual = player.getRoadLocations();

        assertEquals(expected.size(), actual.size());
        assertTrue(actual.containsAll(expected));
    }

    // TC46
    @Test
    public void addRoad_validEdge_updatesPlayer() {
        Edge edge = board.getEdges().get(0);

        player.addRoad(edge);

        assertEquals(1, player.getRoadCount());
        assertTrue(player.getRoadLocations().contains(edge));
    }

    // TC47
    @Test
    public void addRoad_edgeIsNull_throwsNullPointerException() {
        assertThrows(
            NullPointerException.class,
            () -> player.addRoad(null)
        );
    }

    // TC48
    @Test
    public void addIntersection_nullBuilding_throwsNullPointerException() {
        Vertex vertex = board.getVertices().get(0);

        assertThrows(
            NullPointerException.class,
            () -> player.addIntersection(vertex, null)
        );
    }

    // TC49
    @Test
    public void addIntersection_validVertexAndCity_updatesPlayer() {
        Vertex vertex = board.getVertices().get(0);

        player.addIntersection(vertex, Building.CITY);

        assertEquals(1, player.getCityCount());
        assertEquals(List.of(vertex), player.getCityLocations());
    }

    // TC50
    @Test
    public void addIntersection_validVertexAndSettlement_updatesPlayer() {
        Vertex vertex = board.getVertices().get(0);

        player.addIntersection(vertex, Building.SETTLEMENT);

        assertEquals(1, player.getSettlementCount());
        assertEquals(List.of(vertex), player.getSettlementLocations());
    }

    // TC51
    @Test
    public void addIntersection_nullVertex_throwsNullPointerException() {
        assertThrows(
            NullPointerException.class,
            () -> player.addIntersection(null, Building.CITY)
        );
    }

    // TC52
    @Test
    public void addIntersection_buildingIsRoad_throwsIllegalArgumentException() {
        Vertex vertex = board.getVertices().get(0);

        assertThrows(
            IllegalArgumentException.class,
            () -> player.addIntersection(vertex, Building.ROAD)
        );
    }

    // TC53
    @Test
    public void addIntersection_vertexHasSettlement_upgradeToCity() {
        Vertex vertex = board.getVertices().get(0);

        player.addIntersection(vertex, Building.SETTLEMENT);
        player.addIntersection(vertex, Building.CITY);

        assertEquals(0, player.getSettlementCount());
        assertEquals(1, player.getCityCount());

        assertTrue(player.getSettlementLocations().isEmpty());
        assertEquals(List.of(vertex), player.getCityLocations());
    }

    // TC54
    @Test
    public void addRoad_sameEdgeAddedTwice_roadCountRemainsOne() {
        Edge edge = board.getEdges().get(0);

        player.addRoad(edge);
        player.addRoad(edge);

        int expected = 1;
        int actual = player.getRoadCount();

        assertEquals(expected, actual);
        assertEquals(List.of(edge), player.getRoadLocations());
    }

    // TC55
    @Test
    public void constructor_twoPlayers_buildingOwnershipIsIndependent() {
        Player secondPlayer = new Player("Bob", PlayerColor.BLUE);

        Vertex vertex = board.getVertices().get(0);
        Edge edge = board.getEdges().get(0);

        player.addIntersection(vertex, Building.CITY);
        player.addRoad(edge);

        assertEquals(1, player.getCityCount());
        assertEquals(1, player.getRoadCount());

        assertEquals(0, secondPlayer.getCityCount());
        assertEquals(0, secondPlayer.getRoadCount());

        assertTrue(secondPlayer.getCityLocations().isEmpty());
        assertTrue(secondPlayer.getRoadLocations().isEmpty());
    }

    // TC56
    @Test
    public void getCityLocations_modifyReturnedList_doesNotModifyPlayer() {
        Vertex vertex = board.getVertices().get(0);
        player.addIntersection(vertex, Building.CITY);

        List<Vertex> locations = player.getCityLocations();
        locations.clear();

        assertEquals(1, player.getCityCount());
        assertEquals(List.of(vertex), player.getCityLocations());
    }

    // TC57
    @Test
    public void getSettlementLocations_modifyReturnedList_doesNotModifyPlayer() {
        Vertex vertex = board.getVertices().get(0);
        player.addIntersection(vertex, Building.SETTLEMENT);

        List<Vertex> locations = player.getSettlementLocations();
        locations.clear();

        assertEquals(1, player.getSettlementCount());
        assertEquals(List.of(vertex), player.getSettlementLocations());
    }
   
    // TC58
    @Test
    public void getRoadLocations_modifyReturnedList_doesNotModifyPlayer() {
        Edge edge = board.getEdges().get(0);
        player.addRoad(edge);

        List<Edge> locations = player.getRoadLocations();
        locations.clear();

        assertEquals(1, player.getRoadCount());
        assertEquals(List.of(edge), player.getRoadLocations());
    }

    // TC59
    @Test
    public void getDevelopmentCards_newPlayer_returnsEmptyList() {
        assertTrue(player.getDevelopmentCards().isEmpty());
    }

    // TC60
    @Test
    public void addDevelopmentCard_noCards_listContainsOnlyThatCard() {
        DevelopmentCard knight = new DevelopmentCard(DevelopmentCardType.KNIGHT, 0);

        player.addDevelopmentCard(knight);

        assertEquals(List.of(knight), player.getDevelopmentCards());
    }

    // TC61
    @Test
    public void addDevelopmentCard_oneCard_keepsBothInOrder() {
        DevelopmentCard knight = new DevelopmentCard(DevelopmentCardType.KNIGHT, 0);
        DevelopmentCard monopoly = new DevelopmentCard(DevelopmentCardType.MONOPOLY, 0);

        player.addDevelopmentCard(knight);
        player.addDevelopmentCard(monopoly);

        assertEquals(List.of(knight, monopoly), player.getDevelopmentCards());
    }

    // TC62
    @Test
    public void getDevelopmentCards_modifyReturnedList_doesNotModifyPlayer() {
        DevelopmentCard knight = new DevelopmentCard(DevelopmentCardType.KNIGHT, 0);
        player.addDevelopmentCard(knight);

        List<DevelopmentCard> cards = player.getDevelopmentCards();
        cards.clear();

        assertEquals(List.of(knight), player.getDevelopmentCards());
    }

    // TC63
    @Test
    public void getResourceTotal_newPlayer_returnsZero() {
        assertEquals(0, player.getResourceTotal());
    }

    // TC64
    @Test
    public void getResourceTotal_oneOre_returnsOne() {
        player.addResource(ResourceType.ORE, 1);

        assertEquals(1, player.getResourceTotal());
    }

    // TC65
    @Test
    public void getResourceTotal_twoBrickThreeWool_returnsFive() {
        player.addResource(ResourceType.BRICK, 2);
        player.addResource(ResourceType.WOOL, 3);

        assertEquals(5, player.getResourceTotal());
    }

    // TC66
    @Test
    public void removeRandomResource_oneGrain_returnsGrainAndEmptiesHand() {
        player.addResource(ResourceType.GRAIN, 1);
        Random random = EasyMock.createMock(Random.class);
        EasyMock.expect(random.nextInt(1)).andReturn(0);
        EasyMock.replay(random);

        assertEquals(ResourceType.GRAIN, player.removeRandomResource(random));
        assertEquals(0, player.getResourceTotal());
        EasyMock.verify(random);
    }

    // TC67
    @Test
    public void removeRandomResource_newPlayer_throwsIllegalStateException() {
        Random random = EasyMock.createMock(Random.class);
        EasyMock.replay(random);

        assertThrows(IllegalStateException.class,
            () -> player.removeRandomResource(random));
        assertEquals(0, player.getResourceTotal());
    }

    // TC69
    @Test
    public void hasBuildingAt_settlementAtDifferentVertex_returnsFalse() {
        player.addIntersection(board.getVertices().get(0), Building.SETTLEMENT);

        assertFalse(player.hasBuildingAt(board.getVertices().get(1)));
    }

    // TC70
    @Test
    public void hasBuildingAt_settlementAtVertex_returnsTrue() {
        Vertex vertex = board.getVertices().get(0);
        player.addIntersection(vertex, Building.SETTLEMENT);

        assertTrue(player.hasBuildingAt(vertex));
    }

    // TC71
    @Test
    public void hasBuildingAt_cityAtVertex_returnsTrue() {
        Vertex vertex = board.getVertices().get(0);
        player.addIntersection(vertex, Building.CITY);

        assertTrue(player.hasBuildingAt(vertex));
    }
}
