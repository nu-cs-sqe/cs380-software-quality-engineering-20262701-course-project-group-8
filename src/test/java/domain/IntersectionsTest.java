package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.easymock.EasyMock;

public class IntersectionsTest {

    private Intersections intersections;
    private Board board;

    @BeforeEach
    public void setUp() {
        intersections = new Intersections();
        board = new Board(new Random(0));
    }

    // TC 1
    @Test
    public void addBuilding_vertexIsNullBuildingIsCity_throwsNullPointerException() {
        Vertex vertex = null;
        Building building = Building.CITY;

        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> intersections.addBuilding(vertex, building)
        );

        assertEquals(
            "Error: Vertex cannot be a null value",
            exception.getMessage()
        );
    }

    // TC 2
    @Test
    public void addBuilding_vertexIsValidBuildingIsCity_addsCity() {
        Vertex vertex = board.getVertices().get(0);
        Building building = Building.CITY;

        intersections.addBuilding(vertex, building);

        Building actual = intersections.getBuilding(vertex);

        assertEquals(building, actual);
    }

    // TC 3
    @Test
    public void addBuilding_vertexIsValidBuildingIsNull_throwsNullPointerException() {
        Vertex vertex = board.getVertices().get(0);
        Building building = null;

        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> intersections.addBuilding(vertex, building)
        );

        assertEquals(
            "Error: Building cannot be a null value",
            exception.getMessage()
        );
    }

    // TC 4
    @Test
    public void getBuilding_vertexIsNull_throwsNullPointerException() {
        Vertex vertex = null;

        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> intersections.getBuilding(vertex)
        );

        assertEquals(
            "Error: Vertex cannot be a null value",
            exception.getMessage()
        );
    }

    // TC 5
    @Test
    public void getBuilding_vertexContainsCity_returnsCity() {
        Vertex vertex = board.getVertices().get(0);
        intersections.addBuilding(vertex, Building.CITY);

        Building expected = Building.CITY;
        Building actual = intersections.getBuilding(vertex);

        assertEquals(expected, actual);
    }

    // TC 6
    @Test
    public void getNeighboringHexes_locationIsNull_throwNullPointerException() {
        Location location = null;

        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> intersections.getNeighboringHexes(location)
        );

        assertEquals("Error: Location cannot be a null value", exception.getMessage());
    }

    // TC 7
    @Test
    public void getNeighboringHexes_locationIsValid_returnsHexList() {
        Location center = EasyMock.createMock(Location.class);

        EasyMock.expect(center.getXPos()).andStubReturn(1);
        EasyMock.expect(center.getYPos()).andStubReturn(1);

        EasyMock.replay(center);

        Hex hexLeft = new Hex(TerrainType.FIELDS, 3, new HexCoordinate(0, 0));
        Hex hexRight = new Hex(TerrainType.FORESTS, 4, new HexCoordinate(1, 0));
        Hex hexUp = new Hex(TerrainType.HILLS, 5, new HexCoordinate(0, 1));
        Hex hexDown = new Hex(TerrainType.MOUNTAINS, 6, new HexCoordinate(1, -1));

        intersections.addHex(new Location(0, 1), hexLeft);
        intersections.addHex(new Location(2, 1), hexRight);
        intersections.addHex(new Location(1, 0), hexDown);
        intersections.addHex(new Location(1, 2), hexUp);

        List<Hex> actual = intersections.getNeighboringHexes(center);

        int expectedSize = 4;
        int actualSize = actual.size();

        assertEquals(expectedSize, actualSize);
        assertTrue(actual.contains(hexLeft));
        assertTrue(actual.contains(hexRight));
        assertTrue(actual.contains(hexDown));
        assertTrue(actual.contains(hexUp));
    }


    // TC 9
    @Test
    public void addHex_locationIsValidHexIsValid_addsHex() {
        Location location = EasyMock.createMock(Location.class);
        Hex hex = new Hex(TerrainType.DESERTS, 0, new HexCoordinate(0, 0));
        assertDoesNotThrow(() -> intersections.addHex(location, hex));
    }

    // TC 10
    @Test
    public void addHex_locationIsValidHexIsNull_throwsNullPointerException() {
        Location location = EasyMock.createMock(Location.class);
        Hex hex = null;

        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> intersections.addHex(location, hex)
        );

        assertEquals("Error: Hex cannot be a null value", exception.getMessage());
    }

    // TC 11
    @Test
    public void getHex_locationIsNull_throwNullPointerException() {
        Location location = null;

        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> intersections.getHex(location)
        );

        assertEquals("Error: Location cannot be a null value", exception.getMessage());
    }

    // TC 12
    @Test
    public void getHex_locationIsValid_returnsHex() {
        Location location = EasyMock.createMock(Location.class);
        Hex hex = new Hex(TerrainType.DESERTS, 0, new HexCoordinate(0, 0));

        intersections.addHex(location, hex);

        Hex expected = hex;
        Hex actual = intersections.getHex(location);

        assertEquals(expected, actual);
    }

    // TC 13
    @Test
    public void getVertexBuildingCount_buildingIsNull_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> intersections.getVertexBuildingCount(null)
        );

        assertEquals(
            "Error: Building cannot be a null value",
            exception.getMessage()
        );
    }

    // TC 14
    @Test
    public void getBuildingCount_buildingIsAValidRoatType_playerHasZeroRoadBuildings_returnNumberOfBuildingsOfRoadType() {
        int expected = 0;
        int actual = intersections.getBuildingCount(Building.ROAD);
        assertEquals(expected, actual);
    }

    // TC 15
    @Test
    public void getBuildingCount_buildingIsAValidRoadType_playerHasOneRoadBuilding_returnOne() {
        Location location = EasyMock.createMock(Location.class);
        intersections.addBuilding(location, Building.ROAD);
        int expected = 1;
        int actual = intersections.getBuildingCount(Building.ROAD);
        assertEquals(expected, actual);
    }

    // TC 16
    @Test
    public void getVertexBuildingLocations_buildingIsNull_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> intersections.getVertexBuildingLocations(null)
        );

        assertEquals(
            "Error: Building cannot be a null value",
            exception.getMessage()
        );
    }

    // TC 17
    @Test
    public void getBuildingLocations_buildingIsAValidTypeRoad_playerHasZeroRoadBuildings_returnEmptyListOfLocations() {
        List<Location> expected = new ArrayList<>();
        List<Location> actual = intersections.getBuildingLocations(Building.ROAD);
        assertEquals(expected, actual);
    }

    // TC 18
    @Test
    public void getBuildingLocations_buildingIsAValidTypeRoad_playerHasOneRoadBuilding_returnListContainingOneLocation() {
        Location location = EasyMock.createMock(Location.class);
        intersections.addBuilding(location, Building.ROAD);
        List<Location> expected = new ArrayList<>(List.of(location));
        List<Location> actual = intersections.getBuildingLocations(Building.ROAD);
        assertEquals(expected, actual);
    }

    // TC 19
    @Test
    public void addBuilding_vertexIsValidBuildingIsSettlement_addsSettlement() {
        Vertex vertex = board.getVertices().get(0);
        Building building = Building.SETTLEMENT;

        intersections.addBuilding(vertex, building);

        assertEquals(building, intersections.getBuilding(vertex));
    }

    // TC 14
    @Test
    public void getRoadCount_playerHasZeroRoads_returnsZero() {
        int expected = 0;
        int actual = intersections.getRoadCount();
        assertEquals(expected, actual);
    }

    // TC 36
    @Test
    public void addRoad_edgeIsNull_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> intersections.addRoad(null));

        assertEquals("Error: Edge cannot be a null value", exception.getMessage());
    }

    // TC 17
    @Test
    public void getRoadLocations_playerHasZeroRoads_returnsEmptyList() {
        List<Edge> actual = intersections.getRoadLocations();

        assertTrue(actual.isEmpty());
    }

    // TC 37
    @Test
    public void addRoad_edgeIsValid_addsRoad() {
        Board board = new Board(new Random(0));
        Edge edge = board.getEdges().get(0);

        intersections.addRoad(edge);

        assertTrue(intersections.getRoadLocations().contains(edge));
    }

    // TC 15
    @Test
    public void getRoadCount_playerHasOneRoad_returnsOne() {
        Board board = new Board(new Random(0));
        Edge edge = board.getEdges().get(0);

        intersections.addRoad(edge);

        int expected = 1;
        int actual = intersections.getRoadCount();

        assertEquals(expected, actual);
    }

    // TC 38
    @Test
    public void addRoad_edgeAlreadyContainsRoad_roadCountRemainsOne() {
        Board board = new Board(new Random(0));
        Edge edge = board.getEdges().get(0);

        intersections.addRoad(edge);
        intersections.addRoad(edge);

        int expected = 1;
        int actual = intersections.getRoadCount();

        assertEquals(expected, actual);
    }

    // TC 18
    @Test
    public void getRoadLocations_playerHasOneRoad_returnsListContainingOneEdge() {
        Board board = new Board(new Random(0));
        Edge edge = board.getEdges().get(0);

        intersections.addRoad(edge);

        List<Edge> expected = List.of(edge);
        List<Edge> actual = intersections.getRoadLocations();

        assertEquals(expected, actual);
    }

    // TC 52
    @Test
    public void getRoadLocations_playerHasTwoRoads_returnsBothEdges() {
        Board board = new Board(new Random(0));
        Edge edge1 = board.getEdges().get(0);
        Edge edge2 = board.getEdges().get(1);

        intersections.addRoad(edge1);
        intersections.addRoad(edge2);

        List<Edge> actual = intersections.getRoadLocations();

        assertEquals(2, actual.size());
        assertTrue(actual.contains(edge1));
        assertTrue(actual.contains(edge2));
    }

    // TC 35
    @Test
    public void getRoadLocations_callerModifiesReturnedList_internalStateRemainsUnchanged() {
        Board board = new Board(new Random(0));
        Edge edge = board.getEdges().get(0);

        intersections.addRoad(edge);

        List<Edge> locations = intersections.getRoadLocations();
        locations.clear();

        assertEquals(1, intersections.getRoadCount());
    }

    // TC 50
    @Test
    public void getRoadCount_playerHasFourteenRoads_returnsFourteen() {
        Board board = new Board(new Random(0));

        for (int i = 0; i < 14; i++) {
            intersections.addRoad(board.getEdges().get(i));
        }

        int expected = 14;
        int actual = intersections.getRoadCount();

        assertEquals(expected, actual);
    }

    // TC 51
    @Test
    public void getRoadCount_playerHasFifteenRoads_returnsFifteen() {
        Board board = new Board(new Random(0));

        for (int i = 0; i < 15; i++) {
            intersections.addRoad(board.getEdges().get(i));
        }

        int expected = 15;
        int actual = intersections.getRoadCount();

        assertEquals(expected, actual);
    }

    // TC 23
    @Test
    public void getBuilding_vertexIsUnoccupied_returnsNull() {
        Vertex vertex = board.getVertices().get(0);

        Building actual = intersections.getBuilding(vertex);

        assertNull(actual);
    }

    // TC 20
    @Test
    public void addBuilding_vertexIsValidBuildingIsRoad_throwsIllegalArgumentException() {
        Vertex vertex = board.getVertices().get(0);
        Building building = Building.ROAD;

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> intersections.addBuilding(vertex, building)
        );

        assertEquals(
            "Error: Roads must be placed on edges",
            exception.getMessage()
        );
    }

    // TC 41
    @Test
    public void getBuilding_vertexContainsSettlement_returnsSettlement() {
        Vertex vertex = board.getVertices().get(0);
        intersections.addBuilding(vertex, Building.SETTLEMENT);

        Building expected = Building.SETTLEMENT;
        Building actual = intersections.getBuilding(vertex);

        assertEquals(expected, actual);
    }

    // TC 24
    @Test
    public void getVertexBuildingCount_buildingIsRoad_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> intersections.getVertexBuildingCount(Building.ROAD)
        );

        assertEquals(
            "Error: Roads must be placed on edges",
            exception.getMessage()
        );
    }

    // TC 25
    @Test
    public void getVertexBuildingCount_playerHasZeroCities_returnsZero() {
        int expected = 0;
        int actual = intersections.getVertexBuildingCount(Building.CITY);

        assertEquals(expected, actual);
    }

    // TC 26
    @Test
    public void getVertexBuildingCount_playerHasOneCity_returnsOne() {
        Vertex vertex = board.getVertices().get(0);
        intersections.addBuilding(vertex, Building.CITY);

        int expected = 1;
        int actual = intersections.getVertexBuildingCount(Building.CITY);

        assertEquals(expected, actual);
    }

    // TC 43
    @Test
    public void getVertexBuildingCount_playerHasFourCities_returnsFour() {
        addBuildings(Building.CITY, 4);

        int expected = 4;
        int actual = intersections.getVertexBuildingCount(Building.CITY);

        assertEquals(expected, actual);
    }

    private void addBuildings(Building building, int count) {
        for (int i = 0; i < count; i++) {
            Vertex vertex = board.getVertices().get(i);
            intersections.addBuilding(vertex, building);
        }
    }

    // TC 27
    @Test
    public void getVertexBuildingCount_playerHasZeroSettlements_returnsZero() {
        int expected = 0;
        int actual =
                intersections.getVertexBuildingCount(Building.SETTLEMENT);

        assertEquals(expected, actual);
    }

    // TC 28
    @Test
    public void getVertexBuildingCount_playerHasOneSettlement_returnsOne() {
        addBuildings(Building.SETTLEMENT, 1);

        int expected = 1;
        int actual =
                intersections.getVertexBuildingCount(Building.SETTLEMENT);

        assertEquals(expected, actual);
    }

    // TC 44
    @Test
    public void getVertexBuildingCount_playerHasFourSettlements_returnsFour() {
        addBuildings(Building.SETTLEMENT, 4);

        int expected = 4;
        int actual =
                intersections.getVertexBuildingCount(Building.SETTLEMENT);

        assertEquals(expected, actual);
    }

    // TC 45
    @Test
    public void getVertexBuildingCount_playerHasFiveSettlements_returnsFive() {
        addBuildings(Building.SETTLEMENT, 5);

        int expected = 5;
        int actual =
                intersections.getVertexBuildingCount(Building.SETTLEMENT);

        assertEquals(expected, actual);
    }

    // TC 46
    @Test
    public void getVertexBuildingCount_playerHasOneCityAndOneSettlement_returnsOneForEach() {
        Vertex cityVertex = board.getVertices().get(0);
        Vertex settlementVertex = board.getVertices().get(1);

        intersections.addBuilding(cityVertex, Building.CITY);
        intersections.addBuilding(settlementVertex, Building.SETTLEMENT);

        int cityCount =
                intersections.getVertexBuildingCount(Building.CITY);

        int settlementCount =
                intersections.getVertexBuildingCount(Building.SETTLEMENT);

        assertEquals(1, cityCount);
        assertEquals(1, settlementCount);
    }

    // TC 21
    @Test
    public void addBuilding_vertexContainsSettlement_replacesSettlementWithCity() {
        Vertex vertex = board.getVertices().get(0);
        intersections.addBuilding(vertex, Building.SETTLEMENT);

        intersections.addBuilding(vertex, Building.CITY);

        assertEquals(Building.CITY, intersections.getBuilding(vertex));

        assertEquals(
            0,
            intersections.getVertexBuildingCount(Building.SETTLEMENT)
        );

        assertEquals(
            1,
            intersections.getVertexBuildingCount(Building.CITY)
        );
    }

    // TC 22
    @Test
    public void addBuilding_vertexAlreadyContainsCity_cityCountRemainsOne() {
        Vertex vertex = board.getVertices().get(0);
        intersections.addBuilding(vertex, Building.CITY);

        intersections.addBuilding(vertex, Building.CITY);

        int expected = 1;
        int actual = intersections.getVertexBuildingCount(Building.CITY);

        assertEquals(expected, actual);
    }

    // TC 29
    @Test
    public void getVertexBuildingLocations_buildingIsRoad_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> intersections.getVertexBuildingLocations(Building.ROAD)
        );

        assertEquals(
            "Error: Roads must be placed on edges",
            exception.getMessage()
        );
    }

    // TC 30
    @Test
    public void getVertexBuildingLocations_playerHasZeroCities_returnsEmptyList() {
        List<Vertex> actual =
                intersections.getVertexBuildingLocations(Building.CITY);

        assertTrue(actual.isEmpty());
    }

    // TC 31
    @Test
    public void getVertexBuildingLocations_playerHasOneCity_returnsListContainingOneVertex() {
        Vertex vertex = board.getVertices().get(0);
        intersections.addBuilding(vertex, Building.CITY);

        List<Vertex> expected = List.of(vertex);
        List<Vertex> actual =
                intersections.getVertexBuildingLocations(Building.CITY);

        assertEquals(expected, actual);
    }

    // TC 47
    @Test
    public void getVertexBuildingLocations_playerHasTwoCities_returnsBothVertices() {
        Vertex vertex1 = board.getVertices().get(0);
        Vertex vertex2 = board.getVertices().get(1);

        intersections.addBuilding(vertex1, Building.CITY);
        intersections.addBuilding(vertex2, Building.CITY);

        List<Vertex> actual =
                intersections.getVertexBuildingLocations(Building.CITY);

        assertEquals(2, actual.size());
        assertTrue(actual.contains(vertex1));
        assertTrue(actual.contains(vertex2));
    }

    // TC 32
    @Test
    public void getVertexBuildingLocations_playerHasZeroSettlements_returnsEmptyList() {
        List<Vertex> actual =
                intersections.getVertexBuildingLocations(Building.SETTLEMENT);

        assertTrue(actual.isEmpty());
    }

    // TC 33
    @Test
    public void getVertexBuildingLocations_playerHasOneSettlement_returnsListContainingOneVertex() {
        Vertex vertex = board.getVertices().get(0);
        intersections.addBuilding(vertex, Building.SETTLEMENT);

        List<Vertex> expected = List.of(vertex);
        List<Vertex> actual =
                intersections.getVertexBuildingLocations(Building.SETTLEMENT);

        assertEquals(expected, actual);
    }

    // TC 48
    @Test
    public void getVertexBuildingLocations_playerHasTwoSettlements_returnsBothVertices() {
        Vertex vertex1 = board.getVertices().get(0);
        Vertex vertex2 = board.getVertices().get(1);

        intersections.addBuilding(vertex1, Building.SETTLEMENT);
        intersections.addBuilding(vertex2, Building.SETTLEMENT);

        List<Vertex> actual =
                intersections.getVertexBuildingLocations(Building.SETTLEMENT);

        assertEquals(2, actual.size());
        assertTrue(actual.contains(vertex1));
        assertTrue(actual.contains(vertex2));
    }

    // TC 49
    @Test
    public void getVertexBuildingLocations_playerHasCityAndSettlement_returnsOnlyCity() {
        Vertex cityVertex = board.getVertices().get(0);
        Vertex settlementVertex = board.getVertices().get(1);

        intersections.addBuilding(cityVertex, Building.CITY);
        intersections.addBuilding(settlementVertex, Building.SETTLEMENT);

        List<Vertex> expected = List.of(cityVertex);
        List<Vertex> actual =
                intersections.getVertexBuildingLocations(Building.CITY);

        assertEquals(expected, actual);
    }

    // TC 34
    @Test
    public void getVertexBuildingLocations_callerModifiesReturnedList_internalStateRemainsUnchanged() {
        Vertex vertex = board.getVertices().get(0);
        intersections.addBuilding(vertex, Building.CITY);

        List<Vertex> locations =
                intersections.getVertexBuildingLocations(Building.CITY);

        locations.clear();

        List<Vertex> expected = List.of(vertex);
        List<Vertex> actual =
                intersections.getVertexBuildingLocations(Building.CITY);

        assertEquals(expected, actual);

        assertEquals(
            1,
            intersections.getVertexBuildingCount(Building.CITY)
        );
    }

    // TC 39
    @Test
    public void constructor_initializesEmptyCollections() {
        Intersections newIntersections = new Intersections();

        assertEquals(
            0,
            newIntersections.getVertexBuildingCount(Building.CITY)
        );

        assertEquals(
            0,
            newIntersections.getVertexBuildingCount(Building.SETTLEMENT)
        );

        assertEquals(0, newIntersections.getRoadCount());
    }

    // TC 40
    @Test
    public void constructor_multipleInstances_haveIndependentState() {
        Intersections otherIntersections = new Intersections();

        Vertex vertex = board.getVertices().get(0);
        Edge edge = board.getEdges().get(0);

        intersections.addBuilding(vertex, Building.CITY);
        intersections.addRoad(edge);

        assertEquals(
            1,
            intersections.getVertexBuildingCount(Building.CITY)
        );

        assertEquals(1, intersections.getRoadCount());

        assertEquals(
            0,
            otherIntersections.getVertexBuildingCount(Building.CITY)
        );

        assertEquals(
            0,
            otherIntersections.getVertexBuildingCount(Building.SETTLEMENT)
        );

        assertEquals(0, otherIntersections.getRoadCount());
    }

    // TC 42
    @Test
    public void getVertexBuildingCount_playerHasThreeCities_returnsThree() {
        for (int i = 0; i < 3; i++) {
            Vertex vertex = board.getVertices().get(i);
            intersections.addBuilding(vertex, Building.CITY);
        }

        int expected = 3;
        int actual = intersections.getVertexBuildingCount(Building.CITY);

        assertEquals(expected, actual);
    }
}
