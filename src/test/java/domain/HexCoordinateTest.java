package domain;

import java.util.List;
import java.util.HashSet;
import java.util.Objects;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HexCoordinateTest {

    // Helper function to calculate cube distance
    private static int cubeDistance(HexCoordinate coord) {
        return Math.max(
                Math.max(Math.abs(coord.getQ()), Math.abs(coord.getR())),
                Math.abs(coord.getS()));
    }

    // TC1
    @Test
    public void constructor_zeroZero_storesQAndR() {
        HexCoordinate coord = new HexCoordinate(0, 0);

        assertEquals(0, coord.getQ());
        assertEquals(0, coord.getR());
    }

    // TC2
    @Test
    public void constructor_negativeQPositiveR_storesQAndR() {
        HexCoordinate coord = new HexCoordinate(-2, 2);

        assertEquals(-2, coord.getQ());
        assertEquals(2, coord.getR());
    }

    // TC3
    @Test
    public void constructor_positiveQNegativeR_storesQAndR() {
        HexCoordinate coord = new HexCoordinate(2, -1);

        assertEquals(2, coord.getQ());
        assertEquals(-1, coord.getR());
    }

    // TC4
    @Test
    public void getS_oneNegativeOne_returnsZeroAndSatisfiesCubeConstraint() {
        HexCoordinate coord = new HexCoordinate(1, -1);

        assertEquals(0, coord.getS());
        assertEquals(0, coord.getQ() + coord.getR() + coord.getS());
    }

    // TC5
    @Test
    public void getS_everyCoordinateInRingTwo_satisfiesCubeConstraint() {
        for (HexCoordinate coord : HexCoordinate.ring(2)) {
            assertEquals(0, coord.getQ() + coord.getR() + coord.getS());
        }
    }

    // TC6
    @Test
    public void ring_negativeRadius_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> HexCoordinate.ring(-1));
    }

    // TC7
    @Test
    public void ring_radiusZero_returnsOnlyCenter() {
        List<HexCoordinate> coords = HexCoordinate.ring(0);

        assertEquals(1, coords.size());
        assertEquals(new HexCoordinate(0, 0), coords.get(0));
    }

    // TC8
    @Test
    public void ring_radiusOne_returnsSevenUniqueCoordinatesWithinDistance() {
        List<HexCoordinate> coords = HexCoordinate.ring(1);

        assertEquals(7, coords.size());
        assertEquals(7, new HashSet<>(coords).size());
        for (HexCoordinate coord : coords) {
            assertTrue(cubeDistance(coord) <= 1);
        }
    }

    // TC9
    @Test
    public void ring_radiusTwo_returnsNineteenUniqueCoordinates() {
        List<HexCoordinate> coords = HexCoordinate.ring(2);

        assertEquals(19, coords.size());
        assertEquals(19, new HashSet<>(coords).size());
    }

    // TC10
    @Test
    public void ring_radiusTwo_includesCenterAndStaysWithinRadius() {
        List<HexCoordinate> coords = HexCoordinate.ring(2);

        assertTrue(coords.contains(new HexCoordinate(0, 0)));
        for (HexCoordinate coord : coords) {
            assertTrue(cubeDistance(coord) <= 2);
        }
    }

    // TC11
    @Test
    public void ring_returnedList_isUnmodifiable() {
        List<HexCoordinate> coords = HexCoordinate.ring(2);

        assertThrows(UnsupportedOperationException.class,
                () -> coords.add(new HexCoordinate(3, 0)));
    }

    // TC12
    @Test
    public void equals_sameQR_returnsTrueAndEqualHashCodes() {
        HexCoordinate a = new HexCoordinate(1, -1);
        HexCoordinate b = new HexCoordinate(1, -1);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(Objects.hash(1, -1), a.hashCode());
    }

    // TC13
    @Test
    public void equals_differentQR_returnsFalse() {
        HexCoordinate a = new HexCoordinate(1, -1);
        HexCoordinate b = new HexCoordinate(0, 1);

        assertNotEquals(a, b);
    }

    // TC14
    @Test
    public void equals_null_returnsFalse() {
        HexCoordinate coord = new HexCoordinate(1, -1);

        assertNotEquals(null, coord);
        assertFalse(coord.equals(null));
    }

    // TC15
    @Test
    public void equals_differentType_returnsFalse() {
        HexCoordinate coord = new HexCoordinate(1, -1);

        assertFalse(coord.equals("1,-1"));
    }

    // TC16
    @Test
    public void equals_sameInstance_returnsTrue() {
        HexCoordinate coord = new HexCoordinate(1, -1);

        assertEquals(coord, coord);
    }
}
