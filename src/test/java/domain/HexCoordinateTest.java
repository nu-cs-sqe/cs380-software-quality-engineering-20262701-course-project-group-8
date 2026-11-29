package domain;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HexCoordinateTest {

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
}
