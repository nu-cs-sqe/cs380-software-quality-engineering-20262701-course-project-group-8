package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EdgeTest {

    private Vertex vertex(int q1, int r1, int q2, int r2, int q3, int r3) {
        return new Vertex(
                new HexCoordinate(q1, r1),
                new HexCoordinate(q2, r2),
                new HexCoordinate(q3, r3));
    }

    // TC1
    @Test
    public void constructor_nullFirstEndpoint_throwsNullPointerException() {
        Vertex end = vertex(0, 0, 1, 0, 0, 1);

        assertThrows(NullPointerException.class, () -> new Edge(null, end));
    }

    // TC2
    @Test
    public void constructor_nullSecondEndpoint_throwsNullPointerException() {
        Vertex start = vertex(0, 0, 1, 0, 0, 1);

        assertThrows(NullPointerException.class, () -> new Edge(start, null));
    }

    // TC3
    @Test
    public void constructor_sameEndpoint_throwsIllegalArgumentException() {
        Vertex vertex = vertex(0, 0, 1, 0, 0, 1);

        assertThrows(IllegalArgumentException.class, () -> new Edge(vertex, vertex));
    }

    // TC4
    @Test
    public void constructor_distinctEndpoints_storesThemInCoordinateOrder() {
        Vertex lower = vertex(0, 0, 1, 0, 0, 1);
        Vertex higher = vertex(0, 0, 1, 0, 1, -1);
        Edge edge = new Edge(higher, lower);

        assertEquals(lower, edge.getEndpoints().get(0));
        assertEquals(higher, edge.getEndpoints().get(1));
    }

    // TC5
    @Test
    public void equals_swappedEndpoints_returnsTrueAndEqualHashCodes() {
        Vertex lower = vertex(0, 0, 1, 0, 0, 1);
        Vertex higher = vertex(0, 0, 1, 0, 1, -1);

        Edge first = new Edge(lower, higher);
        Edge second = new Edge(higher, lower);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

     // TC6
    @Test
    public void equals_differentEndpoints_returnsFalse() {
        Vertex first = vertex(0, 0, 1, 0, 0, 1);
        Vertex second = vertex(0, 0, 1, 0, 1, -1);
        Vertex third = vertex(2, 0, 3, 0, 2, 1);

        assertNotEquals(new Edge(first, second), new Edge(first, third));
    }

    // TC7
    @Test
    public void equals_nullAndDifferentType_returnsFalse() {
        Edge edge = new Edge(
                vertex(0, 0, 1, 0, 0, 1),
                vertex(0, 0, 1, 0, 1, -1));

        assertNotEquals(null, edge);
        assertFalse(edge.equals(null));
        assertFalse(edge.equals("edge"));
        assertEquals(edge, edge);
    }

    // TC8
    @Test
    public void getEndpoints_returnedList_isUnmodifiable() {
        Edge edge = new Edge(
                vertex(0, 0, 1, 0, 0, 1),
                vertex(0, 0, 1, 0, 1, -1));

        assertThrows(UnsupportedOperationException.class, () -> edge.getEndpoints().clear());
    }

    // TC9
    @Test
    public void touches_lowerEndpoint_returnsTrue() {
        Vertex lower = vertex(0, 0, 1, 0, 0, 1);
        Vertex higher = vertex(0, 0, 1, 0, 1, -1);
        Edge edge = new Edge(lower, higher);

        assertTrue(edge.touches(lower));
    }

    // TC10
    @Test
    public void touches_higherEndpoint_returnsTrue() {
        Vertex lower = vertex(0, 0, 1, 0, 0, 1);
        Vertex higher = vertex(0, 0, 1, 0, 1, -1);
        Edge edge = new Edge(lower, higher);

        assertTrue(edge.touches(higher));
    }

    // TC11
    @Test
    public void touches_vertexNotOnEdge_returnsFalse() {
        Vertex lower = vertex(0, 0, 1, 0, 0, 1);
        Vertex higher = vertex(0, 0, 1, 0, 1, -1);
        Vertex elsewhere = vertex(0, 0, 0, 1, -1, 1);
        Edge edge = new Edge(lower, higher);

        assertFalse(edge.touches(elsewhere));
    }

    // TC12
    @Test
    public void otherEnd_lowerEndpoint_returnsHigherEndpoint() {
        Vertex lower = vertex(0, 0, 1, 0, 0, 1);
        Vertex higher = vertex(0, 0, 1, 0, 1, -1);
        Edge edge = new Edge(lower, higher);

        assertEquals(higher, edge.otherEnd(lower));
    }

    // TC13
    @Test
    public void otherEnd_higherEndpoint_returnsLowerEndpoint() {
        Vertex lower = vertex(0, 0, 1, 0, 0, 1);
        Vertex higher = vertex(0, 0, 1, 0, 1, -1);
        Edge edge = new Edge(lower, higher);

        assertEquals(lower, edge.otherEnd(higher));
    }

    // TC14
    @Test
    public void otherEnd_vertexNotOnEdge_throwsIllegalArgumentException() {
        Vertex lower = vertex(0, 0, 1, 0, 0, 1);
        Vertex higher = vertex(0, 0, 1, 0, 1, -1);
        Vertex elsewhere = vertex(0, 0, 0, 1, -1, 1);
        Edge edge = new Edge(lower, higher);

        assertThrows(IllegalArgumentException.class, () -> edge.otherEnd(elsewhere));
    }
}
