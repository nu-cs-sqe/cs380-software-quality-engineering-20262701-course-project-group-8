package domain;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TerrainTypeTest {

    // TC1
    @Test
    public void producesResource_forests_returnsTrue() {
        assertTrue(TerrainType.FORESTS.producesResource());
    }
}
