package domain;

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
}
