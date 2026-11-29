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
}
