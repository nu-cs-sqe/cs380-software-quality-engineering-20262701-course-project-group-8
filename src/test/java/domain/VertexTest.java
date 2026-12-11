package domain;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VertexTest {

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

    @Test
    public void hashCode_matchesSortedCells() {
        Vertex vertex = new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(2, 0));
        List<HexCoordinate> cells = vertex.getCells();

        assertEquals(Objects.hash(cells.get(0), cells.get(1), cells.get(2)),
                vertex.hashCode());
    }

    @Test
    public void compareTo_thirdCellDiffers_isNotZero() {
        Vertex base = new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(2, 0));
        Vertex other = new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(3, 0));

        assertNotEquals(base, other);
        assertNotEquals(0, base.compareTo(other));
    }

    @Test
    public void compareTo_sameQDifferentR_isNotZero() {
        Vertex base = new Vertex(
                new HexCoordinate(0, 0),
                new HexCoordinate(1, 0),
                new HexCoordinate(2, 0));
        Vertex other = new Vertex(
                new HexCoordinate(0, 1),
                new HexCoordinate(1, 0),
                new HexCoordinate(2, 0));

        assertNotEquals(0, base.compareTo(other));
    }
}
