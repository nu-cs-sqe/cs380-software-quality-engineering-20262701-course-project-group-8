package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VertexTest {

    // TC1
    @Test
    public void constructor_nullFirstCell_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new Vertex(null, new HexCoordinate(1, 0), new HexCoordinate(0, 1)));
    }

    // TC2
    @Test
    public void constructor_nullSecondCell_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new Vertex(new HexCoordinate(0, 0), null, new HexCoordinate(0, 1)));
    }

    // TC3
    @Test
    public void constructor_nullThirdCell_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> new Vertex(new HexCoordinate(0, 0), new HexCoordinate(1, 0), null));
    }

    // TC4
    @Test
    public void constructor_duplicateFirstAndSecond_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vertex(
                        new HexCoordinate(0, 0),
                        new HexCoordinate(0, 0),
                        new HexCoordinate(1, 0)));
    }

    // TC5
    @Test
    public void constructor_duplicateSecondAndThird_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vertex(
                        new HexCoordinate(0, 0),
                        new HexCoordinate(1, 0),
                        new HexCoordinate(1, 0)));
    }

     // TC6
    @Test
    public void constructor_distinctCells_storesSortedCells() {
        Vertex vertex = new Vertex(
                new HexCoordinate(1, 0),
                new HexCoordinate(0, 0),
                new HexCoordinate(0, 1));

        assertEquals(3, vertex.getCells().size());
        assertEquals(new HexCoordinate(0, 0), vertex.getCells().get(0));
        assertEquals(new HexCoordinate(0, 1), vertex.getCells().get(1));
        assertEquals(new HexCoordinate(1, 0), vertex.getCells().get(2));
    }

    // TC7
    @Test
    public void equals_sameCellsDifferentOrder_returnsTrueAndEqualHashCodes() {
        Vertex first = new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(1, -1));
        Vertex second = new Vertex(
                new HexCoordinate(1, -1),
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(0, first.compareTo(second));
    }

    // TC8
    @Test
    public void equals_differentCells_returnsFalse() {
        Vertex first = new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(1, -1));
        Vertex second = new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(0, 1));

        assertNotEquals(first, second);
        assertTrue(first.compareTo(second) != 0);
        assertEquals(second.compareTo(first), -first.compareTo(second));
    }

     // TC9
    @Test
    public void equals_nullAndDifferentType_returnsFalse() {
        Vertex vertex = new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(0, 1));

        assertNotEquals(null, vertex);
        assertFalse(vertex.equals(null));
        assertFalse(vertex.equals("vertex"));
        assertEquals(vertex, vertex);
    }

    // TC10
    @Test
    public void getCells_returnedList_isUnmodifiable() {
        Vertex vertex = new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(0, 1));

        assertThrows(UnsupportedOperationException.class,
                () -> vertex.getCells().clear());
    }
}
